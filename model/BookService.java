package se.kth.lab1db.model;

import javafx.scene.control.Alert;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class BookService implements ILibrary {
    private String database = "labo1";
    private String server = "jdbc:mysql://localhost:3306/" + database;
    private String user = "enaam";
    private String password = "12345";
    private Connection conn = null;
    private ResultSet resultSet = null;


    public BookService() {
    }

    @Override
    public boolean connect(String database) throws BookDbException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(server, user, password);
        } catch (ClassNotFoundException | SQLException e) {
            throw new BookDbException();
        }
        return true;
    }

    @Override
    public void disconnect() throws BookDbException, SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }

    @Override
    public List<Book> searchBooksByTitle(String title) throws BookDbException, SQLException {
        List<Book> result = new ArrayList<>();
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");
            stmt = conn.createStatement();
            resultSet = stmt.executeQuery("SELECT * FROM T_Book WHERE T_Book.title LIKE '%" + title + "%'");
            while (resultSet.next()) {
                String isbn = resultSet.getString("ISBN");
                String title2 = resultSet.getString("title");
                Date date = resultSet.getDate(3);
                int rating = resultSet.getInt("rating");
                String genre = resultSet.getString("genre");
                result.add(new Book(isbn, title2, date, rating, genre));
            }
        } catch (SQLException ex) {
            throw new BookDbException("", ex);
        } finally {
            if (stmt != null)
                stmt.close();
        }
        return result;
    }

    public int getAuthorIdByName(String name) throws SQLException, BookDbException {
        String query = "SELECT AuthorId FROM T_Author WHERE name = ?";
        PreparedStatement statement = null;
        try {
            statement = conn.prepareStatement(query);
            statement.setString(1, name);
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                int id = result.getInt(1);
                result.close();
                return id;
            }
        } catch (SQLException e) {
            throw new BookDbException("", e);
        } finally {
            statement.close();
        }
        return 0; // no row found
    }

    private int insertAuthor(String authorName) throws SQLException, BookDbException {
        String query = "INSERT INTO T_Author (name) VALUES (?)";
        PreparedStatement statement = null;
        try {
            statement = conn.prepareStatement(query);

            statement.setString(1, authorName);

            int result = statement.executeUpdate();

            if (result == 1)
                return getAuthorIdByName(authorName);

        } catch (SQLException e) {
            throw new BookDbException("", e);
        } finally {
            statement.close();
        }

        return getAuthorIdByName(authorName);
    }

    public ArrayList<Book> getAllBooks() throws SQLException, BookDbException {
        ArrayList<Book> result = new ArrayList<>();
        String query = "SELECT * FROM T_Book";
        PreparedStatement statement = null;
        try {
            statement = conn.prepareStatement(query);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                String isbn2 = rs.getString("ISBN");
                String title2 = rs.getString("title");
                Date date = rs.getDate(3);
                int rating = rs.getInt("rating");
                String genre = rs.getString("genre");
                result.add(new Book(isbn2, title2, date, rating, genre));
            }
            rs.close();
        } catch (SQLException e) {
            throw new BookDbException("",e);
        } finally {
            statement.close();
        }
        return result;
    }

    @Override
    public void insertNewBook(Book book, String authorName) throws BookDbException, SQLException {
        PreparedStatement addBookToLibrary = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");

            String sql = "INSERT INTO T_Book VALUES (?, ?, ?, ?, ?)";

            int authorId = getAuthorIdByName(authorName);
            if (authorId == 0) {
                authorId = insertAuthor(authorName);
            }

            conn.setAutoCommit(false);
            addBookToLibrary = conn.prepareStatement(sql);

            addBookToLibrary.setString(1, book.getIsbn()); // isbn
            addBookToLibrary.setString(2, book.getTitle()); //title1
            addBookToLibrary.setDate(3, new java.sql.Date(book.getDate().getTime())); //published date for book
            addBookToLibrary.setInt(4, book.getRating()); //rating
            addBookToLibrary.setString(5, book.getGenre()); //genre book

            int n = addBookToLibrary.executeUpdate();

            assignAuthorToBook(authorId, book.getIsbn());

            conn.commit();
        } catch (SQLException e) {
            if (conn != null)
                conn.rollback();
            throw new BookDbException("", e);
        } finally {
            addBookToLibrary.close();
            conn.setAutoCommit(true);
        }
    }

    private void assignAuthorToBook(int authorId, String isbn) throws SQLException, BookDbException {
        String query = "INSERT INTO BookHasAuthor VALUES (? , ?)";
        PreparedStatement statement = null;
        try {
            statement = conn.prepareStatement(query);

            statement.setInt(1, authorId);
            statement.setString(2, isbn);

            int result = statement.executeUpdate();
        } catch (SQLException e) {
            throw new BookDbException("", e);
        } finally {
            statement.close();
        }
    }


    @Override
    public List<Book> searchByAuthor(String name) throws SQLException, BookDbException {

        List<Book> result = new ArrayList<>();
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");

            stmt = conn.createStatement();
            resultSet = stmt.executeQuery("SELECT * FROM T_Book, BookHasAuthor WHERE BookHasAuthor.AuthorId = '" + getAuthorIdByName(name) + "'" + " AND BookHasAuthor.ISBN= T_Book.ISBN ");
            while (resultSet.next()) {
                String isbn1 = resultSet.getString("ISBN");
                String title2 = resultSet.getString("title");
                Date date = resultSet.getDate(3);
                int rating = resultSet.getInt("rating");
                String genre = resultSet.getString("genre");
                result.add(new Book(isbn1, title2, date, rating, genre));
            }
        } catch (SQLException ex) {
            throw new BookDbException("", ex);
        } finally {
            if (stmt != null)
                stmt.close();
        }
        return result;
    }

    @Override
    public boolean deleteBookByISBN(String isbn) throws SQLException, BookDbException {
        List<Book> result = new ArrayList<>();
        String sql = "DELETE FROM BookHasAuthor WHERE BookHasAuthor.ISBN = '" + isbn + "'";
        String sql1 = "DELETE FROM T_Book WHERE T_Book.ISBN = '" + isbn + "'";
        Statement stmt = null;
        int res;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");
            conn.setAutoCommit(false);
            stmt = conn.createStatement();
            stmt.executeUpdate(sql);
            res = stmt.executeUpdate(sql1);
            conn.commit();
        } catch (SQLException e) {
            throw new BookDbException("msg", e);
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            stmt.close();
            conn.setAutoCommit(true);
        }

        return res == 1;
    }

    public List<Book> searchBooksByGenre(String genre) throws BookDbException, SQLException {
        List<Book> result = new ArrayList<>();
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");

            stmt = conn.createStatement();
            resultSet = stmt.executeQuery("SELECT * FROM T_Book WHERE T_Book.genre = '" + genre + "'");
            while (resultSet.next()) {
                String isbn1 = resultSet.getString("ISBN");
                String title2 = resultSet.getString("title");
                Date date = resultSet.getDate(3);
                int rating = resultSet.getInt("rating");
                String genre2 = resultSet.getString("genre");
                result.add(new Book(isbn1, title2, date, rating, genre2));
            }
        } catch (SQLException ex) {
            throw new BookDbException("", ex);
        }
        finally {
            if (stmt != null)
                stmt.close();
        }
        return result;
    }

    @Override
    public void setNewRating(String rating, String isbn) throws BookDbException, SQLException {
        String sql = "UPDATE T_Book SET rating=" + "'" + rating + "'" + " WHERE ISBN=" + "'" + isbn + "'";
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");
            stmt = conn.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            if (stmt != null)
                stmt.close();
        }
    }

    @Override
    public List<Book> searchByISBN(String isbn) throws SQLException, BookDbException {
        List<Book> result = new ArrayList<>();
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");

            stmt = conn.createStatement();
            resultSet = stmt.executeQuery("SELECT * FROM T_Book WHERE T_Book.ISBN = '" + isbn + "'");
            while (resultSet.next()) {
                String isbn1 = resultSet.getString("ISBN");
                String title2 = resultSet.getString("title");
                Date date = resultSet.getDate(3);
                int rating = resultSet.getInt("rating");
                String genre = resultSet.getString("genre");
                result.add(new Book(isbn1, title2, date, rating, genre));
            }
        } catch (SQLException ex) {
            throw new BookDbException("You have enternd unvalid isbn", ex);
        } finally {
            if (stmt != null)
                stmt.close();
        }
        return result;
    }

    public List<Book> searchBooksByRating(String rating) throws BookDbException, SQLException {
        List<Book> result = new ArrayList<>();
        Statement stmt = null;
        try {
            if (conn == null)
                throw new BookDbException("You should connect first");

            stmt = conn.createStatement();
            resultSet = stmt.executeQuery("SELECT * FROM T_Book WHERE T_Book.rating= '" + rating + "'");
            while (resultSet.next()) {
                String isbn = resultSet.getString("ISBN");
                String title2 = resultSet.getString("title");
                Date date = resultSet.getDate(3);
                int rating1 = resultSet.getInt("rating");
                String genre = resultSet.getString("genre");
                result.add(new Book(isbn, title2, date, rating1, genre));
            }

        } catch (SQLException ex) {
            throw new BookDbException("", ex);
        } finally {
            if (stmt!=null)
                stmt.close();
        }
        return result;
    }
}

