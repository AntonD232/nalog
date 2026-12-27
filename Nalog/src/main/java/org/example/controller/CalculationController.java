package org.example.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.service.CalculationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CalculationController {
    private final CalculationService service;

    public record GenerateRequest(@NotNull @Min(1900) @Max(9999) Integer year) {}

    @GetMapping("/charges")
    public List<ChargeDto> charges(@RequestParam(name = "year", required = false) Integer year) {
        return service.charges(year);
    }

    @PostMapping("/charges")
    @ResponseStatus(HttpStatus.CREATED)
    public ChargeDto createCharge(@Valid @RequestBody ChargeRequest request, Principal principal) {
        return service.createCharge(request, principal.getName());
    }

    @PutMapping("/charges/{id}")
    public ChargeDto updateCharge(@PathVariable("id") Integer id, @Valid @RequestBody ChargeRequest request) {
        return service.updateCharge(id, request);
    }

    @PostMapping("/charges/generate")
    public Map<String, Integer> generate(@Valid @RequestBody GenerateRequest request, Principal principal) {
        return Map.of("year", request.year(), "count", service.generate(request.year(), principal.getName()));
    }

    @GetMapping("/tax-rates")
    public List<TaxRateDto> rates() { return service.rates(); }

    @PostMapping("/tax-rates")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxRateDto createRate(@Valid @RequestBody TaxRateDto dto) { return service.saveRate(null, dto); }

    @PutMapping("/tax-rates/{id}")
    public TaxRateDto updateRate(@PathVariable("id") Integer id, @Valid @RequestBody TaxRateDto dto) { return service.saveRate(id, dto); }

    @DeleteMapping("/tax-rates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRate(@PathVariable("id") Integer id) { service.deleteRate(id); }
}
