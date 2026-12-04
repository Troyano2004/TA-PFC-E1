package ec.edu.uteq.sic.propuestas.cliente;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClienteConfig {

    @Bean
    UsuariosClient usuariosClient(@Value("${usuarios.url}") String url,
                                  @Value("${usuarios.timeout-conexion-ms}") int conexionMs,
                                  @Value("${usuarios.timeout-lectura-ms}") int lecturaMs,
                                  CircuitBreakerFactory<?, ?> cortocircuitos) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofMillis(conexionMs));
        fabrica.setReadTimeout(Duration.ofMillis(lecturaMs));
        RestClient restClient = RestClient.builder()
                .baseUrl(url)
                .requestFactory(fabrica)
                .build();
        return new UsuariosClient(restClient, cortocircuitos, url);
    }
}
