package org.ikigaidigital.api.dto;

import org.ikigaidigital.domain.Withdrawal;

import java.time.LocalDate;

public record WithdrawalResponse(Double amount, LocalDate date) {

    static WithdrawalResponse from(Withdrawal withdrawal) {
        return new WithdrawalResponse(withdrawal.amount(), withdrawal.date());
    }
}
