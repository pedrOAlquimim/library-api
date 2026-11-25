package br.com.biblioteca.membro;

import br.com.biblioteca.common.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class LimiteEmprestimosException extends RegraNegocioException {

  public LimiteEmprestimosException(int limite) {
    super("Limite de " + limite + " empréstimos ativos atingido");
  }
}
