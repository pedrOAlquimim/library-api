package br.com.library.loan;

import br.com.library.book.Book;
import br.com.library.member.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Loan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Book book;

  @ManyToOne(optional = false)
  private Member member;

  private LocalDate loanDate;
  private LocalDate dueDate;
  private LocalDate returnDate;

  @Column(precision = 10, scale = 2)
  private BigDecimal fine;

  protected Loan() {}

  public Loan(Book book, Member member, LocalDate today) {
    this.book = book;
    this.member = member;
    this.loanDate = today;
    this.dueDate = today.plusDays(member.loanPeriodDays());
  }

  public boolean isActive() {
    return returnDate == null;
  }

  public boolean isOverdue(LocalDate today) {
    return isActive() && today.isAfter(dueDate);
  }

  public void returnBook(LocalDate today) {
    if (!isActive()) {
      throw new LoanAlreadyReturnedException(id);
    }
    long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
    this.returnDate = today;
    this.fine = member.dailyFine().multiply(BigDecimal.valueOf(daysLate)).setScale(2);
  }

  public Long getId() {
    return id;
  }

  public Book getBook() {
    return book;
  }

  public Member getMember() {
    return member;
  }

  public LocalDate getLoanDate() {
    return loanDate;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public LocalDate getReturnDate() {
    return returnDate;
  }

  public BigDecimal getFine() {
    return fine;
  }
}
