package br.com.biblioteca.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicidadeException extends RegraNegocioException {

  public DuplicidadeException(String campo, String valor) {
    super("Já existe registro com " + campo + " " + valor);
  }
}
