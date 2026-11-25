package br.com.biblioteca.membro;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("ALUNO")
public class Aluno extends Membro {

  protected Aluno() {}

  public Aluno(String nome, String email) {
    super(nome, email);
  }

  @Override
  public int limiteEmprestimos() {
    return 3;
  }

  @Override
  public int prazoDias() {
    return 7;
  }

  @Override
  public BigDecimal multaPorDia() {
    return new BigDecimal("1.00");
  }

  @Override
  public TipoMembro tipo() {
    return TipoMembro.ALUNO;
  }
}
