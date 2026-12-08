package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

public record AgenceDTO(
        Long idAgence,
        @NotBlank @Size(max = 100) String nom,
        @NotBlank @Size(max = 50) String ville,
        @NotBlank @Size(max = 150) String adresse,
        @NotBlank @Size(max = 20) String telephone,
        @Min(0) Integer effectif) {
}
