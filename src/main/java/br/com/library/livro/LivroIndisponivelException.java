package br.com.library.livro;

import br.com.library.common.BusinessRuleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LivroIndisponivelException extends BusinessRuleException {

  public LivroIndisponivelException(String titulo) {
    super("Livro \"" + titulo + "\" não possui exemplares disponíveis");
  }
}
