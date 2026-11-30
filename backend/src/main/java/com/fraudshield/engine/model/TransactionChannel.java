package com.fraudshield.engine.model;

/**
 * Transaction channel through which a financial event was initiated.
 * Essential for physical vs digital context (e.g. Impossible Travel detection).
 */
public enum TransactionChannel {
    POS,            // Point of Sale (Physical terminal)
    ATM,            // Automated Teller Machine (Physical terminal)
    ONLINE_WEB,     // Web browser (Virtual / IP-based)
    MOBILE_APP,     // Mobile application (Device GPS or IP-based)
    WIRE_TRANSFER,  // Core banking wire transfer (Institutional)
    API_GATEWAY;    // Automated payment gateway

    public boolean isPhysicalTerminal() {
        return this == POS || this == ATM;
    }
}
