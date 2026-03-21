package com.finanzas.app.repository;

import com.finanzas.app.model.SavingsGoal;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    List<SavingsGoal> findByUserOrderByTargetDateAscNameAsc(User user);
    Optional<SavingsGoal> findByIdAndUser(Long id, User user);
}