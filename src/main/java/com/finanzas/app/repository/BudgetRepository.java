package com.finanzas.app.repository;

import com.finanzas.app.model.Budget;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserAndPeriodOrderByCategoryAsc(User user, String period);
    Optional<Budget> findByUserAndPeriodAndCategoryIgnoreCase(User user, String period, String category);
}