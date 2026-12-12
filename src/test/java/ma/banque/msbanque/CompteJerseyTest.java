package ma.banque.msbanque;

import ma.banque.msbanque.entities.Compte;
import ma.banque.msbanque.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CompteJerseyTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private CompteRepository compteRepository;

    @BeforeEach
    void clean() {
        compteRepository.deleteAll();
    }

    private Compte nouveauCompte(double solde) {
        return new Compte(null, solde, LocalDate.parse("2024-10-30"), ma.banque.msbanque.entities.TypeCompte.EPARGNE);
    }

    @Test
    void generateurEnJson() {
        ResponseEntity<String> response = rest.getForEntity("/api/banque/comptes", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().getContentType().includes(MediaType.APPLICATION_JSON));
    }

    @Test
    void generateurEnXml() {
        rest.postForEntity("/api/banque/comptes", nouveauCompte(5000), String.class);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_XML));
        ResponseEntity<String> response = rest.exchange("/api/banque/comptes", HttpMethod.GET,
                new HttpEntity<>(headers), String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().getContentType().includes(MediaType.APPLICATION_XML));
        assertTrue(response.getBody().contains("<comptes>") || response.getBody().contains("<compte>"));
    }

    @Test
    void cycleCrudComplet() {
        Compte cree = rest.postForObject("/api/banque/comptes", nouveauCompte(1200), Compte.class);
        assertNotNull(cree.getId());

        ResponseEntity<Compte> lu = rest.getForEntity("/api/banque/comptes/" + cree.getId(), Compte.class);
        assertEquals(HttpStatus.OK, lu.getStatusCode());
        assertEquals(1200, lu.getBody().getSolde(), 0.001);

        Compte modif = new Compte(null, 3000, LocalDate.parse("2025-01-15"), ma.banque.msbanque.entities.TypeCompte.COURANT);
        rest.put("/api/banque/comptes/" + cree.getId(), modif);
        assertEquals(3000, compteRepository.findById(cree.getId()).orElseThrow().getSolde(), 0.001);
        assertEquals(ma.banque.msbanque.entities.TypeCompte.COURANT,
                compteRepository.findById(cree.getId()).orElseThrow().getType());

        rest.delete("/api/banque/comptes/" + cree.getId());
        assertFalse(compteRepository.existsById(cree.getId()));
    }

    @Test
    void compteInexistantRenvoie404() {
        ResponseEntity<String> response = rest.getForEntity("/api/banque/comptes/999999", String.class);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void creationEnXml() {
        String xml = "<compte><solde>2500.0</solde><type>COURANT</type></compte>";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_XML));

        ResponseEntity<String> response = rest.exchange("/api/banque/comptes", HttpMethod.POST,
                new HttpEntity<>(xml, headers), String.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1, compteRepository.count());
        assertEquals(2500.0, compteRepository.findAll().get(0).getSolde(), 0.001);
    }
}
