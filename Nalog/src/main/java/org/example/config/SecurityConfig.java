package org.example.config;

import org.example.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationFailureHandler failureHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.userDetailsService(userDetailsService)
            .requestCache(cache -> cache.disable())
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/login.html", "/css/**", "/js/**", "/images/**", "/fonts/**", "/webjars/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/admin.html", "/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/users/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/{id}").hasRole("ADMIN")
                .requestMatchers("/registry.html", "/registry/**").hasAnyRole("ADMIN", "INSPECTOR", "CALCULATOR")
                .requestMatchers("/calculation.html", "/calculation/**").hasAnyRole("ADMIN", "INSPECTOR", "CALCULATOR")
                .requestMatchers("/", "/index.html", "/dashboard.html").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/dashboard").hasAnyRole("ADMIN", "INSPECTOR", "CALCULATOR")
                .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                .requestMatchers(HttpMethod.GET,
                    "/api/taxpayers/**", "/api/objects/**", "/api/benefits/**",
                    "/api/object-types/**", "/api/tax-types/**", "/api/benefit-types/**",
                    "/api/charges/**").hasAnyRole("ADMIN", "INSPECTOR", "CALCULATOR")
                .requestMatchers(HttpMethod.GET, "/api/tax-rates/**").hasAnyRole("ADMIN", "CALCULATOR")
                .requestMatchers(HttpMethod.POST, "/api/taxpayers", "/api/objects", "/api/benefits").hasAnyRole("ADMIN", "INSPECTOR")
                .requestMatchers(HttpMethod.PUT, "/api/taxpayers/{id}", "/api/objects/{id}", "/api/benefits/{id}").hasAnyRole("ADMIN", "INSPECTOR")
                .requestMatchers(HttpMethod.POST, "/api/object-types", "/api/tax-types", "/api/benefit-types").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/object-types/{id}", "/api/tax-types/{id}", "/api/benefit-types/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/object-types/{id}", "/api/tax-types/{id}", "/api/benefit-types/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tax-rates").hasAnyRole("ADMIN", "CALCULATOR")
                .requestMatchers(HttpMethod.PUT, "/api/tax-rates/{id}").hasAnyRole("ADMIN", "CALCULATOR")
                .requestMatchers(HttpMethod.DELETE, "/api/tax-rates/{id}").hasAnyRole("ADMIN", "CALCULATOR")
                .requestMatchers(HttpMethod.POST, "/api/charges").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/charges/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/charges/generate").hasRole("CALCULATOR")
                .anyRequest().denyAll())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) -> response.setStatus(204))
                .failureHandler(failureHandler))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)))
            .sessionManagement(session -> session
                .maximumSessions(1)
                .sessionRegistry(sessionRegistry())
                .expiredSessionStrategy(event -> failureHandler.writeError(event.getResponse(), 401, "Сессия истекла")))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, exception) -> {
                    if (request.getServletPath().startsWith("/api/")) {
                        failureHandler.writeError(response, 401, "Требуется авторизация");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/login.html");
                    }
                })
                .accessDeniedHandler((request, response, exception) ->
                    failureHandler.writeError(response, 403, "Доступ запрещён или некорректный CSRF-токен")));
        return http.build();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }
}
