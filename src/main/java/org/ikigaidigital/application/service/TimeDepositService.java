package org.ikigaidigital.application.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.ikigaidigital.application.port.in.ApplyBalanceUpdates;
import org.ikigaidigital.application.port.in.GetTimeDeposits;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class TimeDepositService implements GetTimeDeposits, ApplyBalanceUpdates {
    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;
    private final Clock clock;

    public TimeDepositService(TimeDepositRepository repository, TimeDepositCalculator calculator, Clock clock) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
    }

    @Override
    public List<TimeDeposit> all() {
        return repository.findAll();
    }

    @Transactional
    @Override
    public List<TimeDeposit> apply(Optional<LocalDate> asOfDate) {
        LocalDate asOf = asOfDate.orElseGet(() -> LocalDate.now(clock));
        List<TimeDeposit> deposits = repository.findAllForUpdate();
        calculator.updateBalance(deposits, asOf);
        repository.saveAll(deposits);
        return deposits;
    }
}
