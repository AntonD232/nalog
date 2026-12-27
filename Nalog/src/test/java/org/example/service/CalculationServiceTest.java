package org.example.service;

import org.example.entity.*;
import org.example.repo.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationServiceTest {
    @Mock private ChargeRepository charges;
    @Mock private TaxRateRepository rates;
    @Mock private TaxTypeRepository taxTypes;
    @Mock private UserRepository users;
    @InjectMocks private CalculationService service;

    @Test
    @DisplayName("6. Расчёт вызывает очистку устаревших начислений и SQL-генерацию за выбранный год")
    void generatesChargesForYear() {
        when(users.findByUsername("calculator1")).thenReturn(Optional.of(calculator()));
        when(charges.generate(2025, 4)).thenReturn(5);

        assertEquals(5, service.generate(2025, "calculator1"));

        var order = inOrder(charges);
        order.verify(charges).deleteObsolete(2025);
        order.verify(charges).generate(2025, 4);
    }

    @Test
    @DisplayName("7. Расчёт не запускается для неизвестного пользователя")
    void rejectsUnknownCalculator() {
        when(users.findByUsername("unknown")).thenReturn(Optional.empty());

        var error = assertThrows(ResponseStatusException.class, () -> service.generate(2025, "unknown"));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(charges);
    }

    @Test
    @DisplayName("8. Просмотр начислений фильтруется по году и возвращает сумму и ФИО расчётчика")
    void listsChargesByYear() {
        TaxObject object = new TaxObject();
        object.setId(1);
        TaxType type = new TaxType();
        type.setId(1);
        Charge charge = new Charge();
        charge.setId(10);
        charge.setCalculator(calculator());
        charge.setObject(object);
        charge.setTaxType(type);
        charge.setYear(2025);
        charge.setAmount(new BigDecimal("2500.00"));
        charge.setCreatedAt(LocalDateTime.of(2026, 1, 15, 10, 0));
        when(charges.findAllByYear(2025)).thenReturn(List.of(charge));

        var result = service.charges(2025);

        assertEquals(1, result.size());
        assertEquals(2025, result.getFirst().year());
        assertEquals(new BigDecimal("2500.00"), result.getFirst().amount());
        assertEquals("Сидоров Пётр", result.getFirst().calculatorName());
        verify(charges, never()).findAll();
    }

    private User calculator() {
        User user = new User();
        user.setId(4);
        user.setUsername("calculator1");
        user.setLastName("Сидоров");
        user.setFirstName("Пётр");
        user.setRole(Role.CALCULATOR);
        return user;
    }
}
