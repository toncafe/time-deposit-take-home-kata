package org.ikigaidigital.api;

import jakarta.ws.rs.BadRequestException;
import org.ikigaidigital.api.dto.TimeDepositResponse;
import org.ikigaidigital.api.dto.WithdrawalResponse;
import org.ikigaidigital.application.port.in.ApplyBalanceUpdates;
import org.ikigaidigital.application.port.in.GetTimeDeposits;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeDepositResourceTest {

    @Test
    void getReturnsMappedDtos() {
        TimeDeposit deposit = new TimeDeposit(
                7,
                "premium",
                1234.56,
                LocalDate.of(2024, 1, 2),
                LocalDate.of(2024, 2, 3),
                List.of(new Withdrawal(50.0, LocalDate.of(2024, 1, 15))));
        TimeDepositResource resource = new TimeDepositResource(
                new FakeGetTimeDeposits(List.of(deposit)),
                new FakeApplyBalanceUpdates(List.of()));

        List<TimeDepositResponse> result = resource.list();

        assertThat(result).containsExactly(new TimeDepositResponse(
                7,
                "premium",
                1234.56,
                LocalDate.of(2024, 1, 2),
                LocalDate.of(2024, 2, 3),
                List.of(new WithdrawalResponse(50.0, LocalDate.of(2024, 1, 15)))));
    }

    @Test
    void explicitDateIsForwardedToThePort() {
        TimeDeposit updated = new TimeDeposit(
                1, "basic", 1000.83, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15));
        FakeApplyBalanceUpdates apply = new FakeApplyBalanceUpdates(List.of(updated));
        TimeDepositResource resource = new TimeDepositResource(new FakeGetTimeDeposits(List.of()), apply);

        List<TimeDepositResponse> result = resource.updateBalances("2024-02-15");

        assertThat(apply.received).contains(LocalDate.of(2024, 2, 15));
        assertThat(result).containsExactly(TimeDepositResponse.from(updated));
    }

    @Test
    void absentDateIsForwardedAsEmpty() {
        FakeApplyBalanceUpdates apply = new FakeApplyBalanceUpdates(List.of());
        TimeDepositResource resource = new TimeDepositResource(new FakeGetTimeDeposits(List.of()), apply);

        resource.updateBalances(null);

        assertThat(apply.received).isEmpty();
        assertThat(apply.calls).isEqualTo(1);
    }

    @Test
    void unparseableDateIsRejectedWithoutCallingThePort() {
        FakeApplyBalanceUpdates apply = new FakeApplyBalanceUpdates(List.of());
        TimeDepositResource resource = new TimeDepositResource(new FakeGetTimeDeposits(List.of()), apply);

        assertThatThrownBy(() -> resource.updateBalances("not-a-date"))
                .isInstanceOfSatisfying(BadRequestException.class,
                        exception -> assertThat(exception.getResponse().getStatus()).isEqualTo(400));
        assertThat(apply.calls).isZero();
        assertThat(apply.received).isNull();
    }

    private static final class FakeGetTimeDeposits implements GetTimeDeposits {
        private final List<TimeDeposit> deposits;

        private FakeGetTimeDeposits(List<TimeDeposit> deposits) {
            this.deposits = deposits;
        }

        @Override
        public List<TimeDeposit> all() {
            return deposits;
        }
    }

    private static final class FakeApplyBalanceUpdates implements ApplyBalanceUpdates {
        private final List<TimeDeposit> result;
        private int calls;
        private Optional<LocalDate> received;

        private FakeApplyBalanceUpdates(List<TimeDeposit> result) {
            this.result = result;
        }

        @Override
        public List<TimeDeposit> apply(Optional<LocalDate> asOfDate) {
            calls++;
            received = asOfDate;
            return result;
        }
    }
}
