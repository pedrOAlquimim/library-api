package br.com.library.member;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.library.book.Book;
import br.com.library.book.BookRepository;
import br.com.library.emprestimo.Emprestimo;
import br.com.library.emprestimo.EmprestimoRepository;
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
class MemberControllerTest {

  private static final String VALID_JSON =
      """
      {"name":"Ana","email":"ana@example.com","type":"STUDENT"}
      """;

  @Autowired MockMvc mockMvc;
  @Autowired BookRepository bookRepository;
  @Autowired EmprestimoRepository loanRepository;
  @Autowired MemberRepository memberRepository;

  private Member saveMember(String email) {
    return memberRepository.save(new Student("John", email));
  }

  @Test
  void createStudentReturns201WithTypeRules() throws Exception {
    mockMvc
        .perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.type").value("STUDENT"))
        .andExpect(jsonPath("$.loanLimit").value(3));
  }

  @Test
  void createWithInvalidTypeReturns400() throws Exception {
    mockMvc
        .perform(
            post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON.replace("STUDENT", "VISITOR")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createWithInvalidEmailReturns400() throws Exception {
    mockMvc
        .perform(
            post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON.replace("ana@example.com", "ana")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createWithDuplicateEmailReturns409() throws Exception {
    saveMember("ana@example.com");
    mockMvc
        .perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
        .andExpect(status().isConflict());
  }

  @Test
  void updateKeepingOwnEmailReturns200() throws Exception {
    Member member = saveMember("ana@example.com");
    mockMvc
        .perform(
            put("/members/" + member.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ana Maria\",\"email\":\"ana@example.com\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Ana Maria"))
        .andExpect(jsonPath("$.type").value("STUDENT"));
  }

  @Test
  void updateWithAnotherMembersEmailReturns409() throws Exception {
    saveMember("ana@example.com");
    Member other = saveMember("bia@example.com");
    mockMvc
        .perform(
            put("/members/" + other.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Bia\",\"email\":\"ana@example.com\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void getMissingReturns404() throws Exception {
    mockMvc.perform(get("/members/999999")).andExpect(status().isNotFound());
  }

  @Test
  void deleteReturns204() throws Exception {
    Member member = saveMember("ana@example.com");
    mockMvc.perform(delete("/members/" + member.getId())).andExpect(status().isNoContent());
    mockMvc.perform(get("/members/" + member.getId())).andExpect(status().isNotFound());
  }

  @Test
  void deleteWithLoanHistoryReturns409() throws Exception {
    Member member = saveMember("ana@example.com");
    Book book = bookRepository.save(new Book("Title", "Author", "9780000000001", "Cat", 1));
    Emprestimo loan = new Emprestimo(book, member, LocalDate.of(2026, 1, 1));
    loan.devolver(LocalDate.of(2026, 1, 2));
    loanRepository.save(loan);
    mockMvc.perform(delete("/members/" + member.getId())).andExpect(status().isConflict());
  }
}
