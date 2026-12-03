package br.com.library.emprestimo;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmprestimoJaDevolvidoException extends BusinessRuleException {

  public EmprestimoJaDevolvidoException(Long id) {
    super("Empréstimo " + id + " já foi devolvido");
  }
}
