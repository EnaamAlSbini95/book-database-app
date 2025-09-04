package se.kth.lab1db.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import se.kth.lab1db.model.*;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class BooksPane extends VBox {
    private TableView<Book> booksTable;
    private ObservableList<Book> booksInTable; // the data backing the table view

    private ComboBox<SearchMode> searchModeBox;
    private TextField searchField;
    private Button searchButton;

    private MenuBar menuBar;

    public BooksPane(BookService booksDb) {
        final Controller controller = new Controller((ILibrary) booksDb, this);
        this.init(controller);
    }

    /**
     * Display a new set of books, e.g. from a database select, in the
     * booksTable table view.
     *
     * @param books the books to display
     */
    public void displayBooks(List<Book> books) {
        booksInTable.clear();
        booksInTable.addAll(books);
    }

    /**
     * Notify user on input error or exceptions.
     *
     * @param msg  the message
     * @param type types: INFORMATION, WARNING et c.
     */
    protected void showAlertAndWait(String msg, Alert.AlertType type) {
        // types: INFORMATION, WARNING et c.
        Alert alert = new Alert(type, msg);
        alert.showAndWait();
    }

    private void init(Controller controller) {

        booksInTable = FXCollections.observableArrayList();

        // init views and event handlers
        initBooksTable();
        initSearchView(controller);
        initMenus(controller);

        FlowPane bottomPane = new FlowPane();
        bottomPane.setHgap(10);
        bottomPane.setPadding(new Insets(10, 10, 10, 10));
        bottomPane.getChildren().addAll(searchModeBox, searchField, searchButton);

        BorderPane mainPane = new BorderPane();
        mainPane.setCenter(booksTable);
        mainPane.setBottom(bottomPane);
        mainPane.setPadding(new Insets(10, 10, 10, 10));

        this.getChildren().addAll(menuBar, mainPane);
        VBox.setVgrow(mainPane, Priority.ALWAYS);
    }

    private void initBooksTable() {
        booksTable = new TableView<>();
        booksTable.setEditable(false); // don't allow user updates (yet)
        booksTable.setPlaceholder(new Label("No rows to display"));

        // define columns
        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        TableColumn<Book, String> isbnCol = new TableColumn<>("ISBN");
        TableColumn<Book, Date> publishedCol = new TableColumn<>("Published");
        TableColumn<Book, Integer> ratingCol = new TableColumn<>("Rating");
        TableColumn<Book, String> genreCol = new TableColumn<>("Genre");
        booksTable.getColumns().addAll(titleCol, isbnCol, publishedCol, ratingCol, genreCol);
        // give title column some extra space
        titleCol.prefWidthProperty().bind(booksTable.widthProperty().multiply(0.5));

        // define how to fill data for each cell,
        // get values from Book properties
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        publishedCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));

        // associate the table view with the data
        booksTable.setItems(booksInTable);
    }

    private void initSearchView(Controller controller) {
        searchField = new TextField();
        searchField.setPromptText("Search for...");
        searchModeBox = new ComboBox<>();
        searchModeBox.getItems().addAll(SearchMode.values());
        searchModeBox.setValue(SearchMode.Title);
        searchButton = new Button("Search");

        // event handling (dispatch to controller)
        searchButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                String searchFor = searchField.getText();
                SearchMode mode = searchModeBox.getValue();
                controller.onSearchSelected(searchFor, mode);
            }
        });
    }

    private void initMenus(Controller controller) {

        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                controller.handleExit();
            }
        });
        MenuItem connectItem = new MenuItem("Connect to Db");
        connectItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                try {
                    controller.handleConnect();
                    ArrayList<Book> books = controller.getAllBooks();
                    displayBooks(books);
                } catch (BookDbException | SQLException e) {
                    e.printStackTrace();
                }
            }
        });

        MenuItem disconnectItem = new MenuItem("Disconnect");
        disconnectItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                try {
                    controller.handleDisconnect();
                } catch (BookDbException e) {
                    e.printStackTrace();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
        fileMenu.getItems().addAll(exitItem, connectItem, disconnectItem);

        Menu searchMenu = new Menu("Search");
        MenuItem titleItem = new MenuItem("Title");
        titleItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter title");
                Button b = new Button("Search");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        controller.onSearchSelected(text, SearchMode.Title);
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();

            }
        });

        MenuItem isbnItem = new MenuItem("Isbn");
        isbnItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter isbn");
                Button b = new Button("Search");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        controller.onSearchSelected(text, SearchMode.ISBN);
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        MenuItem authorItem = new MenuItem("Author");
        authorItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter Author name");
                Button b = new Button("Search");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        controller.onSearchSelected(text, SearchMode.Author);
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        MenuItem ratingItem = new MenuItem("Rating");
        ratingItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter the rating");
                Button b = new Button("Search by rating");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        controller.onSearchSelected(text, SearchMode.Rating);
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        MenuItem genreItem = new MenuItem("Genre");
        ratingItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter the genre of book here");
                Button b = new Button("Search by genre");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        controller.onSearchSelected(text, SearchMode.Rating);
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        searchMenu.getItems().addAll(titleItem, isbnItem, authorItem, ratingItem, genreItem);
        Menu manageMenu = new Menu("Manage");
        MenuItem addItem = new MenuItem("Add");

        addItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {

                AddBookDialog dialog = new AddBookDialog();
                Optional<Book> result = dialog.showAndWait();
                if (result.isPresent()) {
                    Book book = result.get();
                    try {
                        controller.handleInsert(book, dialog.sendAuthorsName());
                    } catch (BookDbException e) {
                        e.printStackTrace();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        MenuItem removeItem = new MenuItem("Remove");
        removeItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter the isbn for book which you would delete");
                Button b = new Button("Search by isbn");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        String text = r.getEditor().getText();
                        try {
                            controller.handleDelete(text);
                        } catch (BookDbException | SQLException e) {
                            e.printStackTrace();
                        }
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        MenuItem updateItem = new MenuItem("Update");
        updateItem.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                Stage s = new Stage();
                s.setTitle("creating textInput dialog");
                TilePane rs = new TilePane();
                TextInputDialog r = new TextInputDialog("");
                r.setHeaderText("Enter the new rating for a book");
                TextInputDialog r2 = new TextInputDialog("");
                r2.setHeaderText("Enter the isbn for the book");
                Button b = new Button("Edit a rating for a book");
                EventHandler<ActionEvent> event = new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        r.showAndWait();
                        r2.showAndWait();

                        String rating = r.getEditor().getText();
                        String isbn = r2.getEditor().getText();
                        try {
                            controller.handleUpdate(rating, isbn);
                        } catch (BookDbException e) {
                            e.printStackTrace();
                        }
                    }
                };
                b.setOnAction(event);
                rs.getChildren().add(b);
                Scene sc = new Scene(rs, 500, 300);
                s.setScene(sc);
                s.show();
            }
        });
        manageMenu.getItems().addAll(addItem, removeItem, updateItem);

        menuBar = new MenuBar();
        menuBar.getMenus().addAll(fileMenu, manageMenu);
    }
}
