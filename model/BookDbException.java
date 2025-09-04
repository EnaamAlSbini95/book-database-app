package se.kth.lab1db.model;


public class BookDbException extends Exception{

    public BookDbException(String msg, Exception cause) {
        super(msg, cause);
    }

    public BookDbException(String msg) {
        super(msg);
    }

    public BookDbException() {
        super();
    }
}

