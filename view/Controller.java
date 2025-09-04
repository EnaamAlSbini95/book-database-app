package se.kth.lab1db.view;

import javafx.scene.control.Alert;
import se.kth.lab1db.model.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import static javafx.scene.control.Alert.AlertType.*;

public class Controller {
    private final BooksPane booksView; // view
    private final ILibrary booksDb; // model
    private Book book;
    public Controller(ILibrary booksDb, BooksPane booksView) {
        this.booksDb = booksDb;
        this.booksView = booksView;
    }

    protected void onSearchSelected(String searchFor, SearchMode mode) {
        if (searchFor != null && searchFor.length() >= 1) {
            new Thread() {
                public void run() {
                    List<Book> result = null;
                    try {
                        switch (mode) {
                            case Title:
                                result = booksDb.searchBooksByTitle(searchFor);
                                break;
                            case ISBN:
                                result = booksDb.searchByISBN(searchFor);
                                break;
                            case Author:
                                result = booksDb.searchByAuthor(searchFor);
                                break;
                            case Rating:
                                result = booksDb.searchBooksByRating(searchFor);
                                break;
                            case Genre:
                                result = booksDb.searchBooksByGenre(searchFor);
                                break;
                            default:
                                result = new ArrayList<>();
                        }

                        if (result == null || result.isEmpty()) {
                            Controller.ShowAlertInUiThread("No results found.", INFORMATION);
                        } else {
                            List<Book> finalResult = result;
                            javafx.application.Platform.runLater(
                                    new Runnable() {
                                        public void run() {
                                            booksView.displayBooks(finalResult);
                                        }
                                    });
                        }
                    } catch (BookDbException | SQLException ex) {
                        Controller.ShowAlertInUiThread("Database error" + ex.getMessage(), ERROR);
                    }
                }
            }.start();
        } else {
            booksView.showAlertAndWait("Enter a search string!", WARNING);
        }
    }

    public  void handleConnect() throws BookDbException {
        booksDb.connect("labo1");
    }
    public void handleDisconnect() throws BookDbException, SQLException {
    booksDb.disconnect();
    }

    public void handleExit(){
        System.exit(0);
    }

    public static void ShowAlertInUiThread(String message, Alert.AlertType alertType) {
        javafx.application.Platform.runLater(
                new Runnable() {
                    public void run() {
                        Alert alert = new Alert(alertType, message);
                        alert.showAndWait();
                    }
                });
    }

    public void handleInsert(Book book, String authorName) throws BookDbException, SQLException {
        new Thread() {
            public void run() {
                try {
                    booksDb.insertNewBook(book, authorName);
                    Controller.ShowAlertInUiThread("Book inserted successfully", INFORMATION);
                } catch (BookDbException e) {
                    Controller.ShowAlertInUiThread(e.getMessage(), ERROR);
                    e.printStackTrace();
                } catch (SQLException e) {
                    Controller.ShowAlertInUiThread(e.getMessage(), ERROR);
                    e.printStackTrace();
                }
            }}.start();
    }

    public void handleUpdate(String rating, String isbn) throws BookDbException {
        new Thread() {
            public void run() {
                try {
                    booksDb.setNewRating(rating, isbn);
                    Controller.ShowAlertInUiThread("Rating set successfully", INFORMATION);
                } catch (BookDbException | SQLException e) {
                    Controller.ShowAlertInUiThread(e.getMessage(), ERROR);
                    e.printStackTrace();
                }
            }}.start();
    }

    public void handleDelete(String isbn) throws BookDbException, SQLException {
    if(!booksDb.deleteBookByISBN(isbn)){
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Book is not found");
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Deleted successfully");
            alert.showAndWait();
        }
    }


    public ArrayList<Book> getAllBooks() throws SQLException, BookDbException {
        return booksDb.getAllBooks();
    }
}
