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
public class RegistryService {
    private final TaxpayerRepository taxpayers;
    private final TaxObjectRepository objects;
    private final BenefitRepository benefits;
    private final ObjectTypeRepository objectTypes;
    private final TaxTypeRepository taxTypes;
    private final BenefitTypeRepository benefitTypes;
    private final UserRepository users;

    public List<TaxpayerDto> taxpayers() {
        return taxpayers.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public TaxpayerDto saveTaxpayer(Integer id, TaxpayerDto dto) {
        Taxpayer entity = id == null ? new Taxpayer() : require(taxpayers, id);
        entity.setInn(dto.inn());
        entity.setLastName(dto.lastName());
        entity.setFirstName(dto.firstName());
        entity.setMiddleName(dto.middleName());
        entity.setBirthDate(dto.birthDate());
        return toDto(taxpayers.save(entity));
    }

    public List<TaxObjectDto> objects(Integer taxpayerId) {
        return (taxpayerId == null ? objects.findAll() : objects.findAllByTaxpayer_Id(taxpayerId))
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public TaxObjectDto saveObject(Integer id, TaxObjectDto dto, String username) {
        TaxObject entity = id == null ? new TaxObject() : require(objects, id);
        if (id == null) entity.setInspector(inspector(username));
        entity.setTaxpayer(require(taxpayers, dto.taxpayerId()));
        entity.setType(require(objectTypes, dto.typeId()));
        entity.setCadastralNumber(blankToNull(dto.cadastralNumber()));
        entity.setRegistrationNumber(blankToNull(dto.registrationNumber()));
        entity.setTaxBase(dto.taxBase());
        entity.setRegistrationDate(dto.registrationDate());
        return toDto(objects.save(entity));
    }

    public List<BenefitDto> benefits(Integer taxpayerId) {
        return (taxpayerId == null ? benefits.findAll() : benefits.findAllByTaxpayer_Id(taxpayerId))
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public BenefitDto saveBenefit(Integer id, BenefitDto dto, String username) {
        Benefit entity = id == null ? new Benefit() : require(benefits, id);
        if (id == null) entity.setInspector(inspector(username));
        entity.setTaxpayer(require(taxpayers, dto.taxpayerId()));
        entity.setTaxType(require(taxTypes, dto.taxTypeId()));
        entity.setBenefitType(require(benefitTypes, dto.benefitTypeId()));
        entity.setReductionPercent(dto.reductionPercent());
        entity.setStartDate(dto.startDate());
        entity.setEndDate(dto.endDate());
        return toDto(benefits.save(entity));
    }

    private User inspector(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
    }

    private <T> T require(JpaRepository<T, Integer> repo, Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена: " + id));
    }

    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }

    private TaxpayerDto toDto(Taxpayer e) {
        return new TaxpayerDto(e.getId(), e.getInn(), e.getLastName(), e.getFirstName(), e.getMiddleName(), e.getBirthDate());
    }

    private TaxObjectDto toDto(TaxObject e) {
        return new TaxObjectDto(e.getId(), e.getInspector().getId(), e.getTaxpayer().getId(), e.getType().getId(), e.getCadastralNumber(), e.getRegistrationNumber(), e.getTaxBase(), e.getRegistrationDate(), e.getInspector().getFullName());
    }

    private BenefitDto toDto(Benefit e) {
        return new BenefitDto(e.getId(), e.getInspector().getId(), e.getTaxpayer().getId(), e.getTaxType().getId(), e.getBenefitType().getId(), e.getReductionPercent(), e.getStartDate(), e.getEndDate(), e.getInspector().getFullName());
    }
}
