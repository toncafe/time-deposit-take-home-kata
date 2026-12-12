package org.ikigaidigital.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositMapperTest {

    @Test
    void entityMapsToDomainWithWithdrawals() {
        TimeDepositEntity entity = new TimeDepositEntity(7, "premium",
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15), new BigDecimal("1234.56"));
        entity.setWithdrawals(List.of(
                new WithdrawalEntity(11, entity, new BigDecimal("100.00"), LocalDate.of(2024, 1, 10)),
                new WithdrawalEntity(12, entity, new BigDecimal("50.25"), LocalDate.of(2024, 2, 1))));

        TimeDeposit deposit = TimeDepositMapper.toDomain(entity);

        assertThat(deposit.getId()).isEqualTo(7);
        assertThat(deposit.getPlanType()).isEqualTo("premium");
        assertThat(deposit.getBalance()).isEqualTo(1234.56);
        assertThat(deposit.getOpenedDate()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
        assertThat(deposit.getWithdrawals()).containsExactly(
                new Withdrawal(100.00, LocalDate.of(2024, 1, 10)),
                new Withdrawal(50.25, LocalDate.of(2024, 2, 1)));
    }

    @Test
    void entityWithoutLastInterestAppliedDateMapsToNull() {
        TimeDepositEntity entity = new TimeDepositEntity(8, "student",
                LocalDate.of(2024, 1, 1), null, new BigDecimal("2000.00"));

        TimeDeposit deposit = TimeDepositMapper.toDomain(entity);

        assertThat(deposit.getBalance()).isEqualTo(2000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
        assertThat(deposit.getWithdrawals()).isEmpty();
    }

    @Test
    void domainMapsToEntityWithWithdrawals() {
        TimeDeposit deposit = new TimeDeposit(9, "basic", 1000.83,
                LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15),
                List.of(new Withdrawal(25.50, LocalDate.of(2024, 1, 20))));

        TimeDepositEntity entity = TimeDepositMapper.toEntity(deposit);

        assertThat(entity.getId()).isEqualTo(9);
        assertThat(entity.getPlanType()).isEqualTo("basic");
        assertThat(entity.getBalance()).isEqualTo(new BigDecimal("1000.83"));
        assertThat(entity.getOpenedDate()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(entity.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
        assertThat(entity.getWithdrawals()).singleElement().satisfies(withdrawal -> {
            assertThat(withdrawal.getAmount()).isEqualByComparingTo("25.50");
            assertThat(withdrawal.getDate()).isEqualTo(LocalDate.of(2024, 1, 20));
            assertThat(withdrawal.getTimeDeposit()).isSameAs(entity);
        });
    }

    @Test
    void domainRoundTripsThroughEntityWithLiteralValues() {
        TimeDeposit deposit = new TimeDeposit(10, "unknown", 4321.09,
                LocalDate.of(2023, 12, 31), null,
                List.of(new Withdrawal(0.01, LocalDate.of(2024, 1, 1))));

        TimeDeposit roundTripped = TimeDepositMapper.toDomain(TimeDepositMapper.toEntity(deposit));

        assertThat(roundTripped.getId()).isEqualTo(10);
        assertThat(roundTripped.getPlanType()).isEqualTo("unknown");
        assertThat(roundTripped.getBalance()).isEqualTo(4321.09);
        assertThat(roundTripped.getOpenedDate()).isEqualTo(LocalDate.of(2023, 12, 31));
        assertThat(roundTripped.getLastInterestAppliedDate()).isNull();
        assertThat(roundTripped.getWithdrawals()).containsExactly(
                new Withdrawal(0.01, LocalDate.of(2024, 1, 1)));
    }
}
