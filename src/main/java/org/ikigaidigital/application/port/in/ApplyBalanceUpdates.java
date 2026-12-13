package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;

import java.time.LocalDate;
import java.util.List;

public interface ApplyBalanceUpdates {
    List<TimeDeposit> apply(LocalDate asOfDate);
}
