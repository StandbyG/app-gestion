package com.finanzas.app.service;

import com.finanzas.app.dto.EntryFilterForm;
import com.finanzas.app.model.Account;
import com.finanzas.app.model.AccountType;
import com.finanzas.app.model.EntryType;
import com.finanzas.app.model.FinanceEntry;
import com.finanzas.app.model.Loan;
import com.finanzas.app.model.LoanDirection;
import com.finanzas.app.model.MonthClosure;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.AccountRepository;
import com.finanzas.app.repository.BudgetRepository;
import com.finanzas.app.repository.FinanceEntryRepository;
import com.finanzas.app.repository.LoanPaymentRepository;
import com.finanzas.app.repository.LoanRepository;
import com.finanzas.app.repository.MonthClosureRepository;
import com.finanzas.app.repository.SavingsGoalRepository;
import com.finanzas.app.view.MonthlySummaryView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinanceServiceTest {
    @Mock private FinanceEntryRepository financeEntryRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private BudgetRepository budgetRepository;
    @Mock private SavingsGoalRepository savingsGoalRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private LoanPaymentRepository loanPaymentRepository;
    @Mock private MonthClosureRepository monthClosureRepository;

    @Test
    void buildSummaryReturnsPagedEntriesAndRespectsMonthLocks() {
        FinanceService financeService = new FinanceService(financeEntryRepository, accountRepository, budgetRepository, savingsGoalRepository, loanRepository, loanPaymentRepository, monthClosureRepository);
        User user = new User("Ana", "ana@mail.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
        Account account = new Account(user, "General", AccountType.EFECTIVO, "#c7663b");
        ReflectionTestUtils.setField(account, "id", 5L);

        YearMonth openPeriod = YearMonth.of(2026, 3);
        YearMonth closedPeriod = YearMonth.of(2026, 2);
        FinanceEntry currentEntry = new FinanceEntry(user, account, EntryType.GASTO, "Comida", "Mercado", new BigDecimal("45.00"), openPeriod.atDay(10));
        FinanceEntry oldEntry = new FinanceEntry(user, account, EntryType.GASTO, "Transporte", "Taxi", new BigDecimal("18.00"), closedPeriod.atDay(20));
        ReflectionTestUtils.setField(currentEntry, "id", 11L);
        ReflectionTestUtils.setField(oldEntry, "id", 12L);

        when(accountRepository.findByUserOrderByNameAsc(user)).thenReturn(List.of(account));
        when(financeEntryRepository.findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(user, openPeriod.atDay(1), openPeriod.atEndOfMonth())).thenReturn(List.of(currentEntry));
        when(financeEntryRepository.findByUserOrderByEntryDateDescIdDesc(user)).thenReturn(List.of(currentEntry, oldEntry));
        when(financeEntryRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(currentEntry, oldEntry), PageRequest.of(0, 20), 2));
        when(budgetRepository.findByUserAndPeriodOrderByCategoryAsc(user, openPeriod.toString())).thenReturn(List.of());
        when(savingsGoalRepository.findByUserOrderByTargetDateAscNameAsc(user)).thenReturn(List.of());
        when(loanRepository.findByUserOrderByDueDateAscStartDateDesc(user)).thenReturn(List.of());
        when(loanPaymentRepository.sumAmountsByUser(user)).thenReturn(List.of());
        when(monthClosureRepository.findByUserAndPeriod(eq(user), eq(openPeriod.toString()))).thenReturn(Optional.empty());
        when(monthClosureRepository.findByUserAndPeriod(eq(user), eq(closedPeriod.toString()))).thenReturn(Optional.of(new MonthClosure(user, closedPeriod)));

        MonthlySummaryView summary = financeService.buildSummary(user, openPeriod, new EntryFilterForm(), 1);

        assertEquals(2, summary.totalFilteredEntries());
        assertEquals(1, summary.currentPage());
        assertEquals(1, summary.totalPages());
        assertFalse(summary.filteredEntries().get(0).locked());
        assertTrue(summary.filteredEntries().get(1).locked());
    }

    @Test
    void buildSummaryUsesAggregatedLoanPayments() {
        FinanceService financeService = new FinanceService(financeEntryRepository, accountRepository, budgetRepository, savingsGoalRepository, loanRepository, loanPaymentRepository, monthClosureRepository);
        User user = new User("Ana", "ana@mail.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
        Account account = new Account(user, "General", AccountType.EFECTIVO, "#c7663b");
        ReflectionTestUtils.setField(account, "id", 5L);
        YearMonth period = YearMonth.of(2026, 3);
        Loan loan = new Loan(user, LoanDirection.YO_PRESTE, "Prestamo", "Luis", new BigDecimal("100.00"), LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 30), null);
        ReflectionTestUtils.setField(loan, "id", 20L);

        when(accountRepository.findByUserOrderByNameAsc(user)).thenReturn(List.of(account));
        when(financeEntryRepository.findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(user, period.atDay(1), period.atEndOfMonth())).thenReturn(List.of());
        when(financeEntryRepository.findByUserOrderByEntryDateDescIdDesc(user)).thenReturn(List.of());
        when(financeEntryRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));
        when(budgetRepository.findByUserAndPeriodOrderByCategoryAsc(user, period.toString())).thenReturn(List.of());
        when(savingsGoalRepository.findByUserOrderByTargetDateAscNameAsc(user)).thenReturn(List.of());
        when(loanRepository.findByUserOrderByDueDateAscStartDateDesc(user)).thenReturn(List.of(loan));
        when(loanPaymentRepository.sumAmountsByUser(user)).thenReturn(List.of(total(20L, new BigDecimal("35.00"))));
        when(monthClosureRepository.findByUserAndPeriod(eq(user), eq(period.toString()))).thenReturn(Optional.empty());

        MonthlySummaryView summary = financeService.buildSummary(user, period, new EntryFilterForm(), 1);

        assertEquals(1, summary.loans().size());
        assertEquals(new BigDecimal("35.00"), summary.loans().getFirst().paidAmount());
        assertEquals(new BigDecimal("65.00"), summary.loans().getFirst().outstandingAmount());
        verify(loanPaymentRepository, never()).findByLoanOrderByPaymentDateAscIdAsc(any());
    }

    private LoanPaymentRepository.LoanPaymentTotal total(Long loanId, BigDecimal paidAmount) {
        return new LoanPaymentRepository.LoanPaymentTotal() {
            @Override
            public Long getLoanId() {
                return loanId;
            }

            @Override
            public BigDecimal getPaidAmount() {
                return paidAmount;
            }
        };
    }
}
