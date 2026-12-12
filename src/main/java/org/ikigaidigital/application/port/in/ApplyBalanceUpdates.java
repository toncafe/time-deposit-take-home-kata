package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ApplyBalanceUpdates {
    List<TimeDeposit> apply(Optional<LocalDate> asOfDate);
}
