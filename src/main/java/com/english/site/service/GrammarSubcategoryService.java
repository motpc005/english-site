package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarCategoryEntity;
import com.english.site.entity.GrammarSubcategoryEntity;
import com.english.site.repository.GrammarCategoryRepository;
import com.english.site.repository.GrammarLessonRepository;
import com.english.site.repository.GrammarSubcategoryRepository;

@Service
public class GrammarSubcategoryService {

	private final GrammarSubcategoryRepository grammarSubcategoryRepository;
	private final GrammarCategoryRepository grammarCategoryRepository;
	private final GrammarLessonRepository grammarLessonRepository;

	public GrammarSubcategoryService(
			GrammarSubcategoryRepository grammarSubcategoryRepository,
			GrammarCategoryRepository grammarCategoryRepository,
			GrammarLessonRepository grammarLessonRepository) {
		this.grammarSubcategoryRepository = grammarSubcategoryRepository;
		this.grammarCategoryRepository = grammarCategoryRepository;
		this.grammarLessonRepository = grammarLessonRepository;
	}

	// ---------- Create ----------

	// Creates a subcategory under the selected category.
	@Transactional
	public GrammarSubcategoryEntity createSubcategory(
			Long categoryId, String name, String description, Integer displayOrder) {

		GrammarCategoryEntity category = getCategoryById(categoryId);

		List<GrammarSubcategoryEntity> subcategories = grammarSubcategoryRepository
				.findByCategoryOrderByDisplayOrderAscIdAsc(category);

		if (displayOrder == null) {
			displayOrder = subcategories.size() + 1;
		}

		validateDisplayOrder(displayOrder, subcategories.size() + 1);

		for (GrammarSubcategoryEntity subcategory : subcategories) {
			if (subcategory.getDisplayOrder() >= displayOrder) {
				subcategory.setDisplayOrder(subcategory.getDisplayOrder() + 1);
			}
		}

		GrammarSubcategoryEntity subcategory = new GrammarSubcategoryEntity(
				category,
				name.trim(),
				description,
				displayOrder);

		return grammarSubcategoryRepository.save(subcategory);
	}

	// ---------- Read ----------

	// Retrieves all subcategories belonging to a category.
	public List<GrammarSubcategoryEntity> getSubcategoriesByCategory(Long categoryId) {
		GrammarCategoryEntity category = getCategoryById(categoryId);

		return grammarSubcategoryRepository.findByCategoryOrderByDisplayOrderAscIdAsc(category);
	}

	// Retrieves one subcategory by ID.
	public GrammarSubcategoryEntity getSubcategoryById(Long id) {

		return grammarSubcategoryRepository.findWithCategoryById(id)

				.orElseThrow(() -> new IllegalArgumentException("Subcategory not found."));
	}

	// ---------- Update ----------

	// Updates a subcategory and adjusts its display order.
	@Transactional
	public GrammarSubcategoryEntity editSubcategory(
			Long id, String name, String description, Integer displayOrder) {

		GrammarSubcategoryEntity subcategory = getSubcategoryById(id);
		GrammarCategoryEntity category = subcategory.getCategory();

		List<GrammarSubcategoryEntity> subcategories = grammarSubcategoryRepository
				.findByCategoryOrderByDisplayOrderAscIdAsc(category);

		if (displayOrder == null) {
			displayOrder = subcategory.getDisplayOrder();
		}

		validateDisplayOrder(displayOrder, subcategories.size());

		int oldDisplayOrder = subcategory.getDisplayOrder();

		if (displayOrder < oldDisplayOrder) {
			for (GrammarSubcategoryEntity other : subcategories) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() >= displayOrder
						&& other.getDisplayOrder() < oldDisplayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() + 1);
				}
			}
		} else if (displayOrder > oldDisplayOrder) {
			for (GrammarSubcategoryEntity other : subcategories) {
				if (!other.getId().equals(id)
						&& other.getDisplayOrder() > oldDisplayOrder
						&& other.getDisplayOrder() <= displayOrder) {
					other.setDisplayOrder(other.getDisplayOrder() - 1);
				}
			}
		}

		subcategory.setName(name.trim());
		subcategory.setDescription(description);
		subcategory.setDisplayOrder(displayOrder);

		return grammarSubcategoryRepository.save(subcategory);
	}

	// ---------- Delete ----------

	// Deletes a subcategory if it does not contain any lessons.
	@Transactional
	public void deleteSubcategory(Long id) {
		GrammarSubcategoryEntity subcategory = getSubcategoryById(id);
		GrammarCategoryEntity category = subcategory.getCategory();

		if (grammarLessonRepository.existsBySubcategory(subcategory)) {
			throw new IllegalStateException(
					"This subcategory cannot be deleted because it still contains lessons.");
		}

		int deletedDisplayOrder = subcategory.getDisplayOrder();

		grammarSubcategoryRepository.delete(subcategory);

		List<GrammarSubcategoryEntity> subcategories = grammarSubcategoryRepository
				.findByCategoryOrderByDisplayOrderAscIdAsc(category);

		for (GrammarSubcategoryEntity other : subcategories) {
			if (other.getDisplayOrder() > deletedDisplayOrder) {
				other.setDisplayOrder(other.getDisplayOrder() - 1);
			}
		}
	}

	// ---------- Private Helper Methods ----------

	// Retrieves a category by ID.
	private GrammarCategoryEntity getCategoryById(Long categoryId) {
		return grammarCategoryRepository.findById(categoryId)
				.orElseThrow(() -> new IllegalArgumentException("Category not found."));
	}

	// Checks whether the display order is within the allowed range.
	private void validateDisplayOrder(Integer displayOrder, int maximum) {
		if (displayOrder < 1 || displayOrder > maximum) {
			throw new IllegalArgumentException(
					"Display order must be between 1 and " + maximum + ".");
		}
	}
}
