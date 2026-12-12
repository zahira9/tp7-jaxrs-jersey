package ma.banque.msbanque;

import ma.banque.msbanque.entities.Compte;
import ma.banque.msbanque.entities.TypeCompte;
import ma.banque.msbanque.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class MsBanqueApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsBanqueApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CompteRepository compteRepository) {
        return args -> {
            if (compteRepository.count() == 0) {
                compteRepository.save(new Compte(null, 5200.0, LocalDate.now(), TypeCompte.EPARGNE));
                compteRepository.save(new Compte(null, 1250.5, LocalDate.now(), TypeCompte.COURANT));
                compteRepository.save(new Compte(null, 8800.0, LocalDate.now(), TypeCompte.EPARGNE));
            }
            compteRepository.findAll().forEach(System.out::println);
        };
    }
}
