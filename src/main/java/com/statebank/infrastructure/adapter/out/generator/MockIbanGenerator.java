package com.statebank.infrastructure.adapter.out.generator;

import com.statebank.application.port.out.IbanGenerator;

import java.security.SecureRandom;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MockIbanGenerator implements IbanGenerator {

    private final String countryCode;
    private final SecureRandom random;
    private final Set<String> issuedIbans = ConcurrentHashMap.newKeySet();

    public MockIbanGenerator(String countryCode) {
        this.countryCode = (countryCode == null || countryCode.isBlank())
                ? "FR"
                : countryCode.trim().toUpperCase();
        this.random = new SecureRandom();
    }

    @Override
    public String generate() {
        int digitCount = "BE".equals(countryCode) ? 12 : 23;
        String iban;
        do {
            StringBuilder sb = new StringBuilder(countryCode).append("76");
            for (int i = 0; i < digitCount; i++) {
                sb.append(random.nextInt(10));
            }
            iban = sb.toString();
        } while (!issuedIbans.add(iban));
        return iban;
    }
}
