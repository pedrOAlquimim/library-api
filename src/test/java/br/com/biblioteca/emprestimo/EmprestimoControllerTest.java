package br.com.biblioteca.emprestimo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.biblioteca.RelogioFixoConfig;
import br.com.biblioteca.livro.Livro;
import br.com.biblioteca.livro.LivroRepository;
import br.com.biblioteca.membro.Aluno;
import br.com.biblioteca.membro.Membro;
import br.com.biblioteca.membro.MembroRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(RelogioFixoConfig.class)
class EmprestimoControllerTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 1, 10);

  @Autowired MockMvc mockMvc;
  @Autowired LivroRepository livroRepository;
  @Autowired MembroRepository membroRepository;
  @Autowired EmprestimoRepository emprestimoRepository;

  private int sequencia = 0;

  private Livro livro(int exemplares) {
    return livroRepository.save(
        new Livro("Título", "Autor", "978000000" + (++sequencia), "Categoria", exemplares));
  }

  private Membro aluno() {
    return membroRepository.save(new Aluno("Ana", "ana" + (++sequencia) + "@exemplo.com"));
  }

  private Emprestimo ativo(Livro livro, Membro membro) {
    return emprestimoRepository.save(new Emprestimo(livro, membro, HOJE));
  }

  private Emprestimo devolvido(Livro livro, Membro membro) {
    Emprestimo emprestimo = new Emprestimo(livro, membro, HOJE);
    emprestimo.devolver(HOJE);
    return emprestimoRepository.save(emprestimo);
  }

  private ResultActions emprestar(Long livroId, Long membroId) throws Exception {
    return mockMvc.perform(
        post("/emprestimos")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"livroId\":" + livroId + ",\"membroId\":" + membroId + "}"));
  }

  @Test
  void emprestarRetorna201ComPrazoDoTipo() throws Exception {
    emprestar(livro(1).getId(), aluno().getId())
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dataPrevista").value("2026-01-17"));
  }

  @Test
  void emprestarLivroInexistenteRetorna404() throws Exception {
    emprestar(999999L, aluno().getId()).andExpect(status().isNotFound());
  }

  @Test
  void emprestarParaMembroInexistenteRetorna404() throws Exception {
    emprestar(livro(1).getId(), 999999L).andExpect(status().isNotFound());
  }

  @Test
  void emprestarSemCamposRetorna400() throws Exception {
    mockMvc
        .perform(post("/emprestimos").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void emprestarUltimoExemplarJaEmprestadoRetorna409() throws Exception {
    Livro livro = livro(1);
    ativo(livro, aluno());
    emprestar(livro.getId(), aluno().getId()).andExpect(status().isConflict());
  }

  @Test
  void emprestarAcimaDoLimiteRetorna422() throws Exception {
    Membro aluno = aluno();
    Livro livro = livro(5);
    for (int i = 0; i < 3; i++) {
      ativo(livro, aluno);
    }
    emprestar(livro.getId(), aluno.getId()).andExpect(status().isUnprocessableContent());
  }

  @Test
  void devolvidosNaoContamNoLimite() throws Exception {
    Membro aluno = aluno();
    Livro livro = livro(5);
    for (int i = 0; i < 3; i++) {
      devolvido(livro, aluno);
    }
    emprestar(livro.getId(), aluno.getId()).andExpect(status().isCreated());
  }

  @Test
  void disponibilidadeVoltaAposDevolucao() throws Exception {
    Livro livro = livro(1);
    Emprestimo emprestimo = ativo(livro, aluno());
    mockMvc
        .perform(post("/emprestimos/" + emprestimo.getId() + "/devolucao"))
        .andExpect(status().isOk());
    emprestar(livro.getId(), aluno().getId()).andExpect(status().isCreated());
  }

  @Test
  void devolverComAtrasoRetornaMulta() throws Exception {
    Emprestimo emprestimo =
        emprestimoRepository.save(new Emprestimo(livro(1), aluno(), LocalDate.of(2026, 1, 1)));
    mockMvc
        .perform(post("/emprestimos/" + emprestimo.getId() + "/devolucao"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.multa").value(2.0))
        .andExpect(jsonPath("$.dataDevolucao").value("2026-01-10"));
  }

  @Test
  void devolverDuasVezesRetorna409() throws Exception {
    Emprestimo emprestimo = devolvido(livro(1), aluno());
    mockMvc
        .perform(post("/emprestimos/" + emprestimo.getId() + "/devolucao"))
        .andExpect(status().isConflict());
  }

  @Test
  void devolverInexistenteRetorna404() throws Exception {
    mockMvc.perform(post("/emprestimos/999999/devolucao")).andExpect(status().isNotFound());
  }

  @Test
  void listarSoAtivos() throws Exception {
    Livro livro = livro(5);
    Membro aluno = aluno();
    ativo(livro, aluno);
    devolvido(livro, aluno);
    mockMvc
        .perform(get("/emprestimos").param("ativos", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
