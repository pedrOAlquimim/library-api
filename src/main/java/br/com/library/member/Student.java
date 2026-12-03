package br.com.library.member;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("STUDENT")
public class Student extends Member {

  protected Student() {}

  public Student(String name, String email) {
    super(name, email);
  }

  @Override
  public int loanLimit() {
    return 3;
  }

  @Override
  public int loanPeriodDays() {
    return 7;
  }

  @Override
  public BigDecimal dailyFine() {
    return new BigDecimal("1.00");
  }

  @Override
  public MemberType type() {
    return MemberType.STUDENT;
  }
}
