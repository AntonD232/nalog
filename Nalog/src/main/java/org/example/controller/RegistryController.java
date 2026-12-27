package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.service.RegistryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RegistryController {
    private final RegistryService service;

    @GetMapping("/taxpayers")
    public List<TaxpayerDto> taxpayers() {
        return service.taxpayers();
    }

    @PostMapping("/taxpayers")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxpayerDto createTaxpayer(@Valid @RequestBody TaxpayerDto dto) {
        return service.saveTaxpayer(null, dto);
    }

    @PutMapping("/taxpayers/{id}")
    public TaxpayerDto updateTaxpayer(@PathVariable("id") Integer id, @Valid @RequestBody TaxpayerDto dto) {
        return service.saveTaxpayer(id, dto);
    }

    @GetMapping("/objects")
    public List<TaxObjectDto> objects(@RequestParam(name = "taxpayerId", required = false) Integer taxpayerId) {
        return service.objects(taxpayerId);
    }

    @PostMapping("/objects")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxObjectDto createTaxObject(@Valid @RequestBody TaxObjectDto dto, Principal principal) {
        return service.saveObject(null, dto, principal.getName());
    }

    @PutMapping("/objects/{id}")
    public TaxObjectDto updateTaxObject(@PathVariable("id") Integer id, @Valid @RequestBody TaxObjectDto dto, Principal principal) {
        return service.saveObject(id, dto, principal.getName());
    }

    @GetMapping("/benefits")
    public List<BenefitDto> benefits(@RequestParam(name = "taxpayerId", required = false) Integer taxpayerId) {
        return service.benefits(taxpayerId);
    }

    @PostMapping("/benefits")
    @ResponseStatus(HttpStatus.CREATED)
    public BenefitDto createBenefit(@Valid @RequestBody BenefitDto dto, Principal principal) {
        return service.saveBenefit(null, dto, principal.getName());
    }

    @PutMapping("/benefits/{id}")
    public BenefitDto updateBenefit(@PathVariable("id") Integer id, @Valid @RequestBody BenefitDto dto, Principal principal) {
        return service.saveBenefit(id, dto, principal.getName());
    }
}
