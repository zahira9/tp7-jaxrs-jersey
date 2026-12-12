package ma.banque.msbanque.entities;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double solde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @XmlTransient
    private LocalDate dateCreation;

    @Enumerated(EnumType.ORDINAL)
    private TypeCompte type;

    /**
     * Les types Java 8+ (LocalDate) ne sont pas supportés nativement par JAXB.
     * Ce getter expose le champ en texte pour la sérialisation XML, en lecture seule.
     */
    public String getDateCreationFormatted() {
        return dateCreation == null ? null : dateCreation.toString();
    }
}
