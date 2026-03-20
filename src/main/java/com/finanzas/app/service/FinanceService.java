package com.finanzas.app.service;

import com.finanzas.app.dto.EntryForm;
import com.finanzas.app.model.EntryType;
import com.finanzas.app.model.FinanceEntry;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.FinanceEntryRepository;
import com.finanzas.app.view.CategoryTotalView;
import com.finanzas.app.view.MonthlySummaryView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FinanceService {
    private final FinanceEntryRepository financeEntryRepository;

    public FinanceService(FinanceEntryRepository financeEntryRepository) {
        this.financeEntryRepository = financeEntryRepository;
    }

    public FinanceEntry createEntry(User user, EntryForm form) {
        FinanceEntry entry = new FinanceEntry(
                user,
                form.getType(),
                form.getCategory().trim(),
                form.getDescription().trim(),
                form.getAmount(),
                form.getEntryDate()
        );
        return financeEntryRepository.save(entry);
    }

    public MonthlySummaryView buildSummary(User user, YearMonth period) {
        LocalDate start = period.atDay(1);
        LocalDate end = period.atEndOfMonth();
        List<FinanceEntry> entries = financeEntryRepository.findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(user, start, end);
        List<FinanceEntry> recentEntries = financeEntryRepository.findTop10ByUserOrderByEntryDateDescIdDesc(user);

        BigDecimal income = sumByType(entries, EntryType.INGRESO);
        BigDecimal expense = sumByType(entries, EntryType.GASTO);

        List<CategoryTotalView> expensesByCategory = entries.stream()
                .filter(entry -> entry.getType() == EntryType.GASTO)
                .collect(Collectors.groupingBy(
                        FinanceEntry::getCategory,
                        Collectors.mapping(FinanceEntry::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ))
                .entrySet().stream()
                .map(entry -> new CategoryTotalView(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CategoryTotalView::total).reversed())
                .toList();

        return new MonthlySummaryView(period, income, expense, income.subtract(expense), expensesByCategory, recentEntries);
    }

    private BigDecimal sumByType(List<FinanceEntry> entries, EntryType type) {
        return entries.stream()
                .filter(entry -> entry.getType() == type)
                .map(FinanceEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}