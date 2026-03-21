package com.finanzas.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "finance_entries")
public class FinanceEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EntryType type;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 160)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate entryDate;

    protected FinanceEntry() {
    }

    public FinanceEntry(User user, Account account, EntryType type, String category, String description, BigDecimal amount, LocalDate entryDate) {
        this.user = user;
        this.account = account;
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.entryDate = entryDate;
    }

    public void update(Account account, EntryType type, String category, String description, BigDecimal amount, LocalDate entryDate) {
        this.account = account;
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.entryDate = entryDate;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Account getAccount() { return account; }
    public EntryType getType() { return type; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getEntryDate() { return entryDate; }
}
