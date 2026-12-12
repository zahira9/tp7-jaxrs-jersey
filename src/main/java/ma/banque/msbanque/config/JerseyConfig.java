package ma.banque.msbanque.config;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

/**
 * Enregistre la classe REST JAX-RS dans Jersey et fixe le préfixe commun.
 * Le chemin complet est : http://localhost:8087/banque/comptes
 */
@Component
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        packages("ma.banque.msbanque.web");
        register(ma.banque.msbanque.web.CompteRestJaxRSAPI.class);
    }
}
