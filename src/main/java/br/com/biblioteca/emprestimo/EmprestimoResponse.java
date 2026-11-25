package br.com.biblioteca.emprestimo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmprestimoResponse(
    Long id,
    Long livroId,
    String tituloLivro,
    Long membroId,
    String nomeMembro,
    LocalDate dataEmprestimo,
    LocalDate dataPrevista,
    LocalDate dataDevolucao,
    BigDecimal multa) {

  public static EmprestimoResponse de(Emprestimo emprestimo) {
    return new EmprestimoResponse(
        emprestimo.getId(),
        emprestimo.getLivro().getId(),
        emprestimo.getLivro().getTitulo(),
        emprestimo.getMembro().getId(),
        emprestimo.getMembro().getNome(),
        emprestimo.getDataEmprestimo(),
        emprestimo.getDataPrevista(),
        emprestimo.getDataDevolucao(),
        emprestimo.getMulta());
  }
}
