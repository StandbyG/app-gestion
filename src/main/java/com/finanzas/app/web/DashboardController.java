package com.finanzas.app.web;

import com.finanzas.app.dto.*;
import com.finanzas.app.model.EntryType;
import com.finanzas.app.model.User;
import com.finanzas.app.service.FinanceService;
import com.finanzas.app.service.UserService;
import com.finanzas.app.view.MonthlySummaryView;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;

@Controller
public class DashboardController {
    private final UserService userService;
    private final FinanceService financeService;
    private final SessionUser sessionUser;

    public DashboardController(UserService userService, FinanceService financeService, SessionUser sessionUser) {
        this.userService = userService;
        this.financeService = financeService;
        this.sessionUser = sessionUser;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "period", required = false) String periodParam,
                            @RequestParam(value = "editEntryId", required = false) Long editEntryId,
                            @ModelAttribute("filterForm") EntryFilterForm filterForm,
                            Model model,
                            HttpSession session) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        YearMonth period = (periodParam == null || periodParam.isBlank()) ? YearMonth.now() : YearMonth.parse(periodParam);
        MonthlySummaryView summary = financeService.buildSummary(user, period, filterForm);

        if (!model.containsAttribute("entryForm")) {
            model.addAttribute("entryForm", financeService.buildEntryForm(user, editEntryId));
        }
        if (!model.containsAttribute("budgetForm")) {
            model.addAttribute("budgetForm", financeService.blankBudgetForm(period));
        }
        if (!model.containsAttribute("goalForm")) {
            model.addAttribute("goalForm", financeService.blankGoalForm());
        }
        if (!model.containsAttribute("accountForm")) {
            model.addAttribute("accountForm", financeService.blankAccountForm());
        }
        if (!model.containsAttribute("loanForm")) {
            model.addAttribute("loanForm", financeService.blankLoanForm());
        }
        if (!model.containsAttribute("loanPaymentForm")) {
            model.addAttribute("loanPaymentForm", financeService.blankLoanPaymentForm());
        }

        model.addAttribute("user", user);
        model.addAttribute("summary", summary);
        model.addAttribute("selectedPeriod", period);
        model.addAttribute("accounts", financeService.listAccounts(user));
        model.addAttribute("loans", financeService.listLoans(user));
        model.addAttribute("entryTypes", EntryType.values());
        return "dashboard";
    }

    @PostMapping("/entries")
    public String saveEntry(@Valid @ModelAttribute("entryForm") EntryForm form,
                            BindingResult bindingResult,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        YearMonth period = form.getEntryDate() == null ? YearMonth.now() : YearMonth.from(form.getEntryDate());
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.entryForm", bindingResult);
            redirectAttributes.addFlashAttribute("entryForm", form);
            return "redirect:/dashboard?period=" + period;
        }

        try {
            financeService.saveEntry(user, form);
            redirectAttributes.addFlashAttribute("successMessage", form.getId() == null ? "Movimiento guardado correctamente." : "Movimiento actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("entryForm", form);
        }
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/entries/{id}/delete")
    public String deleteEntry(@PathVariable Long id,
                              @RequestParam("period") String period,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            financeService.deleteEntry(user, id);
            redirectAttributes.addFlashAttribute("successMessage", "Movimiento eliminado.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/accounts")
    public String createAccount(@Valid @ModelAttribute("accountForm") AccountForm form,
                                BindingResult bindingResult,
                                @RequestParam("period") String period,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.accountForm", bindingResult);
            redirectAttributes.addFlashAttribute("accountForm", form);
            return "redirect:/dashboard?period=" + period;
        }
        try {
            financeService.createAccount(user, form);
            redirectAttributes.addFlashAttribute("successMessage", "Cuenta creada correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/budgets")
    public String saveBudget(@Valid @ModelAttribute("budgetForm") BudgetForm form,
                             BindingResult bindingResult,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.budgetForm", bindingResult);
            redirectAttributes.addFlashAttribute("budgetForm", form);
            return "redirect:/dashboard?period=" + form.getPeriod();
        }
        financeService.saveBudget(user, form);
        redirectAttributes.addFlashAttribute("successMessage", "Presupuesto guardado.");
        return "redirect:/dashboard?period=" + form.getPeriod();
    }

    @PostMapping("/goals")
    public String saveGoal(@Valid @ModelAttribute("goalForm") GoalForm form,
                           BindingResult bindingResult,
                           @RequestParam("period") String period,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.goalForm", bindingResult);
            redirectAttributes.addFlashAttribute("goalForm", form);
            return "redirect:/dashboard?period=" + period;
        }
        try {
            financeService.saveGoal(user, form);
            redirectAttributes.addFlashAttribute("successMessage", "Meta guardada.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/loans")
    public String createLoan(@Valid @ModelAttribute("loanForm") LoanForm form,
                             BindingResult bindingResult,
                             @RequestParam("period") String period,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.loanForm", bindingResult);
            redirectAttributes.addFlashAttribute("loanForm", form);
            return "redirect:/dashboard?period=" + period;
        }
        financeService.createLoan(user, form);
        redirectAttributes.addFlashAttribute("successMessage", "Prestamo registrado.");
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/loan-payments")
    public String addLoanPayment(@Valid @ModelAttribute("loanPaymentForm") LoanPaymentForm form,
                                 BindingResult bindingResult,
                                 @RequestParam("period") String period,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.loanPaymentForm", bindingResult);
            redirectAttributes.addFlashAttribute("loanPaymentForm", form);
            return "redirect:/dashboard?period=" + period;
        }
        try {
            financeService.addLoanPayment(user, form);
            redirectAttributes.addFlashAttribute("successMessage", "Pago de prestamo registrado.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard?period=" + period;
    }

    @PostMapping("/months/close")
    public String closeMonth(@RequestParam("period") String period,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        financeService.closeMonth(user, YearMonth.parse(period));
        redirectAttributes.addFlashAttribute("successMessage", "Mes cerrado. Ya no se podran editar movimientos de ese periodo.");
        return "redirect:/dashboard?period=" + period;
    }

    @GetMapping("/exports/entries.csv")
    public ResponseEntity<byte[]> exportCsv(@ModelAttribute EntryFilterForm filterForm, HttpSession session) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return ResponseEntity.status(302).header(HttpHeaders.LOCATION, "/login").build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("movimientos.csv").build().toString())
                .contentType(new MediaType("text", "csv"))
                .body(financeService.exportEntriesCsv(user, filterForm));
    }

    @GetMapping("/exports/entries.pdf")
    public ResponseEntity<byte[]> exportPdf(@ModelAttribute EntryFilterForm filterForm, HttpSession session) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return ResponseEntity.status(302).header(HttpHeaders.LOCATION, "/login").build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("movimientos.pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(financeService.exportEntriesPdf(user, filterForm));
    }

    private User getAuthenticatedUser(HttpSession session) {
        Long userId = sessionUser.getUserId(session);
        return userId == null ? null : userService.findById(userId);
    }
}