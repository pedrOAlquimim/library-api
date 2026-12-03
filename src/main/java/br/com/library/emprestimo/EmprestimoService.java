package br.com.library.emprestimo;

import br.com.library.book.Book;
import br.com.library.book.BookService;
import br.com.library.common.ResourceNotFoundException;
import br.com.library.member.Member;
import br.com.library.member.MemberService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmprestimoService {

  private final EmprestimoRepository emprestimoRepository;
  private final BookService livroService;
  private final MemberService membroService;
  private final Clock clock;

  public EmprestimoService(
      EmprestimoRepository emprestimoRepository,
      BookService livroService,
      MemberService membroService,
      Clock clock) {
    this.emprestimoRepository = emprestimoRepository;
    this.livroService = livroService;
    this.membroService = membroService;
    this.clock = clock;
  }

  public Emprestimo emprestar(EmprestimoRequest request) {
    Book livro = livroService.getById(request.livroId());
    Member membro = membroService.getById(request.membroId());
    livro.checkAvailability(
        emprestimoRepository.countByLivroIdAndDataDevolucaoIsNull(livro.getId()));
    membro.checkLoanLimit(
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
