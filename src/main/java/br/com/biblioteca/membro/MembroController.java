package br.com.biblioteca.membro;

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
@RequestMapping("/membros")
public class MembroController {

  private final MembroService membroService;

  public MembroController(MembroService membroService) {
    this.membroService = membroService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MembroResponse criar(@Valid @RequestBody MembroRequest request) {
    return MembroResponse.de(membroService.criar(request));
  }

  @GetMapping
  public List<MembroResponse> listar() {
    return membroService.listar().stream().map(MembroResponse::de).toList();
  }

  @GetMapping("/{id}")
  public MembroResponse buscar(@PathVariable Long id) {
    return MembroResponse.de(membroService.buscar(id));
  }

  @PutMapping("/{id}")
  public MembroResponse atualizar(
      @PathVariable Long id, @Valid @RequestBody MembroUpdateRequest request) {
    return MembroResponse.de(membroService.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void excluir(@PathVariable Long id) {
    membroService.excluir(id);
  }
}
