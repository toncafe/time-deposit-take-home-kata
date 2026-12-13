package org.ikigaidigital.domain;

import java.time.LocalDate;

public record Withdrawal(int id, Double amount, LocalDate date) {
}
