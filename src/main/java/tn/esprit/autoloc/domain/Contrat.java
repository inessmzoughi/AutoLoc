package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "contrat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contrat {

    @JsonIgnoreProperties("contrat")
    @OneToMany(mappedBy = "contrat", fetch = FetchType.EAGER)
    private Set<Paiement> paiements = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idContrat;

    @Column(nullable = false)
    @NotNull
    private LocalDate dateSignature;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull @DecimalMin("0.0")
    private BigDecimal montantTotal;

    @Column(nullable = false)
    private boolean valide;
}
