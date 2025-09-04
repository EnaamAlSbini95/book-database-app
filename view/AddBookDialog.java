package se.kth.lab1db.view;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;
import se.kth.lab1db.model.Book;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;

    /**
     * A simplified example of a form, using JavaFX Dialog and DialogPane. Type
     * parameterized for FooBook.
     *
     * @author Anders Lindström, anderslm@kth.se
     */
    public class AddBookDialog extends Dialog<Book> {

        private final TextField titleField = new TextField("title");
        private final TextField isbnField = new TextField("1234567895");
        private final TextField genreField = new TextField("12");
        private final TextField dateField = new TextField("15/04/1990");
        private final TextField ratingField = new TextField("5");
        private final TextField authorsField = new TextField("test author");

        public AddBookDialog() {
            buildAddBookDialog();
        }

        private void buildAddBookDialog() {

            this.setTitle("Add a new book");
            this.setResizable(false); // really?

            GridPane grid = new GridPane();
            grid.setAlignment(Pos.CENTER);
            grid.setHgap(5);
            grid.setVgap(5);
            grid.setPadding(new Insets(10, 10, 10, 10));
            grid.add(new Label("Title "), 1, 1);
            grid.add(titleField, 2, 1);
            grid.add(new Label("Isbn "), 1, 2);
            grid.add(isbnField, 2, 2);
            grid.add(new Label("Genre "), 1, 3);
            grid.add(genreField, 2, 3);
            grid.add(new Label("Date "), 1, 4);
            grid.add(dateField, 2, 4);
            grid.add(new Label("Rating "), 1, 5);
            grid.add(ratingField, 2, 5);
            grid.add(new Label("Authors Name "), 1, 6);
            grid.add(authorsField, 2, 6);

            this.getDialogPane().setContent(grid);

            ButtonType buttonTypeOk
                    = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
            this.getDialogPane().getButtonTypes().add(buttonTypeOk);
            ButtonType buttonTypeCancel
                    = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            this.getDialogPane().getButtonTypes().add(buttonTypeCancel);

            // this callback returns the result from our dialog, via
            // Optional<FooBook> result = dialog.showAndWait();
            // FooBook book = result.get();
            // see DialogExample, line 31-34
            this.setResultConverter(new Callback<ButtonType, Book>() {
                @Override
                public Book call(ButtonType b) {
                    Book result = null;
                    if (b == buttonTypeOk) {
                        if (isValidData()) {
                            SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy");
                            int i = Integer.parseInt(ratingField.getText());
                            Date date1 = null;
                            try {
                                date1 = new java.sql.Date(formatter1.parse(dateField.getText()).getTime());
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                            result = new Book(isbnField.getText(),
                                    titleField.getText(), date1,
                                    i,
                                    genreField.getText()
                            );
                        }
                    }

                    clearFormData();

                    return result;
                }
            });

            // add an event filter to keep the dialog active if validation fails
            // (yes, this is ugly in FX)
            Button okButton
                    = (Button) this.getDialogPane().lookupButton(buttonTypeOk);
            okButton.addEventFilter(ActionEvent.ACTION, new EventHandler() {
                @Override
                public void handle(Event event) {
                    if (!isValidData()) {
                        event.consume();
                        showErrorAlert("Form error", "Invalid input");
                    }
                }
            });
        }

        // TODO for the student: check each input separately, to give better
        // feedback to the user
        private boolean isValidData() {

            if (!Book.isValidIsbn(isbnField.getText())) {
                showErrorAlert("Invalid ISBN", ""+ isbnField.getText()+" is incorrect.");
                return true;
            }

            if (titleField.getText() == null || dateField.getText() == null || ratingField.getText() == null)
                showErrorAlert("Invalid Input", "You have entered wrong input");
            return true;
        }

        private void clearFormData() {
            titleField.setText("");
            isbnField.setText("");
            genreField.setText("");
        }

        private final Alert errorAlert = new Alert(Alert.AlertType.ERROR);

        private void showErrorAlert(String title, String info) {
            errorAlert.setTitle(title);
            errorAlert.setHeaderText(null);
            errorAlert.setContentText(info);
            errorAlert.show();
        }

        public String sendAuthorsName(){
            return authorsField.getText();
        }
    }
