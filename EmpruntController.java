package com.dit.bibliotheque.emprunt.controller;

import com.dit.bibliotheque.emprunt.entity.Emprunt;
import com.dit.bibliotheque.emprunt.repository.EmpruntRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/emprunts")
@CrossOrigin(origins = "*")
public class EmpruntController {
    
    @Autowired
    private EmpruntRepository empruntRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private final String LIVRE_SERVICE_URL = "http://livre-service:8081/api/livres";
    private final String UTILISATEUR_SERVICE_URL = "http://utilisateur-service:8082/api/utilisateurs";
    
    @GetMapping
    public List<Emprunt> getAllEmprunts() {
        return empruntRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Emprunt> getEmpruntById(@PathVariable Long id) {
        Optional<Emprunt> emprunt = empruntRepository.findById(id);
        return emprunt.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/utilisateur/{utilisateurId}")
    public List<Emprunt> getEmpruntsByUtilisateur(@PathVariable Long utilisateurId) {
        return empruntRepository.findByUtilisateurIdOrderByDateEmpruntDesc(utilisateurId);
    }
    
    @GetMapping("/livre/{livreId}")
    public List<Emprunt> getEmpruntsByLivre(@PathVariable Long livreId) {
        return empruntRepository.findByLivreIdOrderByDateEmpruntDesc(livreId);
    }
    
    @GetMapping("/encours")
    public List<Emprunt> getEmpruntsEnCours() {
        return empruntRepository.findByStatut("EN_COURS");
    }
    
    @GetMapping("/retards")
    public List<Emprunt> getEmpruntsEnRetard() {
        return empruntRepository.findEmpruntsEnRetard(LocalDate.now());
    }
    
    @PostMapping
    public ResponseEntity<?> createEmprunt(@RequestBody Emprunt emprunt) {
        // Vérifier si le livre existe et est disponible
        try {
            ResponseEntity<Map> livreResponse = restTemplate.getForEntity(
                LIVRE_SERVICE_URL + "/" + emprunt.getLivreId(), 
                Map.class);
            
            if (livreResponse.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> livre = livreResponse.getBody();
                Integer disponibles = (Integer) livre.get("exemplairesDisponibles");
                
                if (disponibles != null && disponibles > 0) {
                    // Récupérer les infos du livre
                    emprunt.setTitreLivre((String) livre.get("titre"));
                    
                    // Récupérer les infos de l'utilisateur
                    ResponseEntity<Map> userResponse = restTemplate.getForEntity(
                        UTILISATEUR_SERVICE_URL + "/" + emprunt.getUtilisateurId(),
                        Map.class);
                    
                    if (userResponse.getStatusCode().is2xxSuccessful()) {
                        Map<String, Object> user = userResponse.getBody();
                        emprunt.setNomUtilisateur(
                            user.get("prenom") + " " + user.get("nom")
                        );
                    }
                    
                    // Mettre à jour la disponibilité du livre
                    restTemplate.patchForObject(
                        LIVRE_SERVICE_URL + "/" + emprunt.getLivreId() + "/disponibilite?changement=-1",
                        null,
                        Void.class
                    );
                    
                    Emprunt savedEmprunt = empruntRepository.save(emprunt);
                    return ResponseEntity.status(HttpStatus.CREATED).body(savedEmprunt);
                } else {
                    return ResponseEntity.badRequest().body("Livre non disponible");
                }
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                               .body("Erreur de communication avec les services");
        }
        
        return ResponseEntity.badRequest().build();
    }
    
    @PutMapping("/{id}/retour")
    public ResponseEntity<Emprunt> retournerLivre(@PathVariable Long id) {
        Optional<Emprunt> empruntOpt = empruntRepository.findById(id);
        
        if (empruntOpt.isPresent()) {
            Emprunt emprunt = empruntOpt.get();
            emprunt.setDateRetourReelle(LocalDate.now());
            emprunt.setStatut(StatutEmprunt.RETOURNE);
            
            // Calculer pénalité si retard
            if (emprunt.getDateRetourReelle().isAfter(emprunt.getDateRetourPrevue())) {
                long joursRetard = emprunt.getDateRetourPrevue()
                        .until(emprunt.getDateRetourReelle(), java.time.temporal.ChronoUnit.DAYS);
                emprunt.setPenalite((int) (joursRetard * 100)); // 100 FCFA par jour de retard
            }
            
            // Mettre à jour la disponibilité du livre
            restTemplate.patchForObject(
                LIVRE_SERVICE_URL + "/" + emprunt.getLivreId() + "/disponibilite?changement=+1",
                null,
                Void.class
            );
            
            Emprunt updatedEmprunt = empruntRepository.save(emprunt);
            return ResponseEntity.ok(updatedEmprunt);
        }
        
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/statistiques")
    public ResponseEntity<?> getStatistiques() {
        List<Emprunt> tousEmprunts = empruntRepository.findAll();
        List<Emprunt> empruntsEnCours = empruntRepository.findByStatut("EN_COURS");
        List<Emprunt> empruntsEnRetard = empruntRepository.findEmpruntsEnRetard(LocalDate.now());
        
        long totalPenalites = tousEmprunts.stream()
                .mapToInt(Emprunt::getPenalite).sum();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEmprunts", (long) tousEmprunts.size());
        stats.put("empruntsEnCours", (long) empruntsEnCours.size());
        stats.put("empruntsEnRetard", (long) empruntsEnRetard.size());
        stats.put("totalPenalites", totalPenalites);
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/historique/utilisateur/{utilisateurId}")
    public List<Emprunt> getHistoriqueUtilisateur(@PathVariable Long utilisateurId) {
        return empruntRepository.findByUtilisateurIdOrderByDateEmpruntDesc(utilisateurId);
    }
}