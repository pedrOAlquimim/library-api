package br.com.biblioteca.membro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.math.BigDecimal;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Membro {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nome;

  @Column(unique = true)
  private String email;

  protected Membro() {}

  protected Membro(String nome, String email) {
    atualizar(nome, email);
  }

  public void atualizar(String nome, String email) {
    this.nome = nome;
    this.email = email;
  }

  public abstract int limiteEmprestimos();

  public abstract int prazoDias();

  public abstract BigDecimal multaPorDia();

  public abstract TipoMembro tipo();

  public void verificarLimite(long emprestimosAtivos) {
    if (emprestimosAtivos >= limiteEmprestimos()) {
      throw new LimiteEmprestimosException(limiteEmprestimos());
    }
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getEmail() {
    return email;
  }
}
