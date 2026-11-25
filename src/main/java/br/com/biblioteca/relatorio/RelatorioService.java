package br.com.biblioteca.relatorio;

import br.com.biblioteca.emprestimo.Emprestimo;
import br.com.biblioteca.emprestimo.EmprestimoRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

  private final EmprestimoRepository emprestimoRepository;
  private final Clock clock;

  public RelatorioService(EmprestimoRepository emprestimoRepository, Clock clock) {
    this.emprestimoRepository = emprestimoRepository;
    this.clock = clock;
  }

  public List<LivroMaisEmprestado> maisEmprestados(int limite) {
    return emprestimoRepository.findAll().stream()
        .collect(Collectors.groupingBy(Emprestimo::getLivro, Collectors.counting()))
        .entrySet()
        .stream()
        .map(e -> new LivroMaisEmprestado(e.getKey().getId(), e.getKey().getTitulo(), e.getValue()))
        .sorted(
            Comparator.comparingLong(LivroMaisEmprestado::totalEmprestimos)
                .reversed()
                .thenComparing(LivroMaisEmprestado::titulo))
        .limit(limite)
        .toList();
  }

  public List<Emprestimo> atrasados() {
    LocalDate hoje = LocalDate.now(clock);
    return emprestimoRepository.findAll().stream()
        .filter(e -> e.isAtrasado(hoje))
        .sorted(Comparator.comparing(Emprestimo::getDataPrevista))
        .toList();
  }
}
