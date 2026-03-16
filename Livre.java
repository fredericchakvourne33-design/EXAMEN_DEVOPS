package com.dit.bibliotheque.livre.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "livres")
@Data
@NoArgsConstructor
public class Livre {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false)
    private String auteur;
    
    @Column(unique = true, nullable = false)
    private String isbn;
    
    @Column(length = 2000)
    private String description;
    
    private String editeur;
    
    private Integer anneePublication;
    
    private String categorie;
    
    private String langue;
    
    private Integer nombrePages;
    
    private String emplacement;
    
    @Column(nullable = false)
    private Integer exemplairesTotal = 1;
    
    @Column(nullable = false)
    private Integer exemplairesDisponibles = 1;
    
    private String imageUrl;
    
    @Column(nullable = false)
    private Boolean actif = true;
    
    private LocalDateTime dateCreation;
    
    private LocalDateTime dateModification;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
        dateModification = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        dateModification = LocalDateTime.now();
    }
}