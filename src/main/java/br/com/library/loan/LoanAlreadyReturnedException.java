package br.com.library.loan;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LoanAlreadyReturnedException extends BusinessRuleException {

  public LoanAlreadyReturnedException(Long id) {
    super("Loan " + id + " has already been returned");
  }
}
