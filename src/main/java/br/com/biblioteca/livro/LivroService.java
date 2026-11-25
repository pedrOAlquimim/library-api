package br.com.biblioteca.livro;

import br.com.biblioteca.common.DuplicidadeException;
import br.com.biblioteca.common.ExclusaoNaoPermitidaException;
import br.com.biblioteca.common.RecursoNaoEncontradoException;
import br.com.biblioteca.emprestimo.EmprestimoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LivroService {

  private final LivroRepository livroRepository;
  private final EmprestimoRepository emprestimoRepository;

  public LivroService(
      LivroRepository livroRepository, EmprestimoRepository emprestimoRepository) {
    this.livroRepository = livroRepository;
    this.emprestimoRepository = emprestimoRepository;
  }

  public Livro criar(LivroRequest request) {
    if (livroRepository.existsByIsbn(request.isbn())) {
      throw new DuplicidadeException("isbn", request.isbn());
    }
    return livroRepository.save(
        new Livro(
            request.titulo(),
            request.autor(),
            request.isbn(),
            request.categoria(),
            request.quantidadeExemplares()));
  }

  @Transactional(readOnly = true)
  public List<Livro> listar() {
    return livroRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Livro buscar(Long id) {
    return livroRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));
  }

  public Livro atualizar(Long id, LivroRequest request) {
    Livro livro = buscar(id);
    if (livroRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
      throw new DuplicidadeException("isbn", request.isbn());
    }
    livro.atualizar(
        request.titulo(),
        request.autor(),
        request.isbn(),
        request.categoria(),
        request.quantidadeExemplares());
    return livro;
  }

  public void excluir(Long id) {
    Livro livro = buscar(id);
    if (emprestimoRepository.existsByLivroId(id)) {
      throw new ExclusaoNaoPermitidaException("Livro", id);
    }
    livroRepository.delete(livro);
  }
}
