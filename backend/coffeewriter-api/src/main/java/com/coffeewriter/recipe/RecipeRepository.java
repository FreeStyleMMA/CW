package com.coffeewriter.recipe;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
	
    List<Recipe> findByMember_Id(Long id);
    
    Optional<Recipe> findById(Long id);
    
    Optional<Recipe> findByIdAndMember_Id(Long id,Long memberPk);
    
    List<Recipe> findByBeanIdOrderByCreatedAtDesc(Long beanId);
    
    List<Recipe> findTop4ByOrderByCreatedAtDesc();
    
    @Query("SELECT AVG(r.rating) FROM Recipe r")
    
    Double findAverageRating();
    
    boolean existsByIdAndMember_Id(Long id, Long memberPk);
	}