package org.ikigaidigital.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class TimeDepositJpaRepository implements TimeDepositRepository {
    private static final String FIND_ALL_WITH_WITHDRAWALS =
            "SELECT DISTINCT d FROM TimeDepositEntity d LEFT JOIN FETCH d.withdrawals ORDER BY d.id";
    private static final String FIND_ALL_IDS = "SELECT d.id FROM TimeDepositEntity d ORDER BY d.id";
    private static final String FIND_BY_IDS_WITH_WITHDRAWALS =
            "SELECT DISTINCT d FROM TimeDepositEntity d LEFT JOIN FETCH d.withdrawals"
                    + " WHERE d.id IN :ids ORDER BY d.id";

    private final EntityManager entityManager;

    public TimeDepositJpaRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return entityManager.createQuery(FIND_ALL_WITH_WITHDRAWALS, TimeDepositEntity.class)
                .getResultList().stream()
                .map(TimeDepositMapper::toDomain)
                .toList();
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        List<Integer> ids = entityManager.createQuery(FIND_ALL_IDS, Integer.class)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return entityManager.createQuery(FIND_BY_IDS_WITH_WITHDRAWALS, TimeDepositEntity.class)
                .setParameter("ids", ids)
                .getResultList().stream()
                .map(TimeDepositMapper::toDomain)
                .toList();
    }

    @Override
    public void saveAll(List<TimeDeposit> deposits) {
        for (TimeDeposit deposit : deposits) {
            var entity = entityManager.find(TimeDepositEntity.class, deposit.getId());
            entity.setBalance(BigDecimal.valueOf(deposit.getBalance()));
            entity.setLastInterestAppliedDate(deposit.getLastInterestAppliedDate());
        }
    }
}
