package com.dit.bibliotheque.emprunt.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "emprunts")
@Data
@NoArgsConstructor
public class Emprunt {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long livreId;
    
    @Column(nullable = false)
    private Long utilisateurId;
    
    private String titreLivre;
    
    private String nomUtilisateur;
    
    @Column(nullable = false)
    private LocalDate dateEmprunt;
    
    private LocalDate dateRetourPrevue;
    
    private LocalDate dateRetourReelle;
    
    @Enumerated(EnumType.STRING)
    private StatutEmprunt statut = StatutEmprunt.EN_COURS;
    
    private String commentaire;
    
    private LocalDateTime dateCreation;
    
    private Integer penalite = 0;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateEmprunt = LocalDate.now();
        dateRetourPrevue = dateEmprunt.plusDays(14); // 14 jours par défaut
    }
}

enum StatutEmprunt {
    EN_COURS, RETOURNE, EN_RETARD, PERDU
}