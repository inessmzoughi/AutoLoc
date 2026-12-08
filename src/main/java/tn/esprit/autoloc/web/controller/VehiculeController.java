package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Véhicules", description = "Gestion des véhicules")
@RestController
@RequestMapping("vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService service;
    private final IAgenceService agenceService;
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Lister les véhicules")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDtos(service.findAll());
    }

    @Operation(summary = "Lister les véhicules à partir d'un tarif journalier, du plus cher au moins cher")
    @GetMapping("recherche/tarif-minimum")
    public List<VehiculeDTO> findByTarifMinimum(@RequestParam BigDecimal tarif) {
        return vehiculeMapper.toDtos(service.findByTarifMinimum(tarif));
    }

    @Operation(summary = "Consulter un véhicule par immatriculation")
    @GetMapping("recherche/immatriculation")
    public VehiculeDTO findByImmatriculation(@RequestParam String valeur) {
        return vehiculeMapper.toDto(service.findByImmatriculation(valeur));
    }

    @Operation(summary = "Lister les véhicules des agences ayant au moins l'effectif indiqué")
    @GetMapping("recherche/effectif-agence")
    public List<VehiculeDTO> findByAgencySizeAtLeast(@RequestParam long effectif) {
        return vehiculeMapper.toDtos(service.findByAgencySizeAtLeast(effectif));
    }

    @Operation(summary = "Lister les marques distinctes")
    @GetMapping("marques")
    public List<String> findDistinctMarques() {
        return service.findDistinctMarques();
    }

    @Operation(summary = "Lister les véhicules dont le tarif dépasse la moyenne")
    @GetMapping("recherche/tarif-superieur-moyenne")
    public List<VehiculeDTO> findAboveAveragePrice() {
        return vehiculeMapper.toDtos(service.findAboveAveragePrice());
    }

    @Operation(summary = "Créer un véhicule avec des valeurs par défaut")
    @PostMapping("defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO createDefault() {
        return vehiculeMapper.toDto(service.createDefault());
    }

    @Operation(summary = "Désaffecter l'agence d'un véhicule sans supprimer le véhicule")
    @DeleteMapping("{id}/agence")
    public VehiculeDTO desaffecterAgence(@PathVariable Long id) {
        return vehiculeMapper.toDto(service.desaffecterAgence(id));
    }

    @Operation(summary = "Affecter une agence existante à un véhicule")
    @PutMapping("{id}/agence/{idAgence}")
    public VehiculeDTO affecterAgence(@PathVariable Long id, @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(service.affecterAgence(id, idAgence));
    }

    @Operation(summary = "Affecter un équipement existant à un véhicule")
    @PutMapping("{id}/equipements/{idEquipement}")
    public VehiculeDTO affecterEquipement(@PathVariable Long id, @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(service.affecterEquipement(id, idEquipement));
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("{id}")
    public VehiculeDTO findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(service.findById(id));
    }

    @Operation(summary = "Ajouter un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant déjà rempli")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO dto) {
        return vehiculeMapper.toDto(service.create(toEntity(dto)));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("{id}")
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        return vehiculeMapper.toDto(service.update(id, toEntity(dto)));
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        service.deleteById(id);
    }

    private Vehicule toEntity(VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        if (dto.idAgence() != null) {
            vehicule.setAgence(agenceService.findById(dto.idAgence()));
        }
        return vehicule;
    }
}
