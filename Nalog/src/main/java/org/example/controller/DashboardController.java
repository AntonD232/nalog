package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.repo.BenefitRepository;
import org.example.repo.ChargeRepository;
import org.example.repo.TaxObjectRepository;
import org.example.repo.TaxpayerRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
public class DashboardController {
    private final TaxpayerRepository taxpayers;
    private final TaxObjectRepository objects;
    private final BenefitRepository benefits;
    private final ChargeRepository charges;

    public record Summary(long taxpayerCount, long objectCount, long benefitCount, long chargeCount,
                          BigDecimal totalAmount) {}

    @GetMapping("/api/dashboard")
    @Transactional(readOnly = true)
    public Summary summary() {
        var totals = charges.totals();
        return new Summary(taxpayers.count(), objects.count(), benefits.count(), totals.getChargeCount(),
                Objects.requireNonNullElse(totals.getTotalAmount(), BigDecimal.ZERO));
    }
}
