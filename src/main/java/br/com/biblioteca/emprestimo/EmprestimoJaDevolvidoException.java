package br.com.biblioteca.emprestimo;

import br.com.biblioteca.common.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmprestimoJaDevolvidoException extends RegraNegocioException {

  public EmprestimoJaDevolvidoException(Long id) {
    super("Empréstimo " + id + " já foi devolvido");
  }
}
