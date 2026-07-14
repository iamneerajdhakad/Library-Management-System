package com.neeraj.library.model;

import com.neeraj.library.exception.InvalidBookFormatException;


public class Book {
    private int bookId;
    private boolean available;
    private String title;
    private String isbn;
    private String author;
    private String category;

    public Book(int bookId, String title, String isbn, String author, String category,boolean available){
        this.bookId = bookId;
        this.title = title;
        this.isbn = isbn;
        this.author = author;
        this.category = category;
        this.available = available;
    }

    public Book(int bookId, String title, String isbn, String author, String category){
        this(bookId,title,isbn,author,category,true);
    }

    public int getBookId(){
        return bookId;
    }

    public boolean isAvailable(){
        return available;
    }

    public void markAsBorrowed() {
        if (!available) {
            throw new IllegalStateException(
                    "Book with ID " + bookId + " is already borrowed."
            );
        }
        this.available = false;
    }

    public void markAsReturned(){
        if (available) {
            throw new IllegalStateException(
                    "Book with ID " + bookId + " is already returned."
            );
        }
        this.available=true;
    }

    public String toCSV() {
        return bookId + "," +
                title + "," +
                isbn + "," +
                author + "," +
                category + "," +
                available;
    }

    public static Book fromCSV(String csv){
        if (csv == null) {
            throw new IllegalArgumentException(
                    "CSV data cannot be null."
            );
        }

        String[] parts = csv.split(",");
        int bookId;
        boolean available;
        if(parts.length != 6){
            throw new InvalidBookFormatException("Expected 6 CSV fields but found " + parts.length);
        }
        try{
            bookId = Integer.parseInt(parts[0]);
        }
        catch (NumberFormatException e){
            throw new InvalidBookFormatException(
                    "Invalid Book ID: " + parts[0],
                    e
            );
        }
        if(!parts[5].equalsIgnoreCase("true") &&
                !parts[5].equalsIgnoreCase("false")){
            throw new InvalidBookFormatException(
                    "Invalid availability value: " + parts[5]
            );
        }
        available = Boolean.parseBoolean(parts[5]);

        return new Book(bookId,parts[1],parts[2],parts[3],parts[4],available);

    }
}
