package com.fraudshield.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "customer_profiles")
public class CustomerProfileEntity implements Serializable {

    @Id
    @Column(name = "customer_id", length = 64)
    private String customerId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "customer_id")
    private CustomerEntity customer;

    @Column(name = "transaction_count", nullable = false)
    private Long transactionCount = 0L;

    @Column(name = "running_mean", nullable = false, precision = 18, scale = 4)
    private BigDecimal runningMean = BigDecimal.ZERO;

    @Column(name = "running_m2", nullable = false, precision = 24, scale = 6)
    private BigDecimal runningM2 = BigDecimal.ZERO;

    @Column(name = "min_amount", nullable = false, precision = 18, scale = 4)
    private BigDecimal minAmount = BigDecimal.ZERO;

    @Column(name = "max_amount", nullable = false, precision = 18, scale = 4)
    private BigDecimal maxAmount = BigDecimal.ZERO;

    @Column(name = "last_tx_latitude")
    private Double lastTxLatitude;

    @Column(name = "last_tx_longitude")
    private Double lastTxLongitude;

    @Column(name = "last_tx_city", length = 100)
    private String lastTxCity;

    @Column(name = "last_tx_country", length = 10)
    private String lastTxCountry;

    @Column(name = "last_tx_timestamp")
    private Instant lastTxTimestamp;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public CustomerProfileEntity() {}

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public CustomerEntity getCustomer() { return customer; }
    public void setCustomer(CustomerEntity customer) { this.customer = customer; }
    public Long getTransactionCount() { return transactionCount; }
    public void setTransactionCount(Long transactionCount) { this.transactionCount = transactionCount; }
    public BigDecimal getRunningMean() { return runningMean; }
    public void setRunningMean(BigDecimal runningMean) { this.runningMean = runningMean; }
    public BigDecimal getRunningM2() { return runningM2; }
    public void setRunningM2(BigDecimal runningM2) { this.runningM2 = runningM2; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }
    public Double getLastTxLatitude() { return lastTxLatitude; }
    public void setLastTxLatitude(Double lastTxLatitude) { this.lastTxLatitude = lastTxLatitude; }
    public Double getLastTxLongitude() { return lastTxLongitude; }
    public void setLastTxLongitude(Double lastTxLongitude) { this.lastTxLongitude = lastTxLongitude; }
    public String getLastTxCity() { return lastTxCity; }
    public void setLastTxCity(String lastTxCity) { this.lastTxCity = lastTxCity; }
    public String getLastTxCountry() { return lastTxCountry; }
    public void setLastTxCountry(String lastTxCountry) { this.lastTxCountry = lastTxCountry; }
    public Instant getLastTxTimestamp() { return lastTxTimestamp; }
    public void setLastTxTimestamp(Instant lastTxTimestamp) { this.lastTxTimestamp = lastTxTimestamp; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
