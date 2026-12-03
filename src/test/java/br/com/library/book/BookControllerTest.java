package br.com.library.book;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.library.emprestimo.Emprestimo;
import br.com.library.emprestimo.EmprestimoRepository;
import br.com.library.member.MemberRepository;
import br.com.library.member.Student;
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
class BookControllerTest {

  private static final String VALID_JSON =
      """
      {"title":"Dom Casmurro","author":"Machado de Assis","isbn":"9780000000001",\
      "category":"Romance","totalCopies":2}
      """;

  @Autowired MockMvc mockMvc;
  @Autowired MemberRepository memberRepository;
  @Autowired EmprestimoRepository loanRepository;
  @Autowired BookRepository bookRepository;

  private Book saveBook(String isbn) {
    return bookRepository.save(new Book("Title", "Author", isbn, "Category", 1));
  }

  @Test
  void createReturns201() throws Exception {
    mockMvc
        .perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.title").value("Dom Casmurro"));
  }

  @Test
  void createWithInvalidFieldsReturns400() throws Exception {
    String json =
        """
        {"title":"","author":"Machado de Assis","isbn":"123",\
        "category":"Romance","totalCopies":0}
        """;
    mockMvc
        .perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createWithDuplicateIsbnReturns409() throws Exception {
    saveBook("9780000000001");
    mockMvc
        .perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
        .andExpect(status().isConflict());
  }

  @Test
  void getMissingReturns404() throws Exception {
    mockMvc.perform(get("/books/999999")).andExpect(status().isNotFound());
  }

  @Test
  void listReturnsAll() throws Exception {
    saveBook("9780000000001");
    saveBook("9780000000002");
    mockMvc
        .perform(get("/books"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  void updateKeepingOwnIsbnReturns200() throws Exception {
    Book book = saveBook("9780000000001");
    String json = VALID_JSON.replace("Dom Casmurro", "Memórias Póstumas");
    mockMvc
        .perform(
            put("/books/" + book.getId()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Memórias Póstumas"));
  }

  @Test
  void updateWithAnotherBooksIsbnReturns409() throws Exception {
    saveBook("9780000000001");
    Book other = saveBook("9780000000002");
    mockMvc
        .perform(
            put("/books/" + other.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON))
        .andExpect(status().isConflict());
  }

  @Test
  void deleteReturns204() throws Exception {
    Book book = saveBook("9780000000001");
    mockMvc.perform(delete("/books/" + book.getId())).andExpect(status().isNoContent());
    mockMvc.perform(get("/books/" + book.getId())).andExpect(status().isNotFound());
  }

  @Test
  void deleteWithLoanHistoryReturns409() throws Exception {
    Book book = saveBook("9780000000001");
    Student student = memberRepository.save(new Student("Ana", "ana@example.com"));
    Emprestimo loan = new Emprestimo(book, student, LocalDate.of(2026, 1, 1));
    loan.devolver(LocalDate.of(2026, 1, 2));
    loanRepository.save(loan);
    mockMvc.perform(delete("/books/" + book.getId())).andExpect(status().isConflict());
  }
}
