package br.com.library.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.library.book.Book;
import br.com.library.member.Member;
import br.com.library.member.Student;
import br.com.library.member.Teacher;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LoanTest {

  private static final LocalDate START = LocalDate.of(2026, 1, 1);

  private final Book book = new Book("Title", "Author", "9780000000001", "Category", 1);
  private final Member student = new Student("Ana", "ana@example.com");
  private final Member teacher = new Teacher("Rui", "rui@example.com");

  @Test
  void dueDateFollowsMemberType() {
    assertThat(new Loan(book, student, START).getDueDate()).isEqualTo(LocalDate.of(2026, 1, 8));
    assertThat(new Loan(book, teacher, START).getDueDate()).isEqualTo(LocalDate.of(2026, 1, 15));
  }

  @Test
  void overdueOnlyAfterDueDate() {
    Loan loan = new Loan(book, student, START);
    assertThat(loan.isOverdue(LocalDate.of(2026, 1, 8))).isFalse();
    assertThat(loan.isOverdue(LocalDate.of(2026, 1, 9))).isTrue();
  }

  @Test
  void returningOnDueDateHasNoFine() {
    Loan loan = new Loan(book, student, START);
    loan.returnBook(LocalDate.of(2026, 1, 8));
    assertThat(loan.getFine()).isEqualTo(new BigDecimal("0.00"));
  }

  @Test
  void oneDayLateChargesOneDailyFine() {
    Loan studentLoan = new Loan(book, student, START);
    studentLoan.returnBook(LocalDate.of(2026, 1, 9));
    assertThat(studentLoan.getFine()).isEqualTo(new BigDecimal("1.00"));

    Loan teacherLoan = new Loan(book, teacher, START);
    teacherLoan.returnBook(LocalDate.of(2026, 1, 16));
    assertThat(teacherLoan.getFine()).isEqualTo(new BigDecimal("0.50"));
  }

  @Test
  void fineMultipliesDaysByDailyFine() {
    Loan loan = new Loan(book, student, START);
    loan.returnBook(LocalDate.of(2026, 1, 10));
    assertThat(loan.getFine()).isEqualTo(new BigDecimal("2.00"));
  }

  @Test
  void returningTwiceThrows() {
    Loan loan = new Loan(book, student, START);
    loan.returnBook(LocalDate.of(2026, 1, 8));
    assertThatThrownBy(() -> loan.returnBook(LocalDate.of(2026, 1, 9)))
        .isInstanceOf(LoanAlreadyReturnedException.class);
  }

  @Test
  void returnedIsNeitherActiveNorOverdue() {
    Loan loan = new Loan(book, student, START);
    loan.returnBook(LocalDate.of(2026, 1, 8));
    assertThat(loan.isActive()).isFalse();
    assertThat(loan.isOverdue(LocalDate.of(2026, 2, 1))).isFalse();
  }
}
