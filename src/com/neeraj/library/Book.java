package com.neeraj.library;

public class Book {
    private int bookId;
    private boolean available;
    private String title;
    private String isbn;
    private String author;
    private String category;

    public Book(int bookId, String title, String isbn, String author, String category){
        this.bookId = bookId;
        this.title = title;
        this.isbn = isbn;
        this.author = author;
        this.category = category;
        available = true;
    }

    public int getBookId(){
        return bookId;
    }
}
