package com.finanzas.app.repository;

import com.finanzas.app.model.Loan;
import com.finanzas.app.model.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanPaymentRepository extends JpaRepository<LoanPayment, Long> {
    List<LoanPayment> findByLoanOrderByPaymentDateAscIdAsc(Loan loan);
}