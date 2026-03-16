package com.dit.bibliotheque.livre.repository;

import com.dit.bibliotheque.livre.entity.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {
    
    List<Livre> findByTitreContainingIgnoreCase(String titre);
    
    List<Livre> findByAuteurContainingIgnoreCase(String auteur);
    
    List<Livre> findByIsbn(String isbn);
    
    List<Livre> findByCategorie(String categorie);
    
    @Query("SELECT l FROM Livre l WHERE " +
           "LOWER(l.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.auteur) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.isbn) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Livre> rechercher(@Param("keyword") String keyword);
    
    List<Livre> findByExemplairesDisponiblesGreaterThan(int minimum);
    
    @Query("SELECT COUNT(l) FROM Livre l")
    long countTotalLivres();
}