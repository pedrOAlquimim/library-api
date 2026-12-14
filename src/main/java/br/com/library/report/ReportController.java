package br.com.library.report;

import br.com.library.loan.LoanResponse;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

  private final ReportService reportService;

  public ReportController(ReportService reportService) {
    this.reportService = reportService;
  }

  @GetMapping("/most-borrowed")
  public List<MostBorrowedBook> mostBorrowed(
      @RequestParam(defaultValue = "5") @Min(1) int limit) {
    return reportService.mostBorrowed(limit);
  }

  @GetMapping("/overdue")
  public List<LoanResponse> overdue() {
    return reportService.overdue().stream().map(LoanResponse::from).toList();
  }
}
