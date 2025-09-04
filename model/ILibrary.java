package se.kth.lab1db.model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public interface ILibrary {
    public boolean connect(String database) throws BookDbException;

    public void disconnect() throws BookDbException, SQLException;

    public ArrayList<Book> getAllBooks() throws SQLException, BookDbException;

    public List<Book> searchBooksByTitle(String title) throws BookDbException, SQLException;

    public List<Book> searchBooksByGenre(String title) throws BookDbException, SQLException;

    public abstract void insertNewBook(Book book, String authorName) throws BookDbException, SQLException;

    public abstract List<Book> searchByAuthor(String name) throws SQLException, BookDbException;

    public abstract boolean deleteBookByISBN(String isbn) throws SQLException, BookDbException;

    public abstract void setNewRating(String rating, String isbn) throws BookDbException, SQLException;

    public List<Book> searchBooksByRating(String title) throws BookDbException, SQLException;

    public abstract List<Book> searchByISBN(String isbn) throws SQLException, BookDbException;
}
