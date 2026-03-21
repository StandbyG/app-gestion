package com.finanzas.app.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "budgets", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "period", "category"}))
public class Budget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 7)
    private String period;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal limitAmount;

    protected Budget() {
    }

    public Budget(User user, YearMonth period, String category, BigDecimal limitAmount) {
        this.user = user;
        this.period = period.toString();
        this.category = category;
        this.limitAmount = limitAmount;
    }

    public void update(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public YearMonth getPeriod() { return YearMonth.parse(period); }
    public String getCategory() { return category; }
    public BigDecimal getLimitAmount() { return limitAmount; }
}