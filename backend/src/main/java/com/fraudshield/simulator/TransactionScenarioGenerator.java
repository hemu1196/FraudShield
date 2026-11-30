package com.fraudshield.simulator;

import com.fraudshield.dto.TransactionDtos.TransactionIngestRequest;
import com.fraudshield.engine.model.GeoLocation;
import com.fraudshield.engine.model.TransactionChannel;
import com.fraudshield.engine.model.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class TransactionScenarioGenerator {

    private final Random random;

    private static final List<String> ACCOUNTS = List.of(
            "ACC-1001", "ACC-1002", "ACC-1003", "ACC-1004", "ACC-1005",
            "ACC-2001", "ACC-2002", "ACC-2003", "ACC-2004", "ACC-MULE-1"
    );

    private static final List<String> MERCHANTS = List.of(
            "MERCH-001", "MERCH-002", "MERCH-003", "MERCH-DARK-01", "MERCH-GAMBLE-01"
    );

    private static final List<GeoLocation> CITIES = List.of(
            GeoLocation.of(40.7128, -74.0060, "New York", "US"),
            GeoLocation.of(34.0522, -118.2437, "Los Angeles", "US"),
            GeoLocation.of(51.5074, -0.1278, "London", "GB"),
            GeoLocation.of(35.6762, 139.6503, "Tokyo", "JP"),
            GeoLocation.of(48.8566, 2.3522, "Paris", "FR")
    );

    public TransactionScenarioGenerator(long seed) {
        this.random = new Random(seed > 0 ? seed : System.currentTimeMillis());
    }

    public TransactionIngestRequest generateNormalTransaction() {
        String sender = ACCOUNTS.get(random.nextInt(ACCOUNTS.size() - 1));
        String receiver = MERCHANTS.get(random.nextInt(MERCHANTS.size() - 2));
        double amount = 10.0 + random.nextDouble() * 120.0;
        GeoLocation loc = CITIES.get(0); // NYC home base

        return new TransactionIngestRequest(
                "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                sender,
                receiver,
                sender,
                BigDecimal.valueOf(Math.round(amount * 100.0) / 100.0),
                "USD",
                TransactionChannel.ONLINE_WEB,
                TransactionStatus.SUCCESS,
                "CARD",
                receiver,
                "GENERAL",
                "DEV-IOS-1001",
                "192.168.1.10",
                loc.latitude(),
                loc.longitude(),
                loc.city(),
                loc.countryCode(),
                Instant.now()
        );
    }

    public List<TransactionIngestRequest> generateHighVelocityAttack() {
        List<TransactionIngestRequest> list = new ArrayList<>();
        String sender = "ACC-VELOCITY-" + random.nextInt(100);
        Instant now = Instant.now();

        for (int i = 0; i < 7; i++) {
            list.add(new TransactionIngestRequest(
                    "TX-VEL-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                    sender,
                    "MERCH-002",
                    sender,
                    BigDecimal.valueOf(45.00 + i * 5),
                    "USD",
                    TransactionChannel.ONLINE_WEB,
                    TransactionStatus.SUCCESS,
                    "CARD",
                    "MERCH-002",
                    "ELECTRONICS",
                    "DEV-BOT-SCRIPT",
                    "10.0.0.99",
                    40.7128, -74.0060, "New York", "US",
                    now.plusSeconds(i * 2)
            ));
        }
        return list;
    }

    public List<TransactionIngestRequest> generateImpossibleTravelAttack() {
        String sender = "ACC-TRAVEL-" + random.nextInt(100);
        Instant now = Instant.now();

        TransactionIngestRequest tx1 = new TransactionIngestRequest(
                "TX-TRV-1",
                sender,
                "ATM-NYC-01",
                sender,
                BigDecimal.valueOf(100.00),
                "USD",
                TransactionChannel.ATM,
                TransactionStatus.SUCCESS,
                "DEBIT",
                "ATM-NYC-01",
                "ATM",
                "DEV-ATM-TERMINAL-NY",
                "198.51.100.1",
                40.7128, -74.0060, "New York", "US",
                now
        );

        TransactionIngestRequest tx2 = new TransactionIngestRequest(
                "TX-TRV-2",
                sender,
                "ATM-LON-01",
                sender,
                BigDecimal.valueOf(150.00),
                "USD",
                TransactionChannel.ATM,
                TransactionStatus.SUCCESS,
                "DEBIT",
                "ATM-LON-01",
                "ATM",
                "DEV-ATM-TERMINAL-LDN",
                "203.0.113.5",
                51.5074, -0.1278, "London", "GB",
                now.plusSeconds(300) // 5 minutes later in London!
        );

        return List.of(tx1, tx2);
    }

    public List<TransactionIngestRequest> generateCircularRingAttack() {
        Instant now = Instant.now();
        String a = "ACC-RING-A-" + random.nextInt(50);
        String b = "ACC-RING-B-" + random.nextInt(50);
        String c = "ACC-RING-C-" + random.nextInt(50);

        return List.of(
                new TransactionIngestRequest("TX-RING-1", a, b, a, BigDecimal.valueOf(9800.00), "USD", TransactionChannel.WIRE_TRANSFER, TransactionStatus.SUCCESS, "WIRE", "P2P", "GENERAL", "DEV-RING", "1.1.1.1", 40.71, -74.00, "New York", "US", now),
                new TransactionIngestRequest("TX-RING-2", b, c, b, BigDecimal.valueOf(9500.00), "USD", TransactionChannel.WIRE_TRANSFER, TransactionStatus.SUCCESS, "WIRE", "P2P", "GENERAL", "DEV-RING", "1.1.1.2", 40.71, -74.00, "New York", "US", now.plusSeconds(60)),
                new TransactionIngestRequest("TX-RING-3", c, a, c, BigDecimal.valueOf(9200.00), "USD", TransactionChannel.WIRE_TRANSFER, TransactionStatus.SUCCESS, "WIRE", "P2P", "GENERAL", "DEV-RING", "1.1.1.3", 40.71, -74.00, "New York", "US", now.plusSeconds(120))
        );
    }

    public List<TransactionIngestRequest> generateCardTestingAttack() {
        Instant now = Instant.now();
        String sender = "ACC-CARDTEST-" + random.nextInt(50);
        List<TransactionIngestRequest> list = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            list.add(new TransactionIngestRequest(
                    "TX-CT-" + i,
                    sender,
                    "MERCH-002",
                    sender,
                    BigDecimal.valueOf(1.00 + i * 0.50),
                    "USD",
                    TransactionChannel.ONLINE_WEB,
                    TransactionStatus.FAILED,
                    "CARD",
                    "MERCH-002",
                    "ELECTRONICS",
                    "DEV-BOT-BIN-ATTACK",
                    "198.18.0.1",
                    34.05, -118.24, "Los Angeles", "US",
                    now.plusSeconds(i * 10)
            ));
        }
        return list;
    }

    public TransactionIngestRequest generateUnusualSpendingSpike() {
        String sender = "ACC-1001";
        return new TransactionIngestRequest(
                "TX-SPIKE-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                sender,
                "MERCH-002",
                sender,
                BigDecimal.valueOf(18500.00),
                "USD",
                TransactionChannel.ONLINE_WEB,
                TransactionStatus.SUCCESS,
                "CARD",
                "MERCH-002",
                "ELECTRONICS",
                "DEV-IOS-1001",
                "192.168.1.10",
                40.7128, -74.0060, "New York", "US",
                Instant.now()
        );
    }
}
