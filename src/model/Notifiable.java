package model;

public interface Notifiable {
    int getId();
    boolean wantsAlert(int type);
    String label(int type);
}
