package tn.esprit.autoloc.domain;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "agence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agence {

    @JsonIgnoreProperties({"agence", "reservations", "equipements"})
    @OneToMany(mappedBy = "agence", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Vehicule> vehicules = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    private Set<Employe> employes = new HashSet<>();
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;

    @Column(nullable = false, length = 100)
    @NotBlank @Size(max = 100)
    private String nom;

    @Column(nullable = false, length = 50)
    @NotBlank @Size(max = 50)
    private String ville;

    @Column(nullable = false, length = 150)
    @NotBlank @Size(max = 150)
    private String adresse;

    @Column(nullable = false, length = 20)
    @NotBlank @Size(max = 20)
    private String telephone;

    @Column
    private Integer effectif;

    public void addEmploye(Employe employe) {
        if (employe != null) {
            employes.add(employe);
            employe.setAgence(this);
        }
    }

    public void removeEmploye(Employe employe) {
        if (employe != null && employes.remove(employe)) {
            employe.setAgence(null);
        }
    }
}
