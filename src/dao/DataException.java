package dao;

public class DataException extends RuntimeException {
    public DataException(String message, Throwable cause) {
        super(message + ": " + cause.getMessage(), cause);
    }
}
