package br.com.library.book;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class BookTest {

  private Book bookWith2Copies() {
    return new Book("Dom Casmurro", "Machado de Assis", "9780000000001", "Romance", 2);
  }

  @Test
  void allowsLoanWhenACopyIsFree() {
    assertThatCode(() -> bookWith2Copies().checkAvailability(1)).doesNotThrowAnyException();
  }

  @Test
  void blocksWhenAllCopiesAreOnLoan() {
    assertThatThrownBy(() -> bookWith2Copies().checkAvailability(2))
        .isInstanceOf(BookUnavailableException.class);
  }
}
