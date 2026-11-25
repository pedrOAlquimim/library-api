package br.com.biblioteca.livro;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.biblioteca.emprestimo.Emprestimo;
import br.com.biblioteca.emprestimo.EmprestimoRepository;
import br.com.biblioteca.membro.Aluno;
import br.com.biblioteca.membro.MembroRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LivroControllerTest {

  private static final String JSON_VALIDO =
      """
      {"titulo":"Dom Casmurro","autor":"Machado de Assis","isbn":"9780000000001",\
      "categoria":"Romance","quantidadeExemplares":2}
      """;

  @Autowired MockMvc mockMvc;
  @Autowired MembroRepository membroRepository;
  @Autowired EmprestimoRepository emprestimoRepository;
  @Autowired LivroRepository livroRepository;

  private Livro salvar(String isbn) {
    return livroRepository.save(new Livro("Título", "Autor", isbn, "Categoria", 1));
  }

  @Test
  void criarRetorna201() throws Exception {
    mockMvc
        .perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.titulo").value("Dom Casmurro"));
  }

  @Test
  void criarComCamposInvalidosRetorna400() throws Exception {
    String json =
        """
        {"titulo":"","autor":"Machado de Assis","isbn":"123",\
        "categoria":"Romance","quantidadeExemplares":0}
        """;
    mockMvc
        .perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isBadRequest());
  }

  @Test
  void criarComIsbnDuplicadoRetorna409() throws Exception {
    salvar("9780000000001");
    mockMvc
        .perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
        .andExpect(status().isConflict());
  }

  @Test
  void buscarInexistenteRetorna404() throws Exception {
    mockMvc.perform(get("/livros/999999")).andExpect(status().isNotFound());
  }

  @Test
  void listarRetornaTodos() throws Exception {
    salvar("9780000000001");
    salvar("9780000000002");
    mockMvc
        .perform(get("/livros"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  void atualizarMantendoOProprioIsbnRetorna200() throws Exception {
    Livro livro = salvar("9780000000001");
    String json = JSON_VALIDO.replace("Dom Casmurro", "Memórias Póstumas");
    mockMvc
        .perform(
            put("/livros/" + livro.getId()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.titulo").value("Memórias Póstumas"));
  }

  @Test
  void atualizarComIsbnDeOutroLivroRetorna409() throws Exception {
    salvar("9780000000001");
    Livro outro = salvar("9780000000002");
    mockMvc
        .perform(
            put("/livros/" + outro.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO))
        .andExpect(status().isConflict());
  }

  @Test
  void excluirRetorna204() throws Exception {
    Livro livro = salvar("9780000000001");
    mockMvc.perform(delete("/livros/" + livro.getId())).andExpect(status().isNoContent());
    mockMvc.perform(get("/livros/" + livro.getId())).andExpect(status().isNotFound());
  }

  @Test
  void excluirComHistoricoDeEmprestimoRetorna409() throws Exception {
    Livro livro = salvar("9780000000001");
    Aluno aluno = membroRepository.save(new Aluno("Ana", "ana@exemplo.com"));
    Emprestimo emprestimo = new Emprestimo(livro, aluno, LocalDate.of(2026, 1, 1));
    emprestimo.devolver(LocalDate.of(2026, 1, 2));
    emprestimoRepository.save(emprestimo);
    mockMvc.perform(delete("/livros/" + livro.getId())).andExpect(status().isConflict());
  }
}
