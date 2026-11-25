package br.com.biblioteca.emprestimo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.biblioteca.livro.Livro;
import br.com.biblioteca.membro.Aluno;
import br.com.biblioteca.membro.Membro;
import br.com.biblioteca.membro.Professor;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EmprestimoTest {

  private static final LocalDate INICIO = LocalDate.of(2026, 1, 1);

  private final Livro livro = new Livro("Título", "Autor", "9780000000001", "Categoria", 1);
  private final Membro aluno = new Aluno("Ana", "ana@exemplo.com");
  private final Membro professor = new Professor("Rui", "rui@exemplo.com");

  @Test
  void prazoSegueOTipoDoMembro() {
    assertThat(new Emprestimo(livro, aluno, INICIO).getDataPrevista())
        .isEqualTo(LocalDate.of(2026, 1, 8));
    assertThat(new Emprestimo(livro, professor, INICIO).getDataPrevista())
        .isEqualTo(LocalDate.of(2026, 1, 15));
  }

  @Test
  void atrasaSoDepoisDoDiaPrevisto() {
    Emprestimo emprestimo = new Emprestimo(livro, aluno, INICIO);
    assertThat(emprestimo.isAtrasado(LocalDate.of(2026, 1, 8))).isFalse();
    assertThat(emprestimo.isAtrasado(LocalDate.of(2026, 1, 9))).isTrue();
  }

  @Test
  void devolverNoDiaPrevistoNaoGeraMulta() {
    Emprestimo emprestimo = new Emprestimo(livro, aluno, INICIO);
    emprestimo.devolver(LocalDate.of(2026, 1, 8));
    assertThat(emprestimo.getMulta()).isEqualTo(new BigDecimal("0.00"));
  }

  @Test
  void umDiaDeAtrasoCobraUmaDiaria() {
    Emprestimo doAluno = new Emprestimo(livro, aluno, INICIO);
    doAluno.devolver(LocalDate.of(2026, 1, 9));
    assertThat(doAluno.getMulta()).isEqualTo(new BigDecimal("1.00"));

    Emprestimo doProfessor = new Emprestimo(livro, professor, INICIO);
    doProfessor.devolver(LocalDate.of(2026, 1, 16));
    assertThat(doProfessor.getMulta()).isEqualTo(new BigDecimal("0.50"));
  }

  @Test
  void multaMultiplicaDiasPelaDiariaDoTipo() {
    Emprestimo emprestimo = new Emprestimo(livro, aluno, INICIO);
    emprestimo.devolver(LocalDate.of(2026, 1, 10));
    assertThat(emprestimo.getMulta()).isEqualTo(new BigDecimal("2.00"));
  }

  @Test
  void devolverDuasVezesLancaExcecao() {
    Emprestimo emprestimo = new Emprestimo(livro, aluno, INICIO);
    emprestimo.devolver(LocalDate.of(2026, 1, 8));
    assertThatThrownBy(() -> emprestimo.devolver(LocalDate.of(2026, 1, 9)))
        .isInstanceOf(EmprestimoJaDevolvidoException.class);
  }

  @Test
  void devolvidoNaoEAtivoNemAtrasado() {
    Emprestimo emprestimo = new Emprestimo(livro, aluno, INICIO);
    emprestimo.devolver(LocalDate.of(2026, 1, 8));
    assertThat(emprestimo.isAtivo()).isFalse();
    assertThat(emprestimo.isAtrasado(LocalDate.of(2026, 2, 1))).isFalse();
  }
}
