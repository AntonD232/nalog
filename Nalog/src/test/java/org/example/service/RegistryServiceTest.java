package org.example.service;

import org.example.dto.BenefitDto;
import org.example.dto.TaxObjectDto;
import org.example.dto.TaxpayerDto;
import org.example.entity.*;
import org.example.repo.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistryServiceTest {
    @Mock private TaxpayerRepository taxpayers;
    @Mock private TaxObjectRepository objects;
    @Mock private BenefitRepository benefits;
    @Mock private ObjectTypeRepository objectTypes;
    @Mock private TaxTypeRepository taxTypes;
    @Mock private BenefitTypeRepository benefitTypes;
    @Mock private UserRepository users;
    @InjectMocks private RegistryService service;

    @Test
    @DisplayName("3. Добавление и возврат данных налогоплательщика")
    void createsTaxpayer() {
        var dto = new TaxpayerDto(null, "770100000001", "Иванов", "Иван", "Иванович", LocalDate.of(1985, 4, 12));
        when(taxpayers.save(any(Taxpayer.class))).thenAnswer(call -> {
            Taxpayer entity = call.getArgument(0);
            entity.setId(1);
            return entity;
        });

        var result = service.saveTaxpayer(null, dto);

        assertEquals(1, result.id());
        assertEquals(dto.inn(), result.inn());
        assertEquals(dto.lastName(), result.lastName());
        assertEquals(dto.birthDate(), result.birthDate());
        verify(taxpayers).save(any(Taxpayer.class));
    }

    @Test
    @DisplayName("4. Регистрация объекта связывает его с налогоплательщиком, типом и текущим инспектором")
    void registersObjectWithActualInspector() {
        Taxpayer taxpayer = new Taxpayer();
        taxpayer.setId(1);
        ObjectType type = new ObjectType();
        type.setId(2);
        User inspector = inspector();
        when(taxpayers.findById(1)).thenReturn(Optional.of(taxpayer));
        when(objectTypes.findById(2)).thenReturn(Optional.of(type));
        when(users.findByUsername("inspector1")).thenReturn(Optional.of(inspector));
        when(objects.save(any(TaxObject.class))).thenAnswer(call -> {
            TaxObject entity = call.getArgument(0);
            entity.setId(10);
            return entity;
        });
        var request = new TaxObjectDto(null, 999, 1, 2, "77:01:123", null,
                new BigDecimal("5000000.00"), LocalDate.of(2020, 5, 10), null);

        var result = service.saveObject(null, request, "inspector1");

        assertEquals(10, result.id());
        assertEquals(2, result.inspectorId());
        assertEquals("Петрова Анна", result.inspectorName());
        assertEquals(1, result.taxpayerId());
        assertEquals(2, result.typeId());
        assertEquals(request.taxBase(), result.taxBase());
    }

    @Test
    @DisplayName("5. Льгота сохраняется с видом налога, процентом и периодом действия")
    void createsBenefit() {
        Taxpayer taxpayer = new Taxpayer();
        taxpayer.setId(1);
        TaxType tax = new TaxType();
        tax.setId(3);
        BenefitType type = new BenefitType();
        type.setId(4);
        when(taxpayers.findById(1)).thenReturn(Optional.of(taxpayer));
        when(taxTypes.findById(3)).thenReturn(Optional.of(tax));
        when(benefitTypes.findById(4)).thenReturn(Optional.of(type));
        when(users.findByUsername("inspector1")).thenReturn(Optional.of(inspector()));
        when(benefits.save(any(Benefit.class))).thenAnswer(call -> {
            Benefit entity = call.getArgument(0);
            entity.setId(5);
            return entity;
        });
        var request = new BenefitDto(null, null, 1, 3, 4, new BigDecimal("50.00"),
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), null);

        var result = service.saveBenefit(null, request, "inspector1");

        assertEquals(5, result.id());
        assertEquals(3, result.taxTypeId());
        assertEquals(4, result.benefitTypeId());
        assertEquals(request.reductionPercent(), result.reductionPercent());
        assertEquals(request.startDate(), result.startDate());
        assertEquals(request.endDate(), result.endDate());
        assertEquals(2, result.inspectorId());
    }

    private User inspector() {
        User user = new User();
        user.setId(2);
        user.setUsername("inspector1");
        user.setLastName("Петрова");
        user.setFirstName("Анна");
        user.setRole(Role.INSPECTOR);
        return user;
    }
}
