package br.com.biblioteca.relatorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.biblioteca.emprestimo.Emprestimo;
import br.com.biblioteca.emprestimo.EmprestimoRepository;
import br.com.biblioteca.livro.Livro;
import br.com.biblioteca.membro.Aluno;
import br.com.biblioteca.membro.Membro;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RelatorioServiceTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 1, 10);

  private final EmprestimoRepository repo = mock(EmprestimoRepository.class);
  private final Clock clock = Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC);
  private final RelatorioService service = new RelatorioService(repo, clock);
  private final Membro membro = new Aluno("Ana", "ana@exemplo.com");

  private Livro livro(String titulo) {
    return new Livro(titulo, "Autor", "isbn-" + titulo, "Categoria", 10);
  }

  private void emprestimos(Object... livroEQuantidade) {
    List<Emprestimo> todos = new ArrayList<>();
    for (int i = 0; i < livroEQuantidade.length; i += 2) {
      for (int n = 0; n < (int) livroEQuantidade[i + 1]; n++) {
        todos.add(new Emprestimo((Livro) livroEQuantidade[i], membro, HOJE));
      }
    }
    when(repo.findAll()).thenReturn(todos);
  }

  private List<String> titulos(List<LivroMaisEmprestado> lista) {
    return lista.stream().map(LivroMaisEmprestado::titulo).toList();
  }

  @Test
  void ordenaPorTotalDecrescente() {
    emprestimos(livro("A"), 3, livro("B"), 1, livro("C"), 2);
    assertEquals(List.of("A", "C", "B"), titulos(service.maisEmprestados(5)));
  }

  @Test
  void empateOrdenaPorTitulo() {
    emprestimos(livro("B"), 2, livro("A"), 2);
    assertEquals(List.of("A", "B"), titulos(service.maisEmprestados(5)));
  }

  @Test
  void respeitaLimite() {
    emprestimos(livro("A"), 3, livro("B"), 1, livro("C"), 2);
    assertEquals(2, service.maisEmprestados(2).size());
  }

  @Test
  void limiteMaiorQueTotalRetornaTodos() {
    emprestimos(livro("A"), 3, livro("B"), 1, livro("C"), 2);
    assertEquals(3, service.maisEmprestados(10).size());
  }

  @Test
  void atrasadosIgnoraNoPrazoEDevolvidos() {
    Livro livro = livro("A");
    LocalDate passado = LocalDate.of(2026, 1, 1);
    Emprestimo vencido = new Emprestimo(livro, membro, passado);
    Emprestimo noPrazo = new Emprestimo(livro, membro, HOJE);
    Emprestimo vencidoDevolvido = new Emprestimo(livro, membro, passado);
    vencidoDevolvido.devolver(HOJE);
    when(repo.findAll()).thenReturn(List.of(noPrazo, vencidoDevolvido, vencido));

    assertEquals(List.of(vencido), service.atrasados());
  }
}
