package com.finanzas.app.repository;

import com.finanzas.app.model.MonthClosure;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthClosureRepository extends JpaRepository<MonthClosure, Long> {
    Optional<MonthClosure> findByUserAndPeriod(User user, String period);
    List<MonthClosure> findByUserOrderByPeriodDesc(User user);
}