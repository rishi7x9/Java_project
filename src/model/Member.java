package model;

public class Member extends LibraryItem implements Notifiable {
    private String name;
    private String email;
    private String password;
    private boolean dueAlert;
    private boolean newAlert;

    public Member(int id, String name, String email, String password, boolean dueAlert, boolean newAlert) {
        super(id);
        this.name = name;
        this.email = email;
        this.password = password;
        this.dueAlert = dueAlert;
        this.newAlert = newAlert;
    }

    public Member(String name, String email, String password) {
        this(0, name, email, password, true, true);
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public boolean isDueAlert() { return dueAlert; }
    public boolean isNewAlert() { return newAlert; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setDueAlert(boolean dueAlert) { this.dueAlert = dueAlert; }
    public void setNewAlert(boolean newAlert) { this.newAlert = newAlert; }

    public boolean wantsAlert(int type) {
        if (type == 1) return dueAlert;
        return newAlert;
    }

    public String label(int type) {
        if (type == 1) return "[Due-date reminder] ";
        return "[New arrival] ";
    }

    public String describe() {
        return String.format("%-4d %-20s %s", id, name, email);
    }

    public static String header() {
        return String.format("%-4s %-20s %s", "ID", "Name", "Email");
    }
}
