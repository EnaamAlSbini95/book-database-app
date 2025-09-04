package se.kth.lab1db.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.regex.Pattern;

public class Book {
    private String title, isbn, genre; //10 digit number,
    // last digit may also be 'X'
    private int rating;
    private Date date;
    private ArrayList<Author> authors;
    private static final Pattern ISBN_PATTERN =
            Pattern.compile("^\\d{9}[\\d|X]$");

    public static boolean isValidIsbn(String isbn) {
        return ISBN_PATTERN.matcher(isbn).matches();
    }

    public Book(String isbn, String title, Date date, int rating, String genre) {
      /*

       */
        try{
            if(!isValidIsbn(isbn))
                throw new IllegalArgumentException("not a valid isbn");
        } catch(IllegalArgumentException e){
            throw new IllegalArgumentException("");
        }
        this.rating = rating;
        this.title = title;
        this.isbn = isbn;
        this.date=date;
        this.genre = genre;
        this.authors = new ArrayList<>();
    }



    public ArrayList<Author> getAuthors() {
        return (ArrayList<Author>) authors.clone();
    }

    public void setAuthors(ArrayList<Author> authors) {
        this.authors = authors;
    }

    public String getTitle() {
        return title;
    }


    public String getIsbn() {
        return isbn;
    }

    public Date getDate() {
        return date;
    }

    public void setYear(Date date) {
        this.date = date;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    @Override
    public String toString() {
        return "LibraryBooks{" +
                "title='" + title + '\''+
                ", ISBN=" + isbn +
                ", year='" + date + '\'' +
                ", genre=" + genre +
                ", rating='" + rating + '\'' +
                '}';
    }
}

