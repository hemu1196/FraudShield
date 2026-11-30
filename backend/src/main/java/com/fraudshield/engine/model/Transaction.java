package com.fraudshield.engine.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable financial transaction domain model.
 * Implements the Builder pattern for clean construction and extensibility.
 */
public class Transaction implements Serializable, Comparable<Transaction> {

    private final String transactionId;
    private final String senderAccountId;
    private final String receiverAccountId;
    private final String customerId;
    private final BigDecimal amount;
    private final String currency;
    private final Instant timestamp;
    private final TransactionChannel channel;
    private final TransactionStatus status;
    private final GeoLocation location;
    private final String deviceId;
    private final String ipAddress;
    private final String merchantId;
    private final String merchantCategory; // e.g. ELECTRONICS, CRYPTO, GROCERY
    private final String paymentMethod;    // e.g. CREDIT_CARD, DEBIT_CARD, UPI, WIRE

    private Transaction(Builder builder) {
        this.transactionId = Objects.requireNonNull(builder.transactionId, "transactionId must not be null");
        this.senderAccountId = Objects.requireNonNull(builder.senderAccountId, "senderAccountId must not be null");
        this.receiverAccountId = Objects.requireNonNull(builder.receiverAccountId, "receiverAccountId must not be null");
        this.customerId = builder.customerId != null ? builder.customerId : builder.senderAccountId;
        this.amount = Objects.requireNonNull(builder.amount, "amount must not be null");
        this.currency = builder.currency != null ? builder.currency : "USD";
        this.timestamp = builder.timestamp != null ? builder.timestamp : Instant.now();
        this.channel = builder.channel != null ? builder.channel : TransactionChannel.ONLINE_WEB;
        this.status = builder.status != null ? builder.status : TransactionStatus.SUCCESS;
        this.location = builder.location != null ? builder.location : GeoLocation.unknown();
        this.deviceId = builder.deviceId != null ? builder.deviceId : "DEV-UNKNOWN";
        this.ipAddress = builder.ipAddress != null ? builder.ipAddress : "127.0.0.1";
        this.merchantId = builder.merchantId != null ? builder.merchantId : "MERCH-DIRECT";
        this.merchantCategory = builder.merchantCategory != null ? builder.merchantCategory : "GENERAL";
        this.paymentMethod = builder.paymentMethod != null ? builder.paymentMethod : "CARD";
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getTransactionId() { return transactionId; }
    public String getSenderAccountId() { return senderAccountId; }
    public String getReceiverAccountId() { return receiverAccountId; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Instant getTimestamp() { return timestamp; }
    public TransactionChannel getChannel() { return channel; }
    public TransactionStatus getStatus() { return status; }
    public GeoLocation getLocation() { return location; }
    public String getDeviceId() { return deviceId; }
    public String getIpAddress() { return ipAddress; }
    public String getMerchantId() { return merchantId; }
    public String getMerchantCategory() { return merchantCategory; }
    public String getPaymentMethod() { return paymentMethod; }

    /**
     * Business idempotency key distinguishing distinct logical payments from duplicated network payloads.
     */
    public String getBusinessPaymentKey() {
        return String.format("%s:%s:%s:%s", senderAccountId, receiverAccountId, amount.stripTrailingZeros().toPlainString(), currency);
    }

    @Override
    public int compareTo(Transaction other) {
        int cmp = this.timestamp.compareTo(other.timestamp);
        if (cmp != 0) return cmp;
        return this.transactionId.compareTo(other.transactionId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + transactionId + '\'' +
                ", sender='" + senderAccountId + '\'' +
                ", receiver='" + receiverAccountId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", timestamp=" + timestamp +
                ", channel=" + channel +
                ", status=" + status +
                '}';
    }

    public static class Builder {
        private String transactionId;
        private String senderAccountId;
        private String receiverAccountId;
        private String customerId;
        private BigDecimal amount;
        private String currency;
        private Instant timestamp;
        private TransactionChannel channel;
        private TransactionStatus status;
        private GeoLocation location;
        private String deviceId;
        private String ipAddress;
        private String merchantId;
        private String merchantCategory;
        private String paymentMethod;

        public Builder transactionId(String id) { this.transactionId = id; return this; }
        public Builder senderAccountId(String s) { this.senderAccountId = s; return this; }
        public Builder receiverAccountId(String r) { this.receiverAccountId = r; return this; }
        public Builder customerId(String c) { this.customerId = c; return this; }
        public Builder amount(BigDecimal a) { this.amount = a; return this; }
        public Builder amount(double a) { this.amount = BigDecimal.valueOf(a); return this; }
        public Builder currency(String c) { this.currency = c; return this; }
        public Builder timestamp(Instant t) { this.timestamp = t; return this; }
        public Builder channel(TransactionChannel c) { this.channel = c; return this; }
        public Builder status(TransactionStatus s) { this.status = s; return this; }
        public Builder location(GeoLocation l) { this.location = l; return this; }
        public Builder deviceId(String d) { this.deviceId = d; return this; }
        public Builder ipAddress(String ip) { this.ipAddress = ip; return this; }
        public Builder merchantId(String m) { this.merchantId = m; return this; }
        public Builder merchantCategory(String mc) { this.merchantCategory = mc; return this; }
        public Builder paymentMethod(String pm) { this.paymentMethod = pm; return this; }

        public Transaction build() {
            return new Transaction(this);
        }
    }
}
