package org.ikigaidigital.application;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.TimeDepositService;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            LocalDate.of(2024, 2, 15).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    @Test
    void explicitAsOfDateIsUsedAndClockIsIgnored() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(deposit));
        Clock differentClock = Clock.fixed(
                LocalDate.of(2024, 3, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), differentClock);

        List<TimeDeposit> result = service.apply(Optional.of(LocalDate.of(2024, 2, 15)));

        assertThat(result).containsExactly(deposit);
        assertThat(deposit.getBalance()).isEqualTo(1000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void absentAsOfDateUsesClockToday() {
        TimeDeposit deposit = new TimeDeposit(2, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(deposit));
        TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), FIXED_CLOCK);

        List<TimeDeposit> result = service.apply(Optional.empty());

        assertThat(result).containsExactly(deposit);
        assertThat(deposit.getBalance()).isEqualTo(1000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void savedDepositsAreTheMutatedList() {
        TimeDeposit deposit = new TimeDeposit(3, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(deposit));
        TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), FIXED_CLOCK);

        List<TimeDeposit> result = service.apply(Optional.of(LocalDate.of(2024, 2, 15)));

        assertThat(repository.saved()).isSameAs(result);
        assertThat(repository.saved()).containsExactly(deposit);
        assertThat(repository.saved().get(0).getBalance()).isEqualTo(1000.83);
    }

    @Test
    void applyReadsThroughTheForUpdatePath() {
        TimeDeposit deposit = new TimeDeposit(6, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(deposit));
        TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), FIXED_CLOCK);

        List<TimeDeposit> result = service.apply(Optional.of(LocalDate.of(2024, 2, 15)));

        assertThat(repository.findAllForUpdateCalls()).isEqualTo(1);
        assertThat(result).containsExactly(deposit);
        assertThat(repository.saved()).isSameAs(result);
    }

    @Test
    void allReturnsRepositoryContents() {
        TimeDeposit first = new TimeDeposit(4, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        TimeDeposit second = new TimeDeposit(5, "student", 2000.00, LocalDate.of(2024, 1, 1));
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(first, second));
        TimeDepositService service = new TimeDepositService(repository, new TimeDepositCalculator(), FIXED_CLOCK);

        assertThat(service.all()).containsExactly(first, second);
        assertThat(repository.findAllForUpdateCalls()).isZero();
    }

    private static final class InMemoryTimeDepositRepository implements TimeDepositRepository {
        private final List<TimeDeposit> deposits;
        private List<TimeDeposit> saved;
        private int forUpdateCalls;

        private InMemoryTimeDepositRepository(List<TimeDeposit> deposits) {
            this.deposits = deposits;
        }

        @Override
        public List<TimeDeposit> findAll() {
            return deposits;
        }

        @Override
        public List<TimeDeposit> findAllForUpdate() {
            forUpdateCalls++;
            return deposits;
        }

        @Override
        public void saveAll(List<TimeDeposit> deposits) {
            this.saved = deposits;
        }

        private List<TimeDeposit> saved() {
            return saved;
        }

        private int findAllForUpdateCalls() {
            return forUpdateCalls;
        }
    }
}
