package com.finanzas.app.repository;

import com.finanzas.app.model.Loan;
import com.finanzas.app.model.LoanPayment;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LoanPaymentRepository extends JpaRepository<LoanPayment, Long> {
    List<LoanPayment> findByLoanOrderByPaymentDateAscIdAsc(Loan loan);

    @Query("select coalesce(sum(lp.amount), 0) from LoanPayment lp where lp.loan = :loan")
    BigDecimal sumAmountByLoan(@Param("loan") Loan loan);

    @Query("select lp.loan.id as loanId, coalesce(sum(lp.amount), 0) as paidAmount from LoanPayment lp where lp.loan.user = :user group by lp.loan.id")
    List<LoanPaymentTotal> sumAmountsByUser(@Param("user") User user);

    interface LoanPaymentTotal {
        Long getLoanId();
        BigDecimal getPaidAmount();
    }
}
