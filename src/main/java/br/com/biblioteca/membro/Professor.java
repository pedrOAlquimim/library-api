package br.com.biblioteca.membro;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("PROFESSOR")
public class Professor extends Membro {

  protected Professor() {}

  public Professor(String nome, String email) {
    super(nome, email);
  }

  @Override
  public int limiteEmprestimos() {
    return 5;
  }

  @Override
  public int prazoDias() {
    return 14;
  }

  @Override
  public BigDecimal multaPorDia() {
    return new BigDecimal("0.50");
  }

  @Override
  public TipoMembro tipo() {
    return TipoMembro.PROFESSOR;
  }
}
