package br.com.library.book;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class BookUnavailableException extends BusinessRuleException {

  public BookUnavailableException(String title) {
    super("Book \"" + title + "\" has no copies available");
  }
}
