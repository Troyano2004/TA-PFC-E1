package ec.edu.uteq.sic.propuestas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MsPropuestasApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsPropuestasApplication.class, args);
    }
}
