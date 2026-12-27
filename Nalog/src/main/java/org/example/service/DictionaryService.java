package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.entity.*;
import org.example.repo.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DictionaryService {
    private final ObjectTypeRepository objectTypes;
    private final TaxTypeRepository taxTypes;
    private final BenefitTypeRepository benefitTypes;

    public List<ObjectTypeDto> objectTypes() { return objectTypes.findAll().stream().map(this::toDto).toList(); }
    public List<TaxTypeDto> taxTypes() { return taxTypes.findAll().stream().map(this::toDto).toList(); }
    public List<BenefitTypeDto> benefitTypes() { return benefitTypes.findAll().stream().map(this::toDto).toList(); }

    @Transactional
    public ObjectTypeDto saveObjectType(Integer id, ObjectTypeDto dto) {
        ObjectType e = id == null ? new ObjectType() : require(objectTypes, id);
        e.setName(dto.name());
        e.setDescription(dto.description());
        e.setTaxType(require(taxTypes, dto.taxTypeId()));
        return toDto(objectTypes.save(e));
    }

    @Transactional
    public TaxTypeDto saveTaxType(Integer id, TaxTypeDto dto) {
        TaxType e = id == null ? new TaxType() : require(taxTypes, id);
        e.setName(dto.name());
        e.setDescription(dto.description());
        e.setRate(dto.rate());
        return toDto(taxTypes.save(e));
    }

    @Transactional
    public BenefitTypeDto saveBenefitType(Integer id, BenefitTypeDto dto) {
        BenefitType e = id == null ? new BenefitType() : require(benefitTypes, id);
        e.setName(dto.name());
        e.setDescription(dto.description());
        return toDto(benefitTypes.save(e));
    }

    @Transactional
    public void deleteObjectType(Integer id) { objectTypes.delete(require(objectTypes, id)); }
    @Transactional
    public void deleteTaxType(Integer id) { taxTypes.delete(require(taxTypes, id)); }
    @Transactional
    public void deleteBenefitType(Integer id) { benefitTypes.delete(require(benefitTypes, id)); }

    private <T> T require(JpaRepository<T, Integer> repo, Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись справочника не найдена: " + id));
    }

    private ObjectTypeDto toDto(ObjectType e) {
        return new ObjectTypeDto(e.getId(), e.getName(), e.getDescription(), e.getTaxType().getId());
    }
    private TaxTypeDto toDto(TaxType e) { return new TaxTypeDto(e.getId(), e.getName(), e.getRate(), e.getDescription()); }
    private BenefitTypeDto toDto(BenefitType e) { return new BenefitTypeDto(e.getId(), e.getName(), e.getDescription()); }
}
