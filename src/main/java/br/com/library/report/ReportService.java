package br.com.library.report;

import br.com.library.loan.Loan;
import br.com.library.loan.LoanRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportService {

  private final LoanRepository loanRepository;
  private final Clock clock;

  public ReportService(LoanRepository loanRepository, Clock clock) {
    this.loanRepository = loanRepository;
    this.clock = clock;
  }

  public List<MostBorrowedBook> mostBorrowed(int limit) {
    return loanRepository.findAll().stream()
        .collect(Collectors.groupingBy(Loan::getBook, Collectors.counting()))
        .entrySet()
        .stream()
        .map(e -> new MostBorrowedBook(e.getKey().getId(), e.getKey().getTitle(), e.getValue()))
        .sorted(
            Comparator.comparingLong(MostBorrowedBook::totalLoans)
                .reversed()
                .thenComparing(MostBorrowedBook::title))
        .limit(limit)
        .toList();
  }

  public List<Loan> overdue() {
    LocalDate today = LocalDate.now(clock);
    return loanRepository.findAll().stream()
        .filter(loan -> loan.isOverdue(today))
        .sorted(Comparator.comparing(Loan::getDueDate))
        .toList();
  }
}
