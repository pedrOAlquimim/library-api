package br.com.library.member;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("TEACHER")
public class Teacher extends Member {

  protected Teacher() {}

  public Teacher(String name, String email) {
    super(name, email);
  }

  @Override
  public int loanLimit() {
    return 5;
  }

  @Override
  public int loanPeriodDays() {
    return 14;
  }

  @Override
  public BigDecimal dailyFine() {
    return new BigDecimal("0.50");
  }

  @Override
  public MemberType type() {
    return MemberType.TEACHER;
  }
}
