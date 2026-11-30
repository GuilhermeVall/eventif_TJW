package br.edu.ifce.eventif;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Habilita autoconfiguração, varredura de componentes (em br.edu.ifce.eventif e subpacotes) e configuração Spring Boot
@SpringBootApplication
public class EventifApplication {

    public static void main(String[] args) {
        // Inicializa o contexto do Spring Boot e sobe o servidor embutido (Tomcat)
        SpringApplication.run(EventifApplication.class, args);
    }

}
