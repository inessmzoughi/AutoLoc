package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateAgenceEmployesRequest(
        @NotNull @Valid Agence agence,
        @NotNull List<@Valid Employe> employes) {
}
