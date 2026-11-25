package br.com.biblioteca.livro;

import br.com.biblioteca.common.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class LivroIndisponivelException extends RegraNegocioException {

  public LivroIndisponivelException(String titulo) {
    super("Livro \"" + titulo + "\" não possui exemplares disponíveis");
  }
}
