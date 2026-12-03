
package edu.nova.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }

    @Bean
    ApplicationRunner verificarControladores(ApplicationContext context) {
        return args -> {
            System.out.println("===== CONTROLADORES REGISTRADOS =====");

            for (String nombre : context.getBeanDefinitionNames()) {
                if (nombre.toLowerCase().contains("docente")) {
                    System.out.println(nombre);
                }
            }
        };
    }
}
