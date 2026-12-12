package org.ikigaidigital.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "timeDeposits")
public class TimeDepositEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "planType", nullable = false)
    private String planType;

    @Column(name = "openedDate", nullable = false)
    private LocalDate openedDate;

    @Column(name = "lastInterestAppliedDate")
    private LocalDate lastInterestAppliedDate;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance;

    @OneToMany(mappedBy = "timeDeposit", fetch = FetchType.LAZY)
    private List<WithdrawalEntity> withdrawals = new ArrayList<>();

    public TimeDepositEntity() {
    }

    public TimeDepositEntity(Integer id, String planType, LocalDate openedDate,
                             LocalDate lastInterestAppliedDate, BigDecimal balance) {
        this.id = id;
        this.planType = planType;
        this.openedDate = openedDate;
        this.lastInterestAppliedDate = lastInterestAppliedDate;
        this.balance = balance;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPlanType() {
        return planType;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public void setOpenedDate(LocalDate openedDate) {
        this.openedDate = openedDate;
    }

    public LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    public void setLastInterestAppliedDate(LocalDate lastInterestAppliedDate) {
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public List<WithdrawalEntity> getWithdrawals() {
        return withdrawals;
    }

    public void setWithdrawals(List<WithdrawalEntity> withdrawals) {
        this.withdrawals = withdrawals;
    }
}
