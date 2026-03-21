package com.finanzas.app.repository;

import com.finanzas.app.model.Loan;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserOrderByDueDateAscStartDateDesc(User user);
    Optional<Loan> findByIdAndUser(Long id, User user);
}