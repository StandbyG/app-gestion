package com.finanzas.app.repository;

import com.finanzas.app.model.FinanceEntry;
import com.finanzas.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FinanceEntryRepository extends JpaRepository<FinanceEntry, Long>, JpaSpecificationExecutor<FinanceEntry> {
    List<FinanceEntry> findByUserOrderByEntryDateDescIdDesc(User user);
    List<FinanceEntry> findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(User user, LocalDate startDate, LocalDate endDate);
    Optional<FinanceEntry> findByIdAndUser(Long id, User user);
}
