package br.com.library.loan;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.library.FixedClockConfig;
import br.com.library.book.Book;
import br.com.library.book.BookRepository;
import br.com.library.member.Member;
import br.com.library.member.MemberRepository;
import br.com.library.member.Student;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(FixedClockConfig.class)
class LoanControllerTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 1, 10);

  @Autowired MockMvc mockMvc;
  @Autowired BookRepository bookRepository;
  @Autowired MemberRepository memberRepository;
  @Autowired LoanRepository loanRepository;

  private int sequence = 0;

  private Book book(int copies) {
    return bookRepository.save(
        new Book("Title", "Author", "978000000" + (++sequence), "Category", copies));
  }

  private Member student() {
    return memberRepository.save(new Student("Ana", "ana" + (++sequence) + "@example.com"));
  }

  private Loan activeLoan(Book book, Member member) {
    return loanRepository.save(new Loan(book, member, TODAY));
  }

  private Loan returnedLoan(Book book, Member member) {
    Loan loan = new Loan(book, member, TODAY);
    loan.returnBook(TODAY);
    return loanRepository.save(loan);
  }

  private ResultActions lend(Long bookId, Long memberId) throws Exception {
    return mockMvc.perform(
        post("/loans")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"bookId\":" + bookId + ",\"memberId\":" + memberId + "}"));
  }

  @Test
  void lendReturns201WithTypeDueDate() throws Exception {
    lend(book(1).getId(), student().getId())
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dueDate").value("2026-01-17"));
  }

  @Test
  void lendMissingBookReturns404() throws Exception {
    lend(999999L, student().getId()).andExpect(status().isNotFound());
  }

  @Test
  void lendToMissingMemberReturns404() throws Exception {
    lend(book(1).getId(), 999999L).andExpect(status().isNotFound());
  }

  @Test
  void lendWithoutFieldsReturns400() throws Exception {
    mockMvc
        .perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void lendLastCopyAlreadyOnLoanReturns409() throws Exception {
    Book book = book(1);
    activeLoan(book, student());
    lend(book.getId(), student().getId()).andExpect(status().isConflict());
  }

  @Test
  void lendAboveLimitReturns422() throws Exception {
    Member student = student();
    Book book = book(5);
    for (int i = 0; i < 3; i++) {
      activeLoan(book, student);
    }
    lend(book.getId(), student.getId()).andExpect(status().isUnprocessableContent());
  }

  @Test
  void returnedLoansDoNotCountTowardLimit() throws Exception {
    Member student = student();
    Book book = book(5);
    for (int i = 0; i < 3; i++) {
      returnedLoan(book, student);
    }
    lend(book.getId(), student.getId()).andExpect(status().isCreated());
  }

  @Test
  void availabilityComesBackAfterReturn() throws Exception {
    Book book = book(1);
    Loan loan = activeLoan(book, student());
    mockMvc.perform(post("/loans/" + loan.getId() + "/return")).andExpect(status().isOk());
    lend(book.getId(), student().getId()).andExpect(status().isCreated());
  }

  @Test
  void lateReturnReturnsFine() throws Exception {
    Loan loan = loanRepository.save(new Loan(book(1), student(), LocalDate.of(2026, 1, 1)));
    mockMvc
        .perform(post("/loans/" + loan.getId() + "/return"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fine").value(2.0))
        .andExpect(jsonPath("$.returnDate").value("2026-01-10"));
  }

  @Test
  void returningTwiceReturns409() throws Exception {
    Loan loan = returnedLoan(book(1), student());
    mockMvc
        .perform(post("/loans/" + loan.getId() + "/return"))
        .andExpect(status().isConflict());
  }

  @Test
  void returnMissingReturns404() throws Exception {
    mockMvc.perform(post("/loans/999999/return")).andExpect(status().isNotFound());
  }

  @Test
  void listOnlyActive() throws Exception {
    Book book = book(5);
    Member student = student();
    activeLoan(book, student);
    returnedLoan(book, student);
    mockMvc
        .perform(get("/loans").param("active", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
