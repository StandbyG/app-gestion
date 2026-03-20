package com.finanzas.app.web;

import com.finanzas.app.dto.EntryForm;
import com.finanzas.app.model.EntryType;
import com.finanzas.app.model.User;
import com.finanzas.app.service.FinanceService;
import com.finanzas.app.service.UserService;
import com.finanzas.app.view.MonthlySummaryView;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
                            Model model,
                            HttpSession session) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        YearMonth period = (periodParam == null || periodParam.isBlank()) ? YearMonth.now() : YearMonth.parse(periodParam);
        MonthlySummaryView summary = financeService.buildSummary(user, period);

        if (!model.containsAttribute("entryForm")) {
            EntryForm form = new EntryForm();
            form.setType(EntryType.GASTO);
            model.addAttribute("entryForm", form);
        }

        model.addAttribute("user", user);
        model.addAttribute("summary", summary);
        model.addAttribute("selectedPeriod", period);
        return "dashboard";
    }

    @PostMapping("/entries")
    public String createEntry(@Valid @ModelAttribute("entryForm") EntryForm form,
                              BindingResult bindingResult,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        String redirectPeriod = form.getEntryDate() == null ? YearMonth.now().toString() : YearMonth.from(form.getEntryDate()).toString();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.entryForm", bindingResult);
            redirectAttributes.addFlashAttribute("entryForm", form);
            return "redirect:/dashboard?period=" + redirectPeriod;
        }

        financeService.createEntry(user, form);
        redirectAttributes.addFlashAttribute("successMessage", "Movimiento guardado correctamente.");
        return "redirect:/dashboard?period=" + redirectPeriod;
    }

    private User getAuthenticatedUser(HttpSession session) {
        Long userId = sessionUser.getUserId(session);
        if (userId == null) {
            return null;
        }
        return userService.findById(userId);
    }
}