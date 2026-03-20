package com.finanzas.app.repository;

import com.finanzas.app.model.FinanceEntry;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FinanceEntryRepository extends JpaRepository<FinanceEntry, Long> {
    List<FinanceEntry> findTop10ByUserOrderByEntryDateDescIdDesc(User user);

    List<FinanceEntry> findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(User user, LocalDate startDate, LocalDate endDate);
}