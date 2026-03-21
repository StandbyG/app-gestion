package com.finanzas.app.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "month_closures", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "period"}))
public class MonthClosure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 7)
    private String period;

    @Column(nullable = false)
    private LocalDateTime closedAt;

    protected MonthClosure() {
    }

    public MonthClosure(User user, YearMonth period) {
        this.user = user;
        this.period = period.toString();
        this.closedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public YearMonth getPeriod() { return YearMonth.parse(period); }
    public LocalDateTime getClosedAt() { return closedAt; }
}