package br.com.library.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateException extends BusinessRuleException {

  public DuplicateException(String field, String value) {
    super("A record with " + field + " " + value + " already exists");
  }
}
