package br.com.library.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.library.book.Book;
import br.com.library.loan.Loan;
import br.com.library.loan.LoanRepository;
import br.com.library.member.Member;
import br.com.library.member.Student;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportServiceTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 1, 10);

  private final LoanRepository repo = mock(LoanRepository.class);
  private final Clock clock = Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC);
  private final ReportService service = new ReportService(repo, clock);
  private final Member member = new Student("Ana", "ana@example.com");

  private Book book(String title) {
    return new Book(title, "Author", "isbn-" + title, "Category", 10);
  }

  private void loans(Object... bookAndCount) {
    List<Loan> all = new ArrayList<>();
    for (int i = 0; i < bookAndCount.length; i += 2) {
      for (int n = 0; n < (int) bookAndCount[i + 1]; n++) {
        all.add(new Loan((Book) bookAndCount[i], member, TODAY));
      }
    }
    when(repo.findAll()).thenReturn(all);
  }

  private List<String> titles(List<MostBorrowedBook> list) {
    return list.stream().map(MostBorrowedBook::title).toList();
  }

  @Test
  void sortsByTotalDescending() {
    loans(book("A"), 3, book("B"), 1, book("C"), 2);
    assertEquals(List.of("A", "C", "B"), titles(service.mostBorrowed(5)));
  }

  @Test
  void tieSortsByTitle() {
    loans(book("B"), 2, book("A"), 2);
    assertEquals(List.of("A", "B"), titles(service.mostBorrowed(5)));
  }

  @Test
  void respectsLimit() {
    loans(book("A"), 3, book("B"), 1, book("C"), 2);
    assertEquals(2, service.mostBorrowed(2).size());
  }

  @Test
  void limitAboveTotalReturnsAll() {
    loans(book("A"), 3, book("B"), 1, book("C"), 2);
    assertEquals(3, service.mostBorrowed(10).size());
  }

  @Test
  void overdueIgnoresOnTimeAndReturned() {
    Book book = book("A");
    LocalDate past = LocalDate.of(2026, 1, 1);
    Loan overdue = new Loan(book, member, past);
    Loan onTime = new Loan(book, member, TODAY);
    Loan overdueReturned = new Loan(book, member, past);
    overdueReturned.returnBook(TODAY);
    when(repo.findAll()).thenReturn(List.of(onTime, overdueReturned, overdue));

    assertEquals(List.of(overdue), service.overdue());
  }
}
