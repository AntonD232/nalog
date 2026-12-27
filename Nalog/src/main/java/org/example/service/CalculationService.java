package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.ChargeDto;
import org.example.dto.ChargeRequest;
import org.example.dto.TaxRateDto;
import org.example.entity.Charge;
import org.example.entity.TaxRate;
import org.example.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalculationService {
    private final ChargeRepository charges;
    private final TaxRateRepository rates;
    private final TaxTypeRepository taxTypes;
    private final TaxObjectRepository objects;
    private final UserRepository users;

    public List<ChargeDto> charges(Integer year) {
        return (year == null ? charges.findAll() : charges.findAllByYear(year)).stream().map(this::toDto).toList();
    }

    @Transactional
    public ChargeDto createCharge(ChargeRequest request, String username) {
        Charge charge = new Charge();
        charge.setCalculator(users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден")));
        return saveCharge(charge, request);
    }

    @Transactional
    public ChargeDto updateCharge(Integer id, ChargeRequest request) {
        Charge charge = charges.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Начисление не найдено"));
        return saveCharge(charge, request);
    }

    private ChargeDto saveCharge(Charge charge, ChargeRequest request) {
        var object = objects.findById(request.objectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Объект не найден"));
        var taxType = taxTypes.findById(request.taxTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вид налога не найден"));
        charge.setObject(object);
        charge.setTaxType(taxType);
        charge.setYear(request.year());
        charge.setAmount(request.amount());
        return toDto(charges.save(charge));
    }

    @Transactional
    public int generate(int year, String username) {
        var calculator = users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
        charges.deleteObsolete(year);
        return charges.generate(year, calculator.getId());
    }

    public List<TaxRateDto> rates() {
        return rates.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public TaxRateDto saveRate(Integer id, TaxRateDto dto) {
        TaxRate rate = id == null ? new TaxRate() : requireRate(id);
        rate.setTaxType(taxTypes.findById(dto.taxTypeId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вид налога не найден")));
        rate.setYear(dto.year());
        rate.setRate(dto.rate());
        return toDto(rates.save(rate));
    }

    @Transactional
    public void deleteRate(Integer id) { rates.delete(requireRate(id)); }

    private TaxRate requireRate(Integer id) {
        return rates.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ставка не найдена"));
    }

    private ChargeDto toDto(Charge e) {
        return new ChargeDto(e.getId(), e.getCalculator().getId(), e.getObject().getId(), e.getTaxType().getId(), e.getYear(), e.getAmount(), e.getCreatedAt(), e.getCalculator().getFullName());
    }

    private TaxRateDto toDto(TaxRate e) {
        return new TaxRateDto(e.getId(), e.getTaxType().getId(), e.getYear(), e.getRate());
    }
}
