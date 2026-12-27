package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.service.DictionaryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DictionaryController {
    private final DictionaryService service;

    @GetMapping("/object-types")
    public List<ObjectTypeDto> objectTypes() { return service.objectTypes(); }

    @PostMapping("/object-types")
    @ResponseStatus(HttpStatus.CREATED)
    public ObjectTypeDto createObjectType(@Valid @RequestBody ObjectTypeDto dto) { return service.saveObjectType(null, dto); }

    @PutMapping("/object-types/{id}")
    public ObjectTypeDto updateObjectType(@PathVariable("id") Integer id, @Valid @RequestBody ObjectTypeDto dto) { return service.saveObjectType(id, dto); }

    @DeleteMapping("/object-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteObjectType(@PathVariable("id") Integer id) { service.deleteObjectType(id); }

    @GetMapping("/tax-types")
    public List<TaxTypeDto> taxTypes() { return service.taxTypes(); }

    @PostMapping("/tax-types")
    @ResponseStatus(HttpStatus.CREATED)
    public TaxTypeDto createTaxType(@Valid @RequestBody TaxTypeDto dto) { return service.saveTaxType(null, dto); }

    @PutMapping("/tax-types/{id}")
    public TaxTypeDto updateTaxType(@PathVariable("id") Integer id, @Valid @RequestBody TaxTypeDto dto) { return service.saveTaxType(id, dto); }

    @DeleteMapping("/tax-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTaxType(@PathVariable("id") Integer id) { service.deleteTaxType(id); }

    @GetMapping("/benefit-types")
    public List<BenefitTypeDto> benefitTypes() { return service.benefitTypes(); }

    @PostMapping("/benefit-types")
    @ResponseStatus(HttpStatus.CREATED)
    public BenefitTypeDto createBenefitType(@Valid @RequestBody BenefitTypeDto dto) { return service.saveBenefitType(null, dto); }

    @PutMapping("/benefit-types/{id}")
    public BenefitTypeDto updateBenefitType(@PathVariable("id") Integer id, @Valid @RequestBody BenefitTypeDto dto) { return service.saveBenefitType(id, dto); }

    @DeleteMapping("/benefit-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBenefitType(@PathVariable("id") Integer id) { service.deleteBenefitType(id); }
}
