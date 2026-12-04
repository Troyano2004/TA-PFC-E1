package ec.edu.uteq.sic.usuarios.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import ec.edu.uteq.sic.usuarios.auth.ClavesJwt;
import ec.edu.uteq.sic.usuarios.error.RespuestasSeguridad;

/**
 * Seguridad de ms-usuarios.
 *
 * Públicos: el inicio de sesión, la renovación del token, la clave pública (JWKS) y /actuator/health.
 * Todo lo demás exige un JWT válido, aunque la petición ya haya pasado por el API Gateway:
 * si alguien llega a la red interna, tampoco puede leer usuarios sin token.
 */
@Configuration
public class SeguridadConfig {

    @Bean
    ClavesJwt clavesJwt(@Value("${sic.jwt.clave-privada:}") String pem) {
        return ClavesJwt.desdePemOGenerar(pem);
    }

    @Bean
    JwtEncoder jwtEncoder(ClavesJwt claves) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(claves.jwk())));
    }

    @Bean
    JwtDecoder jwtDecoder(ClavesJwt claves) {
        return NimbusJwtDecoder.withPublicKey(claves.publica()).build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, RespuestasSeguridad respuestas) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**", "/actuator/health/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(o -> o
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles()))
                        .authenticationEntryPoint(respuestas)
                        .accessDeniedHandler(respuestas))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respuestas)
                        .accessDeniedHandler(respuestas));
        return http.build();
    }

    /** El claim "rol" del JWT se convierte en la autoridad ROLE_<rol>. */
    static JwtAuthenticationConverter convertidorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }
}
