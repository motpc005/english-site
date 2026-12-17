package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.english.site.entity.GrammarCategoryEntity;
import com.english.site.entity.GrammarSubcategoryEntity;

public interface GrammarSubcategoryRepository extends JpaRepository<GrammarSubcategoryEntity, Long> {

	// ---------- Read ----------

	// Retrieves all subcategories ordered by display order and ID.
	List<GrammarSubcategoryEntity> findAllByOrderByDisplayOrderAscIdAsc();

	// Retrieves all subcategories belonging to a category.
	List<GrammarSubcategoryEntity> findByCategoryOrderByDisplayOrderAscIdAsc(GrammarCategoryEntity category);

	// Retrieves the subcategory with the highest display order within a category.
	GrammarSubcategoryEntity findTopByCategoryOrderByDisplayOrderDesc(GrammarCategoryEntity category);
	
	// Retrieves a subcategory by ID together with its category.
	@EntityGraph(attributePaths = "category")
	Optional<GrammarSubcategoryEntity> findWithCategoryById(Long id);

	// ---------- Dependency Checks ----------

	// Checks whether a category contains any subcategories.
	boolean existsByCategory(GrammarCategoryEntity category);

}
