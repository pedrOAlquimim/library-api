package br.com.library.book;

import br.com.library.common.DeletionNotAllowedException;
import br.com.library.common.DuplicateException;
import br.com.library.common.ResourceNotFoundException;
import br.com.library.emprestimo.EmprestimoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

  private final BookRepository bookRepository;
  private final EmprestimoRepository loanRepository;

  public BookService(BookRepository bookRepository, EmprestimoRepository loanRepository) {
    this.bookRepository = bookRepository;
    this.loanRepository = loanRepository;
  }

  public Book create(BookRequest request) {
    if (bookRepository.existsByIsbn(request.isbn())) {
      throw new DuplicateException("isbn", request.isbn());
    }
    return bookRepository.save(
        new Book(
            request.title(),
            request.author(),
            request.isbn(),
            request.category(),
            request.totalCopies()));
  }

  @Transactional(readOnly = true)
  public List<Book> list() {
    return bookRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Book getById(Long id) {
    return bookRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Book", id));
  }

  public Book update(Long id, BookRequest request) {
    Book book = getById(id);
    if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
      throw new DuplicateException("isbn", request.isbn());
    }
    book.update(
        request.title(),
        request.author(),
        request.isbn(),
        request.category(),
        request.totalCopies());
    return book;
  }

  public void delete(Long id) {
    Book book = getById(id);
    if (loanRepository.existsByLivroId(id)) {
      throw new DeletionNotAllowedException("Book", id);
    }
    bookRepository.delete(book);
  }
}
