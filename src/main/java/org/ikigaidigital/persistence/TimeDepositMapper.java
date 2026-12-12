package org.ikigaidigital.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.math.BigDecimal;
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

    public static TimeDepositEntity toEntity(TimeDeposit deposit) {
        TimeDepositEntity entity = new TimeDepositEntity(
                deposit.getId(),
                deposit.getPlanType(),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                BigDecimal.valueOf(deposit.getBalance()));
        entity.setWithdrawals(deposit.getWithdrawals().stream()
                .map(withdrawal -> withdrawalToEntity(entity, withdrawal))
                .toList());
        return entity;
    }

    private static Withdrawal withdrawalToDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getAmount().doubleValue(), entity.getDate());
    }

    private static WithdrawalEntity withdrawalToEntity(TimeDepositEntity deposit, Withdrawal withdrawal) {
        return new WithdrawalEntity(
                null,
                deposit,
                BigDecimal.valueOf(withdrawal.amount()),
                withdrawal.date());
    }
}
