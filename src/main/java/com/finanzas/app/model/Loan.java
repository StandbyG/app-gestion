package com.finanzas.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanDirection direction;

    @Column(nullable = false, length = 90)
    private String title;

    @Column(nullable = false, length = 90)
    private String counterparty;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal principalAmount;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate dueDate;

    @Column(length = 220)
    private String notes;

    @Column(nullable = false)
    private boolean closed;

    protected Loan() {
    }

    public Loan(User user, LoanDirection direction, String title, String counterparty, BigDecimal principalAmount, LocalDate startDate, LocalDate dueDate, String notes) {
        this.user = user;
        this.direction = direction;
        this.title = title;
        this.counterparty = counterparty;
        this.principalAmount = principalAmount;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.notes = notes;
        this.closed = false;
    }

    public void markClosed(boolean closed) { this.closed = closed; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public LoanDirection getDirection() { return direction; }
    public String getTitle() { return title; }
    public String getCounterparty() { return counterparty; }
    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getNotes() { return notes; }
    public boolean isClosed() { return closed; }
}