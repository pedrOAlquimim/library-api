package br.com.biblioteca.livro;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class LivroTest {

  private Livro livroCom2Exemplares() {
    return new Livro("Dom Casmurro", "Machado de Assis", "9780000000001", "Romance", 2);
  }

  @Test
  void permiteEmprestarComExemplarLivre() {
    assertThatCode(() -> livroCom2Exemplares().verificarDisponibilidade(1))
        .doesNotThrowAnyException();
  }

  @Test
  void bloqueiaComTodosExemplaresEmprestados() {
    assertThatThrownBy(() -> livroCom2Exemplares().verificarDisponibilidade(2))
        .isInstanceOf(LivroIndisponivelException.class);
  }
}
