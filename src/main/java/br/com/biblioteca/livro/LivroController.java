package br.com.biblioteca.livro;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/livros")
public class LivroController {

  private final LivroService livroService;

  public LivroController(LivroService livroService) {
    this.livroService = livroService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LivroResponse criar(@Valid @RequestBody LivroRequest request) {
    return LivroResponse.de(livroService.criar(request));
  }

  @GetMapping
  public List<LivroResponse> listar() {
    return livroService.listar().stream().map(LivroResponse::de).toList();
  }

  @GetMapping("/{id}")
  public LivroResponse buscar(@PathVariable Long id) {
    return LivroResponse.de(livroService.buscar(id));
  }

  @PutMapping("/{id}")
  public LivroResponse atualizar(@PathVariable Long id, @Valid @RequestBody LivroRequest request) {
    return LivroResponse.de(livroService.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void excluir(@PathVariable Long id) {
    livroService.excluir(id);
  }
}
