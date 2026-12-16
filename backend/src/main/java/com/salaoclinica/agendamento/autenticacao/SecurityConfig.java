package com.salaoclinica.agendamento.autenticacao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.salaoclinica.agendamento.web.ErroResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String MENSAGEM_NAO_AUTENTICADO = "Autenticação necessária.";
    private static final String MENSAGEM_ACESSO_NEGADO = "Acesso negado.";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public OwnerAccount ownerAccount(
            @Value("${OWNER_EMAIL:}") String email,
            @Value("${OWNER_PASSWORD:}") String senha,
            PasswordEncoder passwordEncoder) {
        return OwnerAccount.criar(email, senha, passwordEncoder);
    }

    @Bean
    public UserDetailsService userDetailsService(OwnerAccount ownerAccount) {
        UserDetails dono = User.withUsername(ownerAccount.email())
                .password(ownerAccount.senhaHash())
                .roles("DONO")
                .build();
        return new InMemoryUserDetailsManager(dono);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectMapper objectMapper,
            SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository,
            @Value("${app.security.csrf-enabled:true}") boolean csrfEnabled) throws Exception {
        AuthenticationEntryPoint entryPoint = (request, response, exception) ->
                escreverErro(response, objectMapper, HttpStatus.UNAUTHORIZED, MENSAGEM_NAO_AUTENTICADO);
        AccessDeniedHandler accessDeniedHandler = (request, response, exception) ->
                escreverErro(response, objectMapper, HttpStatus.FORBIDDEN, MENSAGEM_ACESSO_NEGADO);

        http
                .csrf(csrf -> {
                    if (csrfEnabled) {
                        csrf.csrfTokenRepository(csrfTokenRepository)
                                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler());
                    } else {
                        csrf.disable();
                    }
                })
                .cors(Customizer.withDefaults())
                .securityContext(contexto -> contexto.securityContextRepository(securityContextRepository))
                .authorizeHttpRequests(autorizacao -> autorizacao
                        .requestMatchers("/api/auth/login", "/api/auth/csrf", "/api/status").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(excecao -> excecao
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable);

        return http.build();
    }

    private static void escreverErro(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus status,
            String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), ErroResponse.simples(mensagem));
    }
}
