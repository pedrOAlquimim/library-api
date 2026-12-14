package br.com.library.member;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class LoanLimitExceededException extends BusinessRuleException {

  public LoanLimitExceededException(int limit) {
    super("Limit of " + limit + " active loans reached");
  }
}
