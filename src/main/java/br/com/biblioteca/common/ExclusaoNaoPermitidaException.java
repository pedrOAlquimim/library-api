package br.com.biblioteca.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ExclusaoNaoPermitidaException extends RegraNegocioException {

  public ExclusaoNaoPermitidaException(String recurso, Long id) {
    super("Não é possível excluir " + recurso + " " + id + " pois há registros vinculados");
  }
}
