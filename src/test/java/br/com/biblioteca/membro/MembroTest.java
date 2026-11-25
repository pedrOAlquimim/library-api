package br.com.biblioteca.membro;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MembroTest {

  @Test
  void alunoTemLimite3Prazo7Multa1() {
    Membro aluno = new Aluno("Ana", "ana@exemplo.com");
    assertThat(aluno.limiteEmprestimos()).isEqualTo(3);
    assertThat(aluno.prazoDias()).isEqualTo(7);
    assertThat(aluno.multaPorDia()).isEqualByComparingTo("1.00");
    assertThat(aluno.tipo()).isEqualTo(TipoMembro.ALUNO);
  }

  @Test
  void professorTemLimite5Prazo14Multa050() {
    Membro professor = new Professor("Rui", "rui@exemplo.com");
    assertThat(professor.limiteEmprestimos()).isEqualTo(5);
    assertThat(professor.prazoDias()).isEqualTo(14);
    assertThat(professor.multaPorDia()).isEqualByComparingTo("0.50");
    assertThat(professor.tipo()).isEqualTo(TipoMembro.PROFESSOR);
  }

  @Test
  void alunoNoLimiteNaoPodeEmprestar() {
    Membro aluno = new Aluno("Ana", "ana@exemplo.com");
    assertThatThrownBy(() -> aluno.verificarLimite(3))
        .isInstanceOf(LimiteEmprestimosException.class);
    assertThatCode(() -> aluno.verificarLimite(2)).doesNotThrowAnyException();
  }
}
