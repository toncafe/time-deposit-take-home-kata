package org.ikigaidigital.application.port.out;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface TimeDepositRepository {
    List<TimeDeposit> findAll();

    List<TimeDeposit> findAllForUpdate();

    void saveAll(List<TimeDeposit> deposits);
}
