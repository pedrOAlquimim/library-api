package br.com.library.relatorio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.library.FixedClockConfig;
import br.com.library.book.Book;
import br.com.library.book.BookRepository;
import br.com.library.emprestimo.Emprestimo;
import br.com.library.emprestimo.EmprestimoRepository;
import br.com.library.member.Member;
import br.com.library.member.MemberRepository;
import br.com.library.member.Student;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(FixedClockConfig.class)
class RelatorioControllerTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 1, 10);

  @Autowired MockMvc mockMvc;
  @Autowired BookRepository livroRepository;
  @Autowired MemberRepository membroRepository;
  @Autowired EmprestimoRepository emprestimoRepository;

  private Book livro(String titulo, String isbn) {
    return livroRepository.save(new Book(titulo, "Autor", isbn, "Categoria", 10));
  }

  private Member aluno() {
    return membroRepository.save(new Student("Ana", "ana@exemplo.com"));
  }

  @Test
  void maisEmprestadosRetornaLista() throws Exception {
    Member aluno = aluno();
    Book popular = livro("Popular", "9780000001");
    Book raro = livro("Raro", "9780000002");
    emprestimoRepository.save(new Emprestimo(popular, aluno, HOJE));
    emprestimoRepository.save(new Emprestimo(popular, aluno, HOJE));
    emprestimoRepository.save(new Emprestimo(raro, aluno, HOJE));

    mockMvc
        .perform(get("/relatorios/mais-emprestados"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].titulo").value("Popular"));
  }

  @Test
  void limiteZeroRetorna400() throws Exception {
    mockMvc
        .perform(get("/relatorios/mais-emprestados").param("limite", "0"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void atrasadosRetornaSoVencidosAtivos() throws Exception {
    Member aluno = aluno();
    Book livro = livro("Livro", "9780000003");
    LocalDate passado = LocalDate.of(2026, 1, 1);
    emprestimoRepository.save(new Emprestimo(livro, aluno, passado));
    emprestimoRepository.save(new Emprestimo(livro, aluno, HOJE));
    Emprestimo devolvido = new Emprestimo(livro, aluno, passado);
    devolvido.devolver(HOJE);
    emprestimoRepository.save(devolvido);

    mockMvc
        .perform(get("/relatorios/atrasados"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
