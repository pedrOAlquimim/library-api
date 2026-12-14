package br.com.library.report;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.library.FixedClockConfig;
import br.com.library.book.Book;
import br.com.library.book.BookRepository;
import br.com.library.loan.Loan;
import br.com.library.loan.LoanRepository;
import br.com.library.member.Member;
import br.com.library.member.MemberRepository;
import br.com.library.member.Student;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(FixedClockConfig.class)
class ReportControllerTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 1, 10);

  @Autowired MockMvc mockMvc;
  @Autowired BookRepository bookRepository;
  @Autowired MemberRepository memberRepository;
  @Autowired LoanRepository loanRepository;

  private Book book(String title, String isbn) {
    return bookRepository.save(new Book(title, "Author", isbn, "Category", 10));
  }

  private Member student() {
    return memberRepository.save(new Student("Ana", "ana@example.com"));
  }

  @Test
  void mostBorrowedReturnsList() throws Exception {
    Member student = student();
    Book popular = book("Popular", "9780000001");
    Book rare = book("Rare", "9780000002");
    loanRepository.save(new Loan(popular, student, TODAY));
    loanRepository.save(new Loan(popular, student, TODAY));
    loanRepository.save(new Loan(rare, student, TODAY));

    mockMvc
        .perform(get("/reports/most-borrowed"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Popular"));
  }

  @Test
  void zeroLimitReturns400() throws Exception {
    mockMvc
        .perform(get("/reports/most-borrowed").param("limit", "0"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void overdueReturnsOnlyActiveLateLoans() throws Exception {
    Member student = student();
    Book book = book("Book", "9780000003");
    LocalDate past = LocalDate.of(2026, 1, 1);
    loanRepository.save(new Loan(book, student, past));
    loanRepository.save(new Loan(book, student, TODAY));
    Loan returned = new Loan(book, student, past);
    returned.returnBook(TODAY);
    loanRepository.save(returned);

    mockMvc
        .perform(get("/reports/overdue"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
