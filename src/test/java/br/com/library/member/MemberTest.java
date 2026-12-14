package br.com.library.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MemberTest {

  @Test
  void studentHasLimit3Period7Fine1() {
    Member student = new Student("Ana", "ana@example.com");
    assertThat(student.loanLimit()).isEqualTo(3);
    assertThat(student.loanPeriodDays()).isEqualTo(7);
    assertThat(student.dailyFine()).isEqualByComparingTo("1.00");
    assertThat(student.type()).isEqualTo(MemberType.STUDENT);
  }

  @Test
  void teacherHasLimit5Period14Fine050() {
    Member teacher = new Teacher("Rui", "rui@example.com");
    assertThat(teacher.loanLimit()).isEqualTo(5);
    assertThat(teacher.loanPeriodDays()).isEqualTo(14);
    assertThat(teacher.dailyFine()).isEqualByComparingTo("0.50");
    assertThat(teacher.type()).isEqualTo(MemberType.TEACHER);
  }

  @Test
  void studentAtLimitCannotBorrow() {
    Member student = new Student("Ana", "ana@example.com");
    assertThatThrownBy(() -> student.checkLoanLimit(3))
        .isInstanceOf(LoanLimitExceededException.class);
    assertThatCode(() -> student.checkLoanLimit(2)).doesNotThrowAnyException();
  }
}
