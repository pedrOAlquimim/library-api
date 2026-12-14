package br.com.library.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;
  private String author;

  @Column(unique = true)
  private String isbn;

  private String category;
  private int totalCopies;

  protected Book() {}

  public Book(String title, String author, String isbn, String category, int totalCopies) {
    update(title, author, isbn, category, totalCopies);
  }

  public void update(String title, String author, String isbn, String category, int totalCopies) {
    this.title = title;
    this.author = author;
    this.isbn = isbn;
    this.category = category;
    this.totalCopies = totalCopies;
  }

  public void checkAvailability(long activeLoans) {
    if (activeLoans >= totalCopies) {
      throw new BookUnavailableException(title);
    }
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getCategory() {
    return category;
  }

  public int getTotalCopies() {
    return totalCopies;
  }
}
