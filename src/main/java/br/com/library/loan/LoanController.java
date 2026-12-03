package br.com.library.loan;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loans")
public class LoanController {

  private final LoanService loanService;

  public LoanController(LoanService loanService) {
    this.loanService = loanService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LoanResponse lend(@Valid @RequestBody LoanRequest request) {
    return LoanResponse.from(loanService.lend(request));
  }

  @PostMapping("/{id}/return")
  public LoanResponse returnBook(@PathVariable Long id) {
    return LoanResponse.from(loanService.returnBook(id));
  }

  @GetMapping
  public List<LoanResponse> list(@RequestParam(required = false) Boolean active) {
    return loanService.list(active).stream().map(LoanResponse::from).toList();
  }
}
