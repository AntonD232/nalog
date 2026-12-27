package org.example.service;

import org.example.dto.ObjectTypeDto;
import org.example.entity.ObjectType;
import org.example.entity.TaxType;
import org.example.repo.BenefitTypeRepository;
import org.example.repo.ObjectTypeRepository;
import org.example.repo.TaxTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DictionaryServiceTest {
    @Mock private ObjectTypeRepository objectTypes;
    @Mock private TaxTypeRepository taxTypes;
    @Mock private BenefitTypeRepository benefitTypes;
    @InjectMocks private DictionaryService service;

    @Test
    @DisplayName("9. Тип объекта связывается с выбранным видом налога")
    void createsObjectTypeWithTaxType() {
        TaxType tax = new TaxType();
        tax.setId(3);
        when(taxTypes.findById(3)).thenReturn(Optional.of(tax));
        when(objectTypes.save(any(ObjectType.class))).thenAnswer(call -> {
            ObjectType type = call.getArgument(0);
            assertSame(tax, type.getTaxType());
            type.setId(7);
            return type;
        });

        var result = service.saveObjectType(null, new ObjectTypeDto(null, "Автомобиль", "Транспортное средство", 3));

        assertEquals(7, result.id());
        assertEquals("Автомобиль", result.name());
        assertEquals(3, result.taxTypeId());
    }
}
