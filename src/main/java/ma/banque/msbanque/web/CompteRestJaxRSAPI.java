package ma.banque.msbanque.web;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.banque.msbanque.entities.Compte;
import ma.banque.msbanque.repositories.CompteRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Service REST JAX-RS (Jersey). Les méthodes produisent et consomment JSON et XML.
 */
@Component
@Path("/banque")
public class CompteRestJaxRSAPI {

    private final CompteRepository compteRepository;

    public CompteRestJaxRSAPI(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @Path("/comptes")
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public List<Compte> getComptes() {
        return compteRepository.findAll();
    }

    @Path("/comptes/{id}")
    @GET
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response getCompte(@PathParam("id") Long id) {
        return compteRepository.findById(id)
                .map(c -> Response.ok(c).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @Path("/comptes")
    @POST
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response addCompte(Compte compte) {
        Compte saved = compteRepository.save(compte);
        return Response.status(Response.Status.CREATED).entity(saved).build();
    }

    @Path("/comptes/{id}")
    @PUT
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response updateCompte(@PathParam("id") Long id, Compte compte) {
        return compteRepository.findById(id)
                .map(existing -> {
                    existing.setSolde(compte.getSolde());
                    existing.setDateCreation(compte.getDateCreation());
                    existing.setType(compte.getType());
                    return Response.ok(compteRepository.save(existing)).build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @Path("/comptes/{id}")
    @DELETE
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Response deleteCompte(@PathParam("id") Long id) {
        if (!compteRepository.existsById(id)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        compteRepository.deleteById(id);
        return Response.noContent().build();
    }
}
