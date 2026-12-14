package br.com.library.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DeletionNotAllowedException extends BusinessRuleException {

  public DeletionNotAllowedException(String resource, Long id) {
    super("Cannot delete " + resource + " " + id + " because it has linked records");
  }
}
