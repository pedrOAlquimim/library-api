package br.com.biblioteca.relatorio;

import br.com.biblioteca.emprestimo.EmprestimoResponse;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

  private final RelatorioService relatorioService;

  public RelatorioController(RelatorioService relatorioService) {
    this.relatorioService = relatorioService;
  }

  @GetMapping("/mais-emprestados")
  public List<LivroMaisEmprestado> maisEmprestados(
      @RequestParam(defaultValue = "5") @Min(1) int limite) {
    return relatorioService.maisEmprestados(limite);
  }

  @GetMapping("/atrasados")
  public List<EmprestimoResponse> atrasados() {
    return relatorioService.atrasados().stream().map(EmprestimoResponse::de).toList();
  }
}
