package org.ikigaidigital.api.dto;

import org.ikigaidigital.domain.TimeDeposit;

import java.time.LocalDate;
import java.util.List;

public record TimeDepositResponse(
        int id,
        String planType,
        Double balance,
        LocalDate openedDate,
        LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {

    public static TimeDepositResponse from(TimeDeposit deposit) {
        return new TimeDepositResponse(
                deposit.getId(),
                deposit.getPlanType(),
                deposit.getBalance(),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                deposit.getWithdrawals().stream()
                        .map(WithdrawalResponse::from)
                        .toList());
    }
}
