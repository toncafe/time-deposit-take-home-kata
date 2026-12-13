package org.ikigaidigital.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

public final class TimeDepositMapper {
    private TimeDepositMapper() {
    }

    public static TimeDeposit toDomain(TimeDepositEntity entity) {
        List<Withdrawal> withdrawals = entity.getWithdrawals().stream()
                .map(TimeDepositMapper::withdrawalToDomain)
                .toList();
        return new TimeDeposit(
                entity.getId(),
                entity.getPlanType(),
                entity.getBalance().doubleValue(),
                entity.getOpenedDate(),
                entity.getLastInterestAppliedDate(),
                withdrawals);
    }

    private static Withdrawal withdrawalToDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount().doubleValue(), entity.getDate());
    }
}
