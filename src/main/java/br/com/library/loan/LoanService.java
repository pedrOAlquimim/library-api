package br.com.library.loan;

import br.com.library.book.Book;
import br.com.library.book.BookService;
import br.com.library.common.ResourceNotFoundException;
import br.com.library.member.Member;
import br.com.library.member.MemberService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoanService {

  private final LoanRepository loanRepository;
  private final BookService bookService;
  private final MemberService memberService;
  private final Clock clock;

  public LoanService(
      LoanRepository loanRepository,
      BookService bookService,
      MemberService memberService,
      Clock clock) {
    this.loanRepository = loanRepository;
    this.bookService = bookService;
    this.memberService = memberService;
    this.clock = clock;
  }

  public Loan lend(LoanRequest request) {
    Book book = bookService.getById(request.bookId());
    Member member = memberService.getById(request.memberId());
    book.checkAvailability(loanRepository.countByBookIdAndReturnDateIsNull(book.getId()));
    member.checkLoanLimit(loanRepository.countByMemberIdAndReturnDateIsNull(member.getId()));
    return loanRepository.save(new Loan(book, member, LocalDate.now(clock)));
  }

  public Loan returnBook(Long id) {
    Loan loan =
        loanRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Loan", id));
    loan.returnBook(LocalDate.now(clock));
    return loan;
  }

  @Transactional(readOnly = true)
  public List<Loan> list(Boolean active) {
    return loanRepository.findAll().stream()
        .filter(loan -> active == null || loan.isActive() == active)
        .toList();
  }
}
