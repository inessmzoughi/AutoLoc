package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import tn.esprit.autoloc.repository.dto.AgenceEmployeCount;
import tn.esprit.autoloc.web.dto.UpdateAgenceEmployesRequest;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import jakarta.validation.Valid;

import java.util.List;

@Tag(name = "Agences", description = "Gestion des agences")
@RestController
@RequestMapping("agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister toutes les agences")
    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtos(agenceService.findAll());
    }

    @Operation(summary = "Rechercher une agence par nom exact")
    @GetMapping("recherche/nom")
    public AgenceDTO findByNomExact(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNomExact(nom));
    }

    @Operation(summary = "Rechercher les agences par une partie d'adresse")
    @GetMapping("recherche/adresse")
    public List<AgenceDTO> findByAdressePartielle(@RequestParam String partie) {
        return agenceMapper.toDtos(agenceService.findByAdressePartielle(partie));
    }

    @Operation(summary = "Lister les agences avec le nombre de leurs véhicules")
    @GetMapping("vehicules/effectif")
    public List<AgenceVehiculeCount> findAgencesWithVehicleCounts() {
        return agenceService.findAgencesWithVehicleCounts();
    }

    @Operation(summary = "Lister les agences avec leur effectif déclaré et le nombre réel d'employés")
    @GetMapping("employes/effectifs")
    public List<AgenceEmployeCount> findAgencesWithEmployeeCounts() {
        return agenceService.findAgencesWithEmployeeCounts();
    }

    @Operation(summary = "Contrôler les effectifs et rapporter les incohérences")
    @GetMapping("rapport-effectifs")
    public List<String> controlerEffectifs() {
        return agenceService.controlerEffectifEtRapporterIncoherences();
    }

    @Operation(summary = "Mettre à jour une agence et lui ajouter des employés")
    @PutMapping("{id}/employes")
    public Agence updateAvecNouveauxEmployes(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAgenceEmployesRequest request) {
        return agenceService.updateAvecNouveauxEmployes(id, request.agence(), request.employes());
    }

    @Operation(summary = "Consulter une agence par son identifiant")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("{id}")
    public AgenceDTO findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @Operation(summary = "Ajouter une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà rempli")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO agence) {
        return agenceMapper.toDto(agenceService.create(agenceMapper.toEntity(agence)));
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PutMapping("{id}")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceDTO agence) {
        return agenceMapper.toDto(agenceService.update(id, agenceMapper.toEntity(agence)));
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @Operation(summary = "Simuler le coût de location des véhicules d'une agence")
    @ApiResponse(responseCode = "200", description = "Rapport de simulation")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("{id}/simulation")
    public String simuler(@PathVariable Long id,
                          @RequestParam int jours,
                          @RequestParam VehiculeOffre offre) {
        return agenceService.simuler(id, jours, offre);
    }
}
