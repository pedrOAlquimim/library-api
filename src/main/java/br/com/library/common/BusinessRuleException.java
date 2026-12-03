package br.com.library.common;

public abstract class BusinessRuleException extends RuntimeException {

  protected BusinessRuleException(String message) {
    super(message);
  }
}
