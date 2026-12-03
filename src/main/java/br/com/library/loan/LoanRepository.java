package br.com.library.loan;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

  long countByBookIdAndReturnDateIsNull(Long bookId);

  long countByMemberIdAndReturnDateIsNull(Long memberId);

  boolean existsByBookId(Long bookId);

  boolean existsByMemberId(Long memberId);
}
