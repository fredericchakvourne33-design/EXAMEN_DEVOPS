package com.dit.bibliotheque.utilisateur.controller;

import com.dit.bibliotheque.utilisateur.entity.Utilisateur;
import com.dit.bibliotheque.utilisateur.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "*")
public class UtilisateurController {
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @GetMapping
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Utilisateur> getUtilisateurById(@PathVariable Long id) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);
        return utilisateur.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/matricule/{matricule}")
    public ResponseEntity<Utilisateur> getUtilisateurByMatricule(@PathVariable String matricule) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByMatricule(matricule);
        return utilisateur.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/type/{type}")
    public List<Utilisateur> getUtilisateursByType(@PathVariable String type) {
        return utilisateurRepository.findByType(type);
    }
    
    @GetMapping("/recherche")
    public List<Utilisateur> rechercherUtilisateurs(@RequestParam String q) {
        return utilisateurRepository.rechercher(q);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Utilisateur createUtilisateur(@RequestBody Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Utilisateur> updateUtilisateur(@PathVariable Long id, 
                                                         @RequestBody Utilisateur utilisateurDetails) {
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findById(id);
        
        if (utilisateurOpt.isPresent()) {
            Utilisateur utilisateur = utilisateurOpt.get();
            utilisateur.setNom(utilisateurDetails.getNom());
            utilisateur.setPrenom(utilisateurDetails.getPrenom());
            utilisateur.setEmail(utilisateurDetails.getEmail());
            utilisateur.setTelephone(utilisateurDetails.getTelephone());
            utilisateur.setDepartement(utilisateurDetails.getDepartement());
            utilisateur.setNiveau(utilisateurDetails.getNiveau());
            utilisateur.setFonction(utilisateurDetails.getFonction());
            
            Utilisateur updatedUtilisateur = utilisateurRepository.save(utilisateur);
            return ResponseEntity.ok(updatedUtilisateur);
        }
        
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUtilisateur(@PathVariable Long id) {
        if (utilisateurRepository.existsById(id)) {
            utilisateurRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/statistiques")
    public ResponseEntity<?> getStatistiques() {
        long total = utilisateurRepository.count();
        long etudiants = utilisateurRepository.countByType("ETUDIANT");
        long professeurs = utilisateurRepository.countByType("PROFESSEUR");
        long personnel = utilisateurRepository.countByType("PERSONNEL_ADMINISTRATIF");
        
        return ResponseEntity.ok(new Object() {
            public final long total = total;
            public final long etudiants = etudiants;
            public final long professeurs = professeurs;
            public final long personnel = personnel;
        });
    }
}