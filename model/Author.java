package se.kth.lab1db.model;

import java.util.ArrayList;
public class Author {
    private int authorId;
    private String name;
    private ArrayList<Book> books;

    public Author(int authorId, String name) {
        this.authorId=authorId;
        this.name=name;
       //books= new ArrayList<>();
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ArrayList<Book> getBooks() {
        return books;
    }

    public void setBooks(ArrayList<Book> books) {
        this.books = books;
    }

    @Override
    public String toString() {
        return "Author{" +
                "authorId=" + authorId +
                ", Name='" + name + '\'' +
                ", books=" + books.toString() +
                '}';
    }
}

