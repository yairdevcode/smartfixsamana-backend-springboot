package com.smartfixsamana.auth;

import java.util.Arrays;
import java.util.List;

import jakarta.servlet.DispatcherType;

import com.smartfixsamana.auth.filter.JwtAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class SecurityConfig {

    private final AuthenticationConfiguration authenticationConfiguration;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Bean
    AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          AuthenticationConfiguration authenticationConfiguration,
                          RestAuthenticationEntryPoint restAuthenticationEntryPoint) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationConfiguration = authenticationConfiguration;
        this.restAuthenticationEntryPoint = restAuthenticationEntryPoint;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        return http
                .authorizeHttpRequests(
                                        //Clientes
                    athz -> athz
                                // Spring Security also authorizes the internal ERROR dispatch. Without this,
                                // every ResponseStatusException is forwarded to /error, blocked there, and
                                // reaches the client as an empty 403 instead of its real status and message
                                // (e.g. "Stock insuficiente" 400).
                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                                .requestMatchers(HttpMethod.GET, "/customers", "/customers/page/{page}").permitAll()
                                .requestMatchers(HttpMethod.GET, "/customers/{id}").hasAnyRole("USER", "ADMIN")
                                .requestMatchers(HttpMethod.POST, "/customers").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/customers/{id}").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/customers/{id}").hasRole("ADMIN")

                                        //Celulares
                                .requestMatchers(HttpMethod.GET, "/phones", "/phones/page/{page}").permitAll()
                                .requestMatchers(HttpMethod.GET, "/phones", "/phones/search").permitAll()
                                .requestMatchers(HttpMethod.GET, "/phones/{id}").hasAnyRole("USER", "ADMIN")
                                .requestMatchers(HttpMethod.POST, "/phones").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/phones/{id}").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/phones/{id}").hasRole("ADMIN")

                                        //Reparaciones
                                .requestMatchers(HttpMethod.GET, "/repairs", "/repairs/page/{page}", "/repairs/search").permitAll()
                                .requestMatchers(HttpMethod.GET, "/repairs/count").permitAll()
                                .requestMatchers(HttpMethod.GET, "/repairs/{id}").hasAnyRole("USER", "ADMIN")
                                .requestMatchers(HttpMethod.POST, "/repairs").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/repairs/{id}").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PATCH, "/repairs/{id}/labor-cost").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/repairs/{id}").hasRole("ADMIN")

                            // Tipos de Repuesto
                            .requestMatchers(HttpMethod.GET, "/api/part-types").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/part-types/search").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/part-types/{id}").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/part-types").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/part-types/{id}").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/part-types/{id}").hasRole("ADMIN")

                            // Catálogo Repuestos - RUTAS ESPECÍFICAS PRIMERO
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/all").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/search").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/search/available").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/available").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/low-stock").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/by-phone/{phoneId}").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/parts-catalog/{id}").hasAnyRole("USER", "ADMIN")  // ← AL FINAL
                            .requestMatchers(HttpMethod.POST, "/api/parts-catalog").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/parts-catalog/{id}").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/parts-catalog/{id}").hasRole("ADMIN")

                                        //RepairPart (parts associated with repairs)
                                .requestMatchers(HttpMethod.GET, "/api/repairs/{repairId}/parts").hasAnyRole("USER", "ADMIN")
                                .requestMatchers(HttpMethod.POST, "/api/repairs/{repairId}/parts").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/api/repairs/{repairId}/parts/{repairPartId}").hasRole("ADMIN")

                            // ═══════════════ REPARACIONES EXTERNAS ═══════════════
                            .requestMatchers(HttpMethod.GET, "/api/external-repairs/**").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/external-repairs/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/external-repairs/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/external-repairs/**").hasRole("ADMIN")

                            // ═══════════════ SETTLEMENTS (LIQUIDACIONES) ═══════════════
                            .requestMatchers(HttpMethod.GET, "/api/settlements/**").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/settlements/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/settlements/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/settlements/**").hasRole("ADMIN")

                            // ═══════════════ GANANCIAS (EARNINGS) ═══════════════
                            .requestMatchers(HttpMethod.GET, "/api/earnings/**").hasAnyRole("USER", "ADMIN")

                                          //InventoryMovement
                            .requestMatchers(HttpMethod.GET, "/api/inventory-movements").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/inventory-movements/{id}").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/inventory-movements/part-catalog/{id}").hasAnyRole("USER", "ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/inventory-movements").hasRole("ADMIN")


                                         //Usuarios
                            .requestMatchers(HttpMethod.POST, "/userslogin").permitAll()
                            .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

                            .anyRequest().authenticated())
                .cors(cors -> cors.configurationSource(configurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(restAuthenticationEntryPoint))
                .build();

    }

    @Bean
    CorsConfigurationSource configurationSource() {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedOrigins(List.of("http://localhost:4200",
                "https://smartfixsamana.com",
                "https://www.smartfixsamana.com",
                "http://smartfixsamana.com"));
        config.setAllowedMethods(Arrays.asList("POST", "GET", "PUT", "DELETE", "PATCH"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;

    }

    @Bean
    FilterRegistrationBean<CorsFilter> corsFilter() {

        FilterRegistrationBean<CorsFilter> corsBean = new FilterRegistrationBean<>(
                new CorsFilter(this.configurationSource()));
        corsBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return corsBean;

    }

}
