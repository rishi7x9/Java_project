package model;

public interface Searchable {
    boolean matches(String field, String keyword);
}
