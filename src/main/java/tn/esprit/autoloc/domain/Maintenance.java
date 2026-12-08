package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "maintenance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Maintenance {

    @JsonIgnoreProperties({"agence", "reservations", "equipements"})
    @ManyToOne
    @JoinColumn(name = "vehicule_id")
    @NotNull
    private Vehicule vehicule;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMaintenance;

    @Column(nullable = false)
    @NotNull
    private LocalDate dateDebut;

    @Column(nullable = false)
    @NotNull
    private LocalDate dateFin;

    @Column(length = 255)
    @Size(max = 255)
    private String description;
}
