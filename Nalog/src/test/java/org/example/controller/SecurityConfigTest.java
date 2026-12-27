package org.example.controller;

import org.example.config.CustomAuthenticationFailureHandler;
import org.example.config.SecurityConfig;
import org.example.dto.ChargeRequest;
import org.example.repo.BenefitRepository;
import org.example.repo.ChargeRepository;
import org.example.repo.TaxObjectRepository;
import org.example.repo.TaxpayerRepository;
import org.example.service.CalculationService;
import org.example.service.CustomUserDetailsService;
import org.example.service.RegistryService;
import org.example.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {UserController.class, CalculationController.class, RegistryController.class, DashboardController.class})
@Import({SecurityConfig.class, CustomAuthenticationFailureHandler.class})
class SecurityConfigTest {
    @Autowired private MockMvc mvc;
    @MockBean private CustomUserDetailsService userDetailsService;
    @MockBean private UserService userService;
    @MockBean private CalculationService calculationService;
    @MockBean private RegistryService registryService;
    @MockBean private TaxpayerRepository taxpayers;
    @MockBean private TaxObjectRepository objects;
    @MockBean private BenefitRepository benefits;
    @MockBean private ChargeRepository charges;

    @Test
    void adminCanEditRegistryAndRates() throws Exception {
        mvc.perform(put("/api/taxpayers/1").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"inn":"770100000001","lastName":"Иванов","firstName":"Иван","birthDate":"1985-04-12"}
                    """))
                .andExpect(status().isOk());
        verify(registryService).saveTaxpayer(eq(1), any());

        mvc.perform(put("/api/tax-rates/1").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"taxTypeId":1,"year":2025,"rate":0.001}
                    """))
                .andExpect(status().isOk());
        verify(calculationService).saveRate(eq(1), any());
    }

    @Test
    void onlyAdminCanEditChargeWithCsrf() throws Exception {
        var update = put("/api/charges/1").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"objectId":2,"taxTypeId":3,"year":2025,"amount":42.50}
                    """);

        mvc.perform(update.with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(update.with(user("calculator1").roles("CALCULATOR")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(update.with(user("admin").roles("ADMIN")).with(csrf())).andExpect(status().isOk());

        verify(calculationService).updateCharge(1, new ChargeRequest(2, 3, 2025, new BigDecimal("42.50")));
    }

    @Test
    void dashboardShowsTotalsToSignedInUsers() throws Exception {
        var totals = mock(ChargeRepository.Totals.class);
        when(totals.getChargeCount()).thenReturn(2L);
        when(totals.getTotalAmount()).thenReturn(new BigDecimal("42.50"));
        when(charges.totals()).thenReturn(totals);
        when(taxpayers.count()).thenReturn(3L);
        when(objects.count()).thenReturn(4L);
        when(benefits.count()).thenReturn(1L);

        mvc.perform(get("/api/dashboard").servletPath("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/dashboard").with(user("inspector1").roles("INSPECTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taxpayerCount").value(3))
                .andExpect(jsonPath("$.objectCount").value(4))
                .andExpect(jsonPath("$.benefitCount").value(1))
                .andExpect(jsonPath("$.chargeCount").value(2))
                .andExpect(jsonPath("$.totalAmount").value(42.50));
    }

    @Test
    @DisplayName("11. Инспектору запрещено создавать учётные записи")
    void inspectorCannotCreateUser() throws Exception {
        mvc.perform(post("/api/users")
                .with(user("inspector1").roles("INSPECTOR"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"newUser","password":"TestPassword123!","lastName":"Иванов","firstName":"Иван","role":"CALCULATOR"}
                    """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("12. Только расчётчик может запустить начисления при наличии CSRF-токена")
    void onlyCalculatorCanGenerateWithCsrf() throws Exception {
        when(calculationService.generate(2025, "calculator1")).thenReturn(5);

        mvc.perform(post("/api/charges/generate")
                .with(user("admin").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"year\":2025}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/charges/generate")
                .with(user("calculator1").roles("CALCULATOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"year\":2025}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/charges/generate")
                .with(user("calculator1").roles("CALCULATOR"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"year\":2025}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(2025))
                .andExpect(jsonPath("$.count").value(5));

        verify(calculationService, times(1)).generate(2025, "calculator1");
        verifyNoMoreInteractions(calculationService);
    }
}
