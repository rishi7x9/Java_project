package service;

import dao.BookDAO;
import dao.MemberDAO;
import dao.TransactionDAO;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import model.Member;
import model.Notifiable;
import model.Transaction;

public class NotificationService {
    private MemberDAO memberDAO = new MemberDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private BookDAO bookDAO = new BookDAO();

    private ExecutorService pool = Executors.newFixedThreadPool(4);
    private ConcurrentHashMap<Integer, Integer> deliveredPerMember = new ConcurrentHashMap<>();
    private AtomicInteger totalDelivered = new AtomicInteger(0);

    private class NotifyTask implements Runnable {
        private Notifiable target;
        private String text;

        NotifyTask(Notifiable target, String text) {
            this.target = target;
            this.text = text;
        }

        public void run() {
            memberDAO.addNotification(target.getId(), text);
            deliveredPerMember.merge(target.getId(), 1, Integer::sum);
            totalDelivered.incrementAndGet();
        }
    }

    public int[] send(int type, String message, int memberId) throws LibraryException {
        List<Member> targets = new ArrayList<>();
        if (memberId == 0) {
            targets = memberDAO.findAll();
        } else {
            Member member = memberDAO.findById(memberId);
            if (member == null) {
                throw new LibraryException("Member ID " + memberId + " not found.");
            }
            targets.add(member);
        }

        List<Future<?>> tasks = new ArrayList<>();
        int skipped = 0;
        for (Member member : targets) {
            if (member.wantsAlert(type)) {
                tasks.add(pool.submit(new NotifyTask(member, member.label(type) + message)));
            } else {
                skipped++;
            }
        }
        waitFor(tasks);
        return new int[] { tasks.size(), skipped };
    }

    public int sendDueReminders(LocalDate today) {
        List<Future<?>> tasks = new ArrayList<>();
        for (Member member : memberDAO.findAll()) {
            if (!member.wantsAlert(1)) {
                continue;
            }
            for (Transaction t : transactionDAO.findActiveByMember(member.getId())) {
                long daysLeft = ChronoUnit.DAYS.between(today, t.getDueDate());
                if (daysLeft <= 2) {
                    String title = bookDAO.findById(t.getBookId()).getTitle();
                    String text = member.label(1) + "'" + title + "' is due on " + t.getDueDate();
                    tasks.add(pool.submit(new NotifyTask(member, text)));
                }
            }
        }
        waitFor(tasks);
        return tasks.size();
    }

    public int getTotalDelivered() {
        return totalDelivered.get();
    }

    public int getDeliveredTo(int memberId) {
        return deliveredPerMember.getOrDefault(memberId, 0);
    }

    public void shutdown() {
        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void waitFor(List<Future<?>> tasks) {
        for (Future<?> task : tasks) {
            try {
                task.get();
            } catch (Exception e) {
                System.out.println("A notification task failed: " + e.getMessage());
            }
        }
    }
}
