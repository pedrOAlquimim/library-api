package br.com.biblioteca.emprestimo;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

  private final EmprestimoService emprestimoService;

  public EmprestimoController(EmprestimoService emprestimoService) {
    this.emprestimoService = emprestimoService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EmprestimoResponse emprestar(@Valid @RequestBody EmprestimoRequest request) {
    return EmprestimoResponse.de(emprestimoService.emprestar(request));
  }

  @PostMapping("/{id}/devolucao")
  public EmprestimoResponse devolver(@PathVariable Long id) {
    return EmprestimoResponse.de(emprestimoService.devolver(id));
  }

  @GetMapping
  public List<EmprestimoResponse> listar(@RequestParam(required = false) Boolean ativos) {
    return emprestimoService.listar(ativos).stream().map(EmprestimoResponse::de).toList();
  }
}
