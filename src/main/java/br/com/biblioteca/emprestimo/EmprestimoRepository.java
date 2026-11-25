package br.com.biblioteca.emprestimo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

  long countByLivroIdAndDataDevolucaoIsNull(Long livroId);

  long countByMembroIdAndDataDevolucaoIsNull(Long membroId);

  boolean existsByLivroId(Long livroId);

  boolean existsByMembroId(Long membroId);
}
