package model;

public abstract class LibraryItem {
    protected int id;

    public LibraryItem(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public abstract String describe();
}
