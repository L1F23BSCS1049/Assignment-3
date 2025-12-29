package com.example.userpanel;

public class Book {
    private String title, author, isbn, publishYear, userId;

    public Book() {}

    public Book(String title, String author, String isbn, String publishYear, String userId) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishYear = publishYear;
        this.userId = userId;
    }

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getPublishYear() { return publishYear; }
    public void setPublishYear(String publishYear) { this.publishYear = publishYear; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
