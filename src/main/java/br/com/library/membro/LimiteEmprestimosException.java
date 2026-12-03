package br.com.library.membro;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class LimiteEmprestimosException extends BusinessRuleException {

  public LimiteEmprestimosException(int limite) {
    super("Limite de " + limite + " empréstimos ativos atingido");
  }
}
