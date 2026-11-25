package br.com.biblioteca.emprestimo;

import br.com.biblioteca.livro.Livro;
import br.com.biblioteca.membro.Membro;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Emprestimo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Livro livro;

  @ManyToOne(optional = false)
  private Membro membro;

  private LocalDate dataEmprestimo;
  private LocalDate dataPrevista;
  private LocalDate dataDevolucao;

  @Column(precision = 10, scale = 2)
  private BigDecimal multa;

  protected Emprestimo() {}

  public Emprestimo(Livro livro, Membro membro, LocalDate hoje) {
    this.livro = livro;
    this.membro = membro;
    this.dataEmprestimo = hoje;
    this.dataPrevista = hoje.plusDays(membro.prazoDias());
  }

  public boolean isAtivo() {
    return dataDevolucao == null;
  }

  public boolean isAtrasado(LocalDate hoje) {
    return isAtivo() && hoje.isAfter(dataPrevista);
  }

  public void devolver(LocalDate hoje) {
    if (!isAtivo()) {
      throw new EmprestimoJaDevolvidoException(id);
    }
    long diasDeAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevista, hoje));
    this.dataDevolucao = hoje;
    this.multa = membro.multaPorDia().multiply(BigDecimal.valueOf(diasDeAtraso)).setScale(2);
  }

  public Long getId() {
    return id;
  }

  public Livro getLivro() {
    return livro;
  }

  public Membro getMembro() {
    return membro;
  }

  public LocalDate getDataEmprestimo() {
    return dataEmprestimo;
  }

  public LocalDate getDataPrevista() {
    return dataPrevista;
  }

  public LocalDate getDataDevolucao() {
    return dataDevolucao;
  }

  public BigDecimal getMulta() {
    return multa;
  }
}
