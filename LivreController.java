package com.dit.bibliotheque.livre.controller;

import com.dit.bibliotheque.livre.entity.Livre;
import com.dit.bibliotheque.livre.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/livres")
@CrossOrigin(origins = "*")
public class LivreController {
    
    @Autowired
    private LivreRepository livreRepository;
    
    // GET: Récupérer tous les livres
    @GetMapping
    public List<Livre> getAllLivres() {
        return livreRepository.findAll();
    }
    
    // GET: Récupérer un livre par ID
    @GetMapping("/{id}")
    public ResponseEntity<Livre> getLivreById(@PathVariable Long id) {
        Optional<Livre> livre = livreRepository.findById(id);
        return livre.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // GET: Recherche de livres
    @GetMapping("/recherche")
    public List<Livre> rechercherLivres(@RequestParam String q) {
        return livreRepository.rechercher(q);
    }
    
    // GET: Livres par auteur
    @GetMapping("/auteur/{auteur}")
    public List<Livre> getLivresByAuteur(@PathVariable String auteur) {
        return livreRepository.findByAuteurContainingIgnoreCase(auteur);
    }
    
    // GET: Livres par catégorie
    @GetMapping("/categorie/{categorie}")
    public List<Livre> getLivresByCategorie(@PathVariable String categorie) {
        return livreRepository.findByCategorie(categorie);
    }
    
    // GET: Livres disponibles
    @GetMapping("/disponibles")
    public List<Livre> getLivresDisponibles() {
        return livreRepository.findByExemplairesDisponiblesGreaterThan(0);
    }
    
    // POST: Ajouter un livre
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livre createLivre(@RequestBody Livre livre) {
        return livreRepository.save(livre);
    }
    
    // PUT: Modifier un livre
    @PutMapping("/{id}")
    public ResponseEntity<Livre> updateLivre(@PathVariable Long id, @RequestBody Livre livreDetails) {
        Optional<Livre> livreOpt = livreRepository.findById(id);
        
        if (livreOpt.isPresent()) {
            Livre livre = livreOpt.get();
            livre.setTitre(livreDetails.getTitre());
            livre.setAuteur(livreDetails.getAuteur());
            livre.setIsbn(livreDetails.getIsbn());
            livre.setDescription(livreDetails.getDescription());
            livre.setEditeur(livreDetails.getEditeur());
            livre.setAnneePublication(livreDetails.getAnneePublication());
            livre.setCategorie(livreDetails.getCategorie());
            livre.setLangue(livreDetails.getLangue());
            livre.setNombrePages(livreDetails.getNombrePages());
            livre.setEmplacement(livreDetails.getEmplacement());
            livre.setExemplairesTotal(livreDetails.getExemplairesTotal());
            livre.setExemplairesDisponibles(livreDetails.getExemplairesDisponibles());
            livre.setImageUrl(livreDetails.getImageUrl());
            
            Livre updatedLivre = livreRepository.save(livre);
            return ResponseEntity.ok(updatedLivre);
        }
        
        return ResponseEntity.notFound().build();
    }
    
    // DELETE: Supprimer un livre
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLivre(@PathVariable Long id) {
        if (livreRepository.existsById(id)) {
            livreRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    // PATCH: Mettre à jour la disponibilité
    @PatchMapping("/{id}/disponibilite")
    public ResponseEntity<Livre> updateDisponibilite(
            @PathVariable Long id, 
            @RequestParam int changement) {
        
        Optional<Livre> livreOpt = livreRepository.findById(id);
        
        if (livreOpt.isPresent()) {
            Livre livre = livreOpt.get();
            int nouvelleDispo = livre.getExemplairesDisponibles() + changement;
            
            if (nouvelleDispo >= 0 && nouvelleDispo <= livre.getExemplairesTotal()) {
                livre.setExemplairesDisponibles(nouvelleDispo);
                Livre updatedLivre = livreRepository.save(livre);
                return ResponseEntity.ok(updatedLivre);
            }
            
            return ResponseEntity.badRequest().build();
        }
        
        return ResponseEntity.notFound().build();
    }
    
    // GET: Statistiques des livres
    @GetMapping("/statistiques")
    public ResponseEntity<?> getStatistiques() {
        List<Livre> tousLivres = livreRepository.findAll();
        long totalLivres = livreRepository.countTotalLivres();
        long totalExemplaires = tousLivres.stream()
                .mapToInt(Livre::getExemplairesTotal).sum();
        long totalDisponibles = tousLivres.stream()
                .mapToInt(Livre::getExemplairesDisponibles).sum();
        
        return ResponseEntity.ok(new Object() {
            public final long totalLivres = totalLivres;
            public final long totalExemplaires = totalExemplaires;
            public final long totalDisponibles = totalDisponibles;
            public final long totalEmpruntes = totalExemplaires - totalDisponibles;
        });
    }
}