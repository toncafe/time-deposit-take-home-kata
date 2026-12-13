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
        var entity = new TimeDepositEntity(7, "premium",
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
        assertThat(deposit.getWithdrawals()).extracting(Withdrawal::id).containsExactly(11, 12);
        assertThat(deposit.getWithdrawals()).containsExactly(
                new Withdrawal(11, 100.00, LocalDate.of(2024, 1, 10)),
                new Withdrawal(12, 50.25, LocalDate.of(2024, 2, 1)));
    }

    @Test
    void entityWithoutLastInterestAppliedDateMapsToNull() {
        var entity = new TimeDepositEntity(8, "student",
                LocalDate.of(2024, 1, 1), null, new BigDecimal("2000.00"));

        TimeDeposit deposit = TimeDepositMapper.toDomain(entity);

        assertThat(deposit.getBalance()).isEqualTo(2000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
        assertThat(deposit.getWithdrawals()).isEmpty();
    }
}
