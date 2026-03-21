package com.finanzas.app.service;

import com.finanzas.app.dto.AccountForm;
import com.finanzas.app.dto.BudgetForm;
import com.finanzas.app.dto.EntryFilterForm;
import com.finanzas.app.dto.EntryForm;
import com.finanzas.app.dto.GoalForm;
import com.finanzas.app.dto.LoanForm;
import com.finanzas.app.dto.LoanPaymentForm;
import com.finanzas.app.model.Account;
import com.finanzas.app.model.AccountType;
import com.finanzas.app.model.Budget;
import com.finanzas.app.model.EntryType;
import com.finanzas.app.model.FinanceEntry;
import com.finanzas.app.model.Loan;
import com.finanzas.app.model.LoanPayment;
import com.finanzas.app.model.MonthClosure;
import com.finanzas.app.model.SavingsGoal;
import com.finanzas.app.model.User;
import com.finanzas.app.repository.AccountRepository;
import com.finanzas.app.repository.BudgetRepository;
import com.finanzas.app.repository.FinanceEntryRepository;
import com.finanzas.app.repository.LoanPaymentRepository;
import com.finanzas.app.repository.LoanRepository;
import com.finanzas.app.repository.MonthClosureRepository;
import com.finanzas.app.repository.SavingsGoalRepository;
import com.finanzas.app.view.AccountBalanceView;
import com.finanzas.app.view.BudgetStatusView;
import com.finanzas.app.view.CategoryTotalView;
import com.finanzas.app.view.EntryListItemView;
import com.finanzas.app.view.GoalStatusView;
import com.finanzas.app.view.LoanStatusView;
import com.finanzas.app.view.MonthlySummaryView;
import com.finanzas.app.view.TrendPointView;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class FinanceService {
    private final FinanceEntryRepository financeEntryRepository;
    private final AccountRepository accountRepository;
    private final BudgetRepository budgetRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final LoanRepository loanRepository;
    private final LoanPaymentRepository loanPaymentRepository;
    private final MonthClosureRepository monthClosureRepository;

    public FinanceService(FinanceEntryRepository financeEntryRepository,
                          AccountRepository accountRepository,
                          BudgetRepository budgetRepository,
                          SavingsGoalRepository savingsGoalRepository,
                          LoanRepository loanRepository,
                          LoanPaymentRepository loanPaymentRepository,
                          MonthClosureRepository monthClosureRepository) {
        this.financeEntryRepository = financeEntryRepository;
        this.accountRepository = accountRepository;
        this.budgetRepository = budgetRepository;
        this.savingsGoalRepository = savingsGoalRepository;
        this.loanRepository = loanRepository;
        this.loanPaymentRepository = loanPaymentRepository;
        this.monthClosureRepository = monthClosureRepository;
    }

    public void ensureDefaultAccount(User user) {
        if (accountRepository.findByUserOrderByNameAsc(user).isEmpty()) {
            accountRepository.save(new Account(user, "General", AccountType.EFECTIVO, "#c7663b"));
        }
    }

    public List<Account> listAccounts(User user) {
        ensureDefaultAccount(user);
        return accountRepository.findByUserOrderByNameAsc(user);
    }

    public Account createAccount(User user, AccountForm form) {
        if (accountRepository.existsByUserAndNameIgnoreCase(user, form.getName().trim())) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese nombre.");
        }
        return accountRepository.save(new Account(user, form.getName().trim(), form.getType(), form.getColor().trim()));
    }

    public FinanceEntry saveEntry(User user, EntryForm form) {
        checkMonthOpen(user, YearMonth.from(form.getEntryDate()));
        Account account = findAccount(user, form.getAccountId());
        if (form.getId() == null) {
            FinanceEntry entry = new FinanceEntry(user, account, form.getType(), form.getCategory().trim(), form.getDescription().trim(), form.getAmount(), form.getEntryDate());
            return financeEntryRepository.save(entry);
        }

        FinanceEntry entry = findEntry(user, form.getId());
        checkMonthOpen(user, YearMonth.from(entry.getEntryDate()));
        entry.update(account, form.getType(), form.getCategory().trim(), form.getDescription().trim(), form.getAmount(), form.getEntryDate());
        return financeEntryRepository.save(entry);
    }

    public void deleteEntry(User user, Long entryId) {
        FinanceEntry entry = findEntry(user, entryId);
        checkMonthOpen(user, YearMonth.from(entry.getEntryDate()));
        financeEntryRepository.delete(entry);
    }

    public EntryForm buildEntryForm(User user, Long entryId) {
        if (entryId == null) {
            EntryForm form = new EntryForm();
            form.setEntryDate(LocalDate.now());
            List<Account> accounts = listAccounts(user);
            if (!accounts.isEmpty()) {
                form.setAccountId(accounts.getFirst().getId());
            }
            return form;
        }

        FinanceEntry entry = findEntry(user, entryId);
        EntryForm form = new EntryForm();
        form.setId(entry.getId());
        form.setType(entry.getType());
        form.setAccountId(entry.getAccount() == null ? null : entry.getAccount().getId());
        form.setCategory(entry.getCategory());
        form.setDescription(entry.getDescription());
        form.setAmount(entry.getAmount());
        form.setEntryDate(entry.getEntryDate());
        return form;
    }

    public MonthlySummaryView buildSummary(User user, YearMonth period, EntryFilterForm filter) {
        ensureDefaultAccount(user);
        List<FinanceEntry> monthEntries = financeEntryRepository.findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(user, period.atDay(1), period.atEndOfMonth());
        List<FinanceEntry> allEntries = financeEntryRepository.findByUserOrderByEntryDateDescIdDesc(user);
        List<FinanceEntry> filtered = allEntries.stream().filter(matchesFilter(filter)).toList();

        BigDecimal income = sumByType(monthEntries, EntryType.INGRESO);
        BigDecimal expense = sumByType(monthEntries, EntryType.GASTO);

        List<CategoryTotalView> categoryTotals = monthEntries.stream()
                .filter(entry -> entry.getType() == EntryType.GASTO)
                .collect(Collectors.groupingBy(
                        FinanceEntry::getCategory,
                        Collectors.mapping(FinanceEntry::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ))
                .entrySet().stream()
                .map(entry -> new CategoryTotalView(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CategoryTotalView::total).reversed())
                .toList();

        List<EntryListItemView> filteredViews = filtered.stream().limit(40).map(this::toEntryView).toList();
        List<BudgetStatusView> budgets = buildBudgetStatuses(user, period, monthEntries);
        List<GoalStatusView> goals = savingsGoalRepository.findByUserOrderByTargetDateAscNameAsc(user).stream().map(this::toGoalStatus).toList();
        List<LoanStatusView> loans = buildLoanStatuses(user);
        List<AccountBalanceView> accountBalances = buildAccountBalances(user, allEntries);
        List<TrendPointView> trend = buildTrend(user, period);

        return new MonthlySummaryView(period, income, expense, income.subtract(expense), categoryTotals, filteredViews, trend, budgets, goals, loans, accountBalances, isMonthClosed(user, period));
    }

    public Budget saveBudget(User user, BudgetForm form) {
        Budget budget = budgetRepository.findByUserAndPeriodAndCategoryIgnoreCase(user, form.getPeriod().toString(), form.getCategory().trim())
                .map(existing -> {
                    existing.update(form.getLimitAmount());
                    return existing;
                })
                .orElseGet(() -> new Budget(user, form.getPeriod(), form.getCategory().trim(), form.getLimitAmount()));
        return budgetRepository.save(budget);
    }

    public SavingsGoal saveGoal(User user, GoalForm form) {
        if (form.getCurrentAmount().compareTo(form.getTargetAmount()) > 0) {
            throw new IllegalArgumentException("El ahorro actual no puede superar la meta.");
        }

        SavingsGoal goal = form.getId() == null
                ? new SavingsGoal(user, form.getName().trim(), form.getTargetAmount(), form.getCurrentAmount(), form.getTargetDate())
                : savingsGoalRepository.findByIdAndUser(form.getId(), user).orElseThrow(() -> new IllegalArgumentException("Meta no encontrada."));

        if (form.getId() != null) {
            goal.update(form.getName().trim(), form.getTargetAmount(), form.getCurrentAmount(), form.getTargetDate());
        }

        return savingsGoalRepository.save(goal);
    }

    public Loan createLoan(User user, LoanForm form) {
        return loanRepository.save(new Loan(user, form.getDirection(), form.getTitle().trim(), form.getCounterparty().trim(), form.getPrincipalAmount(), form.getStartDate(), form.getDueDate(), trimToNull(form.getNotes())));
    }

    public LoanPayment addLoanPayment(User user, LoanPaymentForm form) {
        Loan loan = loanRepository.findByIdAndUser(form.getLoanId(), user).orElseThrow(() -> new IllegalArgumentException("Prestamo no encontrado."));
        BigDecimal outstanding = calculateOutstanding(loan);
        if (form.getAmount().compareTo(outstanding) > 0) {
            throw new IllegalArgumentException("El pago supera el saldo pendiente.");
        }

        LoanPayment payment = loanPaymentRepository.save(new LoanPayment(loan, form.getAmount(), form.getPaymentDate(), trimToNull(form.getNotes())));
        if (calculateOutstanding(loan).compareTo(BigDecimal.ZERO) == 0) {
            loan.markClosed(true);
            loanRepository.save(loan);
        }
        return payment;
    }

    public void closeMonth(User user, YearMonth period) {
        monthClosureRepository.findByUserAndPeriod(user, period.toString())
                .orElseGet(() -> monthClosureRepository.save(new MonthClosure(user, period)));
    }

    public boolean isMonthClosed(User user, YearMonth period) {
        return monthClosureRepository.findByUserAndPeriod(user, period.toString()).isPresent();
    }

    public byte[] exportEntriesCsv(User user, EntryFilterForm filter) {
        StringBuilder builder = new StringBuilder("fecha,tipo,cuenta,categoria,descripcion,monto\n");
        financeEntryRepository.findByUserOrderByEntryDateDescIdDesc(user).stream()
                .filter(matchesFilter(filter))
                .forEach(entry -> builder.append(entry.getEntryDate()).append(',')
                        .append(entry.getType()).append(',')
                        .append(escape(accountName(entry))).append(',')
                        .append(escape(entry.getCategory())).append(',')
                        .append(escape(entry.getDescription())).append(',')
                        .append(entry.getAmount()).append('\n'));
        return builder.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportEntriesPdf(User user, EntryFilterForm filter) {
        List<EntryListItemView> entries = financeEntryRepository.findByUserOrderByEntryDateDescIdDesc(user).stream()
                .filter(matchesFilter(filter))
                .limit(30)
                .map(this::toEntryView)
                .toList();

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(bold, 14);
                content.newLineAtOffset(50, 760);
                content.showText("Casa Clara - Exportacion de movimientos");
                content.setFont(font, 10);
                int offset = 0;
                for (EntryListItemView entry : entries) {
                    content.newLineAtOffset(0, offset == 0 ? -22 : -16);
                    String line = entry.entryDate() + " | " + entry.type() + " | " + entry.accountName() + " | " + entry.category() + " | " + entry.description() + " | S/ " + entry.amount();
                    content.showText(line.length() > 100 ? line.substring(0, 100) : line);
                    offset += 16;
                    if (offset > 650) {
                        break;
                    }
                }
                content.endText();
            }
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo exportar el PDF.", e);
        }
    }

    public List<Loan> listLoans(User user) {
        return loanRepository.findByUserOrderByDueDateAscStartDateDesc(user);
    }

    public GoalForm blankGoalForm() {
        return new GoalForm();
    }

    public BudgetForm blankBudgetForm(YearMonth period) {
        BudgetForm form = new BudgetForm();
        form.setPeriod(period);
        return form;
    }

    public AccountForm blankAccountForm() {
        return new AccountForm();
    }

    public LoanForm blankLoanForm() {
        return new LoanForm();
    }

    public LoanPaymentForm blankLoanPaymentForm() {
        return new LoanPaymentForm();
    }

    public EntryFilterForm blankFilter() {
        return new EntryFilterForm();
    }

    private List<TrendPointView> buildTrend(User user, YearMonth period) {
        List<TrendPointView> points = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth current = period.minusMonths(i);
            List<FinanceEntry> entries = financeEntryRepository.findByUserAndEntryDateBetweenOrderByEntryDateDescIdDesc(user, current.atDay(1), current.atEndOfMonth());
            BigDecimal income = sumByType(entries, EntryType.INGRESO);
            BigDecimal expense = sumByType(entries, EntryType.GASTO);
            points.add(new TrendPointView(current.format(DateTimeFormatter.ofPattern("MM/yy")), income, expense, income.subtract(expense), barHeight(income), barHeight(expense)));
        }
        return points;
    }

    private int barHeight(BigDecimal amount) {
        if (amount == null) {
            return 8;
        }
        return Math.max(amount.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).intValue(), 8);
    }

    private List<BudgetStatusView> buildBudgetStatuses(User user, YearMonth period, List<FinanceEntry> monthEntries) {
        Map<String, BigDecimal> spendingByCategory = monthEntries.stream()
                .filter(entry -> entry.getType() == EntryType.GASTO)
                .collect(Collectors.groupingBy(
                        FinanceEntry::getCategory,
                        Collectors.mapping(FinanceEntry::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));

        return budgetRepository.findByUserAndPeriodOrderByCategoryAsc(user, period.toString()).stream()
                .map(budget -> {
                    BigDecimal spent = spendingByCategory.getOrDefault(budget.getCategory(), BigDecimal.ZERO);
                    BigDecimal remaining = budget.getLimitAmount().subtract(spent);
                    return new BudgetStatusView(budget.getCategory(), budget.getLimitAmount(), spent, remaining, remaining.compareTo(BigDecimal.ZERO) < 0);
                })
                .toList();
    }

    private List<LoanStatusView> buildLoanStatuses(User user) {
        return loanRepository.findByUserOrderByDueDateAscStartDateDesc(user).stream()
                .map(loan -> {
                    BigDecimal paid = loanPaymentRepository.findByLoanOrderByPaymentDateAscIdAsc(loan).stream()
                            .map(LoanPayment::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal outstanding = loan.getPrincipalAmount().subtract(paid).max(BigDecimal.ZERO);
                    String status;
                    if (outstanding.compareTo(BigDecimal.ZERO) == 0 || loan.isClosed()) {
                        status = "Liquidado";
                    } else if (loan.getDueDate() != null && loan.getDueDate().isBefore(LocalDate.now())) {
                        status = "Vencido";
                    } else if (loan.getDueDate() != null && !loan.getDueDate().isAfter(LocalDate.now().plusDays(7))) {
                        status = "Por vencer";
                    } else {
                        status = "Activo";
                    }
                    return new LoanStatusView(loan.getId(), loan.getTitle(), loan.getCounterparty(), loan.getDirection(), loan.getPrincipalAmount(), paid, outstanding, loan.getDueDate(), status);
                })
                .toList();
    }

    private List<AccountBalanceView> buildAccountBalances(User user, List<FinanceEntry> entries) {
        Map<Long, BigDecimal> totals = new HashMap<>();
        for (FinanceEntry entry : entries) {
            if (entry.getAccount() == null) {
                continue;
            }
            BigDecimal signed = entry.getType() == EntryType.INGRESO ? entry.getAmount() : entry.getAmount().negate();
            totals.merge(entry.getAccount().getId(), signed, BigDecimal::add);
        }
        return listAccounts(user).stream()
                .map(account -> new AccountBalanceView(account.getName(), account.getColor(), account.getType().name(), totals.getOrDefault(account.getId(), BigDecimal.ZERO)))
                .toList();
    }

    private GoalStatusView toGoalStatus(SavingsGoal goal) {
        int percent = goal.getTargetAmount().compareTo(BigDecimal.ZERO) == 0
                ? 0
                : goal.getCurrentAmount().multiply(BigDecimal.valueOf(100)).divide(goal.getTargetAmount(), 0, RoundingMode.HALF_UP).intValue();
        percent = Math.max(0, Math.min(percent, 100));
        return new GoalStatusView(goal.getId(), goal.getName(), goal.getTargetAmount(), goal.getCurrentAmount(), goal.getTargetDate(), percent);
    }

    private EntryListItemView toEntryView(FinanceEntry entry) {
        String accountName = accountName(entry);
        String accountColor = entry.getAccount() == null ? "#8d4323" : entry.getAccount().getColor();
        return new EntryListItemView(entry.getId(), entry.getEntryDate(), entry.getType(), entry.getCategory(), entry.getDescription(), accountName, accountColor, entry.getAmount());
    }

    private String accountName(FinanceEntry entry) {
        return entry.getAccount() == null ? "General" : entry.getAccount().getName();
    }

    private Predicate<FinanceEntry> matchesFilter(EntryFilterForm filter) {
        return entry -> (filter.getFromDate() == null || !entry.getEntryDate().isBefore(filter.getFromDate()))
                && (filter.getToDate() == null || !entry.getEntryDate().isAfter(filter.getToDate()))
                && (filter.getCategory() == null || filter.getCategory().isBlank() || entry.getCategory().toLowerCase().contains(filter.getCategory().trim().toLowerCase()))
                && (filter.getType() == null || entry.getType() == filter.getType())
                && (filter.getAccountId() == null || (entry.getAccount() != null && Objects.equals(entry.getAccount().getId(), filter.getAccountId())))
                && (filter.getMinAmount() == null || entry.getAmount().compareTo(filter.getMinAmount()) >= 0)
                && (filter.getMaxAmount() == null || entry.getAmount().compareTo(filter.getMaxAmount()) <= 0)
                && (filter.getQ() == null || filter.getQ().isBlank() || (entry.getDescription() + " " + entry.getCategory() + " " + accountName(entry)).toLowerCase().contains(filter.getQ().trim().toLowerCase()));
    }

    private BigDecimal calculateOutstanding(Loan loan) {
        BigDecimal paid = loanPaymentRepository.findByLoanOrderByPaymentDateAscIdAsc(loan).stream()
                .map(LoanPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return loan.getPrincipalAmount().subtract(paid).max(BigDecimal.ZERO);
    }

    private BigDecimal sumByType(List<FinanceEntry> entries, EntryType type) {
        return entries.stream()
                .filter(entry -> entry.getType() == type)
                .map(FinanceEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Account findAccount(User user, Long accountId) {
        return accountRepository.findByIdAndUser(accountId, user)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada."));
    }

    private FinanceEntry findEntry(User user, Long entryId) {
        return financeEntryRepository.findByIdAndUser(entryId, user)
                .orElseThrow(() -> new IllegalArgumentException("Movimiento no encontrado."));
    }

    private void checkMonthOpen(User user, YearMonth period) {
        if (isMonthClosed(user, period)) {
            throw new IllegalArgumentException("Ese mes ya fue cerrado y no admite cambios.");
        }
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String escape(String value) {
        String clean = value.replace('"', '\'');
        return '"' + clean + '"';
    }
}
