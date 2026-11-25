package br.com.biblioteca.common;

public abstract class RegraNegocioException extends RuntimeException {

  protected RegraNegocioException(String mensagem) {
    super(mensagem);
  }
}
