package br.com.cotiinformatica.api_tarefas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        return http

                //Desabilitar CSRF
                .csrf(csrf -> csrf.disable())

                //Habilitar suporte ao CORS
                .cors(Customizer.withDefaults())

                //Desabilitar sessões no servidor
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                //Configurar permissões de acesso
                .authorizeHttpRequests(auth -> auth

                        //Liberar o Swagger
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        //Proteger os demais endpoints
                        .anyRequest().authenticated()
                )

                //Habilitar autenticação JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults()))

                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {

        //Converter a chave GUID em bytes
        var chave = jwtSecret.getBytes(StandardCharsets.UTF_8);

        //Configurar a chave de assinatura
        var secretKey = new SecretKeySpec(
                chave, "HmacSHA256");

        //Configurar a validação do token JWT
        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}