package com.dit.bibliotheque.utilisateur.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateurs")
@Data
@NoArgsConstructor
public class Utilisateur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String matricule;
    
    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false)
    private String prenom;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String telephone;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeUtilisateur type;
    
    private String departement;
    
    private String niveau; // Pour les étudiants
    
    private String fonction; // Pour les professeurs
    
    private LocalDateTime dateInscription;
    
    private Boolean actif = true;
    
    private String motDePasseHash;
    
    private LocalDateTime derniereConnexion;
    
    @PrePersist
    protected void onCreate() {
        dateInscription = LocalDateTime.now();
    }
}

enum TypeUtilisateur {
    ETUDIANT, PROFESSEUR, PERSONNEL_ADMINISTRATIF
}