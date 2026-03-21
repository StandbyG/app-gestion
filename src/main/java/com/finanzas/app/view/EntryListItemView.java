package com.finanzas.app.view;

import com.finanzas.app.model.EntryType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EntryListItemView(Long id,
                                LocalDate entryDate,
                                EntryType type,
                                String category,
                                String description,
                                String accountName,
                                String accountColor,
                                BigDecimal amount,
                                boolean locked) {
}
