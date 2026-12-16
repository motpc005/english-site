package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarCategoryEntity;
import com.english.site.repository.GrammarCategoryRepository;
import com.english.site.repository.GrammarSubcategoryRepository;

@Service
public class GrammarCategoryService {

    // ---------- Fields (Dependencies) ----------

    private final GrammarCategoryRepository grammarCategoryRepository;
    private final GrammarSubcategoryRepository grammarSubcategoryRepository;

    // ---------- Constructor ----------

    public GrammarCategoryService(
            GrammarCategoryRepository grammarCategoryRepository,
            GrammarSubcategoryRepository grammarSubcategoryRepository) {

        this.grammarCategoryRepository = grammarCategoryRepository;
        this.grammarSubcategoryRepository = grammarSubcategoryRepository;
    }

    // ---------- Create ----------

    // Creates a new category and assigns its display position.
    @Transactional
    public GrammarCategoryEntity createGrammarCategory(
            String name, String description, Integer displayOrder) {

        List<GrammarCategoryEntity> categories = getAllCategories();

        // Assign the next position when no display order is provided.
        if (displayOrder == null) {
            displayOrder = categories.size() + 1;
        }

        // Validate the requested display position.
        validateDisplayOrder(displayOrder, categories.size() + 1);

        // Shift existing categories down to make room.
        for (GrammarCategoryEntity existing : categories) {
            if (existing.getDisplayOrder() >= displayOrder) {
                existing.setDisplayOrder(existing.getDisplayOrder() + 1);
            }
        }

        // Create and save the new category.
        GrammarCategoryEntity category = new GrammarCategoryEntity(
                name.trim(), description, displayOrder);

        return grammarCategoryRepository.save(category);
    }

    // ---------- Read ----------

    // Retrieves all categories in display order.
    public List<GrammarCategoryEntity> getAllCategories() {
        return grammarCategoryRepository.findAllByOrderByDisplayOrderAscIdAsc();
    }

    // Retrieves a category using its database ID.
    public GrammarCategoryEntity getCategoryById(Long id) {
        return grammarCategoryRepository.findById(id)
                .orElseThrow();
    }

    // Calculates the next available display position.
    public Integer getNextDisplayOrder() {
        GrammarCategoryEntity lastCategory =
                grammarCategoryRepository.findTopByOrderByDisplayOrderDesc();

        return lastCategory == null ? 1 : lastCategory.getDisplayOrder() + 1;
    }

    // ---------- Update ----------

    // Updates an existing category's information and display position.
    @Transactional
    public GrammarCategoryEntity editGrammarCategory(
            Long id, String name, String description, Integer displayOrder) {

        // Retrieve the category being edited.
        GrammarCategoryEntity category = getCategoryById(id);

        List<GrammarCategoryEntity> categories = getAllCategories();

        Integer currentDisplayOrder = category.getDisplayOrder();

        // Keep the current position when no new position is provided.
        if (displayOrder == null) {
            displayOrder = currentDisplayOrder;
        }

        // Validate the requested display position.
        validateDisplayOrder(displayOrder, categories.size());

        // Move other categories up when this category moves earlier.
        if (displayOrder < currentDisplayOrder) {
            for (GrammarCategoryEntity existing : categories) {
                if (!existing.getId().equals(id)
                        && existing.getDisplayOrder() >= displayOrder
                        && existing.getDisplayOrder() < currentDisplayOrder) {

                    existing.setDisplayOrder(existing.getDisplayOrder() + 1);
                }
            }
        }

        // Move other categories down when this category moves later.
        else if (displayOrder > currentDisplayOrder) {
            for (GrammarCategoryEntity existing : categories) {
                if (!existing.getId().equals(id)
                        && existing.getDisplayOrder() > currentDisplayOrder
                        && existing.getDisplayOrder() <= displayOrder) {

                    existing.setDisplayOrder(existing.getDisplayOrder() - 1);
                }
            }
        }

        // Update the category's information and display position.
        category.setName(name.trim());
        category.setDescription(description);
        category.setDisplayOrder(displayOrder);

        return grammarCategoryRepository.save(category);
    }

    // ---------- Delete ----------

    // Deletes a category when it has no subcategories.
    @Transactional
    public void deleteGrammarCategory(Long id) {

        // Retrieve the category before deleting it.
        GrammarCategoryEntity category = getCategoryById(id);

        // Prevent deletion while subcategories still depend on it.
        if (grammarSubcategoryRepository.existsByCategory(category)) {
            throw new IllegalStateException(
                    "This category cannot be deleted because it still contains subcategories.");
        }

        Integer deletedDisplayOrder = category.getDisplayOrder();

        // Delete the category.
        grammarCategoryRepository.delete(category);

        // Shift remaining categories up to close the gap.
        List<GrammarCategoryEntity> categories = getAllCategories();

        for (GrammarCategoryEntity existing : categories) {
            if (existing.getDisplayOrder() > deletedDisplayOrder) {
                existing.setDisplayOrder(existing.getDisplayOrder() - 1);
            }
        }
    }

    // ---------- Private Helper Methods ----------

    // Validates the requested display position.
    private void validateDisplayOrder(Integer displayOrder, Integer maximumOrder) {

        if (displayOrder == null || displayOrder < 1 || displayOrder > maximumOrder) {
            throw new IllegalArgumentException(
                    "Display order must be between 1 and " + maximumOrder + ".");
        }
    }

}
