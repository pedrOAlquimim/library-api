package br.com.library.book;

public record BookResponse(
    Long id, String title, String author, String isbn, String category, int totalCopies) {

  public static BookResponse from(Book book) {
    return new BookResponse(
        book.getId(),
        book.getTitle(),
        book.getAuthor(),
        book.getIsbn(),
        book.getCategory(),
        book.getTotalCopies());
  }
}
