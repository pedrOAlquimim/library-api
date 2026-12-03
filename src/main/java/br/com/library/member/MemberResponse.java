package br.com.library.member;

import java.math.BigDecimal;

public record MemberResponse(
    Long id,
    String name,
    String email,
    MemberType type,
    int loanLimit,
    int loanPeriodDays,
    BigDecimal dailyFine) {

  public static MemberResponse from(Member member) {
    return new MemberResponse(
        member.getId(),
        member.getName(),
        member.getEmail(),
        member.type(),
        member.loanLimit(),
        member.loanPeriodDays(),
        member.dailyFine());
  }
}
