package br.com.biblioteca.membro;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.biblioteca.emprestimo.Emprestimo;
import br.com.biblioteca.emprestimo.EmprestimoRepository;
import br.com.biblioteca.livro.Livro;
import br.com.biblioteca.livro.LivroRepository;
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
class MembroControllerTest {

  private static final String JSON_VALIDO =
      """
      {"nome":"Ana","email":"ana@exemplo.com","tipo":"ALUNO"}
      """;

  @Autowired MockMvc mockMvc;
  @Autowired LivroRepository livroRepository;
  @Autowired EmprestimoRepository emprestimoRepository;
  @Autowired MembroRepository membroRepository;

  private Membro salvar(String email) {
    return membroRepository.save(new Aluno("Fulano", email));
  }

  @Test
  void criarAlunoRetorna201ComRegrasDoTipo() throws Exception {
    mockMvc
        .perform(post("/membros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.tipo").value("ALUNO"))
        .andExpect(jsonPath("$.limiteEmprestimos").value(3));
  }

  @Test
  void criarComTipoInvalidoRetorna400() throws Exception {
    mockMvc
        .perform(
            post("/membros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO.replace("ALUNO", "VISITANTE")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void criarComEmailInvalidoRetorna400() throws Exception {
    mockMvc
        .perform(
            post("/membros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON_VALIDO.replace("ana@exemplo.com", "ana")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void criarComEmailDuplicadoRetorna409() throws Exception {
    salvar("ana@exemplo.com");
    mockMvc
        .perform(post("/membros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
        .andExpect(status().isConflict());
  }

  @Test
  void atualizarMantendoOProprioEmailRetorna200() throws Exception {
    Membro membro = salvar("ana@exemplo.com");
    mockMvc
        .perform(
            put("/membros/" + membro.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Ana Maria\",\"email\":\"ana@exemplo.com\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Ana Maria"))
        .andExpect(jsonPath("$.tipo").value("ALUNO"));
  }

  @Test
  void atualizarComEmailDeOutroMembroRetorna409() throws Exception {
    salvar("ana@exemplo.com");
    Membro outro = salvar("bia@exemplo.com");
    mockMvc
        .perform(
            put("/membros/" + outro.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Bia\",\"email\":\"ana@exemplo.com\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void buscarInexistenteRetorna404() throws Exception {
    mockMvc.perform(get("/membros/999999")).andExpect(status().isNotFound());
  }

  @Test
  void excluirRetorna204() throws Exception {
    Membro membro = salvar("ana@exemplo.com");
    mockMvc.perform(delete("/membros/" + membro.getId())).andExpect(status().isNoContent());
    mockMvc.perform(get("/membros/" + membro.getId())).andExpect(status().isNotFound());
  }

  @Test
  void excluirComHistoricoDeEmprestimoRetorna409() throws Exception {
    Membro membro = salvar("ana@exemplo.com");
    Livro livro = livroRepository.save(new Livro("Título", "Autor", "9780000000001", "Cat", 1));
    Emprestimo emprestimo = new Emprestimo(livro, membro, LocalDate.of(2026, 1, 1));
    emprestimo.devolver(LocalDate.of(2026, 1, 2));
    emprestimoRepository.save(emprestimo);
    mockMvc.perform(delete("/membros/" + membro.getId())).andExpect(status().isConflict());
  }
}
