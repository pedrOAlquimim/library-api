package br.com.library.membro;

import br.com.library.common.DeletionNotAllowedException;
import br.com.library.common.DuplicateException;
import br.com.library.common.ResourceNotFoundException;
import br.com.library.emprestimo.EmprestimoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MembroService {

  private final MembroRepository membroRepository;
  private final EmprestimoRepository emprestimoRepository;

  public MembroService(
      MembroRepository membroRepository, EmprestimoRepository emprestimoRepository) {
    this.membroRepository = membroRepository;
    this.emprestimoRepository = emprestimoRepository;
  }

  public Membro criar(MembroRequest request) {
    if (membroRepository.existsByEmail(request.email())) {
      throw new DuplicateException("email", request.email());
    }
    Membro membro =
        switch (request.tipo()) {
          case ALUNO -> new Aluno(request.nome(), request.email());
          case PROFESSOR -> new Professor(request.nome(), request.email());
        };
    return membroRepository.save(membro);
  }

  @Transactional(readOnly = true)
  public List<Membro> listar() {
    return membroRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Membro buscar(Long id) {
    return membroRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Membro", id));
  }

  public Membro atualizar(Long id, MembroUpdateRequest request) {
    Membro membro = buscar(id);
    if (membroRepository.existsByEmailAndIdNot(request.email(), id)) {
      throw new DuplicateException("email", request.email());
    }
    membro.atualizar(request.nome(), request.email());
    return membro;
  }

  public void excluir(Long id) {
    Membro membro = buscar(id);
    if (emprestimoRepository.existsByMembroId(id)) {
      throw new DeletionNotAllowedException("Membro", id);
    }
    membroRepository.delete(membro);
  }
}
