package br.com.senai.reservasalas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST sem formulário/sessão: CSRF desligado, senão POST/PUT/PATCH dão 403
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/status", "/error").permitAll()   // rota pública
                        .anyRequest().authenticated()                      // todo o resto exige login
                )
                // HTTP Basic: sem credencial ou credencial errada -> 401 Unauthorized
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    // Codificador de senha: BCrypt (gera hash, nunca guarda a senha em texto puro)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Usuário fixo pedido no enunciado (sem cadastro de usuários)
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails avaliador = User.withUsername("avaliador")
                .password(encoder.encode("senai123"))
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(avaliador);
    }
}
