package org.ikigaidigital.domain;

import java.time.LocalDate;

public record Withdrawal(Double amount, LocalDate date) {
}
