package br.com.library.member;

import br.com.library.common.DeletionNotAllowedException;
import br.com.library.common.DuplicateException;
import br.com.library.common.ResourceNotFoundException;
import br.com.library.emprestimo.EmprestimoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

  private final MemberRepository memberRepository;
  private final EmprestimoRepository loanRepository;

  public MemberService(MemberRepository memberRepository, EmprestimoRepository loanRepository) {
    this.memberRepository = memberRepository;
    this.loanRepository = loanRepository;
  }

  public Member create(MemberRequest request) {
    if (memberRepository.existsByEmail(request.email())) {
      throw new DuplicateException("email", request.email());
    }
    Member member =
        switch (request.type()) {
          case STUDENT -> new Student(request.name(), request.email());
          case TEACHER -> new Teacher(request.name(), request.email());
        };
    return memberRepository.save(member);
  }

  @Transactional(readOnly = true)
  public List<Member> list() {
    return memberRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Member getById(Long id) {
    return memberRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Member", id));
  }

  public Member update(Long id, MemberUpdateRequest request) {
    Member member = getById(id);
    if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
      throw new DuplicateException("email", request.email());
    }
    member.update(request.name(), request.email());
    return member;
  }

  public void delete(Long id) {
    Member member = getById(id);
    if (loanRepository.existsByMembroId(id)) {
      throw new DeletionNotAllowedException("Member", id);
    }
    memberRepository.delete(member);
  }
}
