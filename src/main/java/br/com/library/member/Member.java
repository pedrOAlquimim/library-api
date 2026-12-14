package br.com.library.member;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import java.math.BigDecimal;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class Member {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  @Column(unique = true)
  private String email;

  protected Member() {}

  protected Member(String name, String email) {
    update(name, email);
  }

  public void update(String name, String email) {
    this.name = name;
    this.email = email;
  }

  public abstract int loanLimit();

  public abstract int loanPeriodDays();

  public abstract BigDecimal dailyFine();

  public abstract MemberType type();

  public void checkLoanLimit(long activeLoans) {
    if (activeLoans >= loanLimit()) {
      throw new LoanLimitExceededException(loanLimit());
    }
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }
}
