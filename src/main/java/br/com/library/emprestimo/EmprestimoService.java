package br.com.library.emprestimo;

import br.com.library.common.ResourceNotFoundException;
import br.com.library.livro.Livro;
import br.com.library.livro.LivroService;
import br.com.library.membro.Membro;
import br.com.library.membro.MembroService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmprestimoService {

  private final EmprestimoRepository emprestimoRepository;
  private final LivroService livroService;
  private final MembroService membroService;
  private final Clock clock;

  public EmprestimoService(
      EmprestimoRepository emprestimoRepository,
      LivroService livroService,
      MembroService membroService,
      Clock clock) {
    this.emprestimoRepository = emprestimoRepository;
    this.livroService = livroService;
    this.membroService = membroService;
    this.clock = clock;
  }

  public Emprestimo emprestar(EmprestimoRequest request) {
    Livro livro = livroService.buscar(request.livroId());
    Membro membro = membroService.buscar(request.membroId());
    livro.verificarDisponibilidade(
        emprestimoRepository.countByLivroIdAndDataDevolucaoIsNull(livro.getId()));
    membro.verificarLimite(
        emprestimoRepository.countByMembroIdAndDataDevolucaoIsNull(membro.getId()));
    return emprestimoRepository.save(new Emprestimo(livro, membro, LocalDate.now(clock)));
  }

  public Emprestimo devolver(Long id) {
    Emprestimo emprestimo =
        emprestimoRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Empréstimo", id));
    emprestimo.devolver(LocalDate.now(clock));
    return emprestimo;
  }

  @Transactional(readOnly = true)
  public List<Emprestimo> listar(Boolean ativos) {
    return emprestimoRepository.findAll().stream()
        .filter(emprestimo -> ativos == null || emprestimo.isAtivo() == ativos)
        .toList();
  }
}
