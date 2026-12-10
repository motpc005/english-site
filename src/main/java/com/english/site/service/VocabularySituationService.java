package com.english.site.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.VocabularySituationEntity;
import com.english.site.exception.DuplicateResourceException;
import com.english.site.repository.VocabularySenseSituationRepository;
import com.english.site.repository.VocabularySituationRepository;

@Service
public class VocabularySituationService {

	// ---------- Fields (Dependencies) ----------
	private final VocabularySituationRepository vocabularySituationRepository;
	private final VocabularySenseSituationRepository vocabularySenseSituationRepository;

	// ---------- Constructor ----------
	public VocabularySituationService(VocabularySituationRepository vocabularySituationRepository,
			VocabularySenseSituationRepository vocabularySenseSituationRepository) {

		this.vocabularySituationRepository = vocabularySituationRepository;
		this.vocabularySenseSituationRepository = vocabularySenseSituationRepository;
	}

	// ---------- Create ----------

	// Creates a new category and assigns its display position.
	@Transactional
	public VocabularySituationEntity createVocabularySituation(
			String code, String name, String description,
			Integer sortOrder, Boolean isPublished) {

		//Check whether the category name or code is already in use.
		validateUniqueCategoryDetails(code, name, null);

		//Validate the requested display position.
		validateSortOrder(sortOrder);

		// Format the category name using Title Case.
		String formattedName = formatCategoryName(name);

		// Shift existing categories down to make room for the new category.
		List<VocabularySituationEntity> situations = getAllSituations();

		for (int i = situations.size() - 1; i >= 0; i--) {

			VocabularySituationEntity existing = situations.get(i);

			if (existing.getSortOrder() >= sortOrder) {
				existing.setSortOrder(existing.getSortOrder() + 1);
			}
		}

		// Create and save the new category at the requested position.
		VocabularySituationEntity situation = new VocabularySituationEntity(
				code, formattedName, description, sortOrder, isPublished);

		return vocabularySituationRepository.save(situation);

	}

	// ---------- Read ----------

	// Retrieves all categories in display order.
	public List<VocabularySituationEntity> getAllSituations() {
		return vocabularySituationRepository.findAllByOrderBySortOrderAscIdAsc();
	}

	// Searches categories by name or code with pagination.
	public Page<VocabularySituationEntity> searchSituations(String adminSearch, int page) {

		Pageable pageable = PageRequest.of(page, 10);

		return vocabularySituationRepository
				.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderBySortOrderAscIdAsc(
						adminSearch, adminSearch, pageable);
	}

	// Retrieves a page of categories in display order.
	public Page<VocabularySituationEntity> getAllSituations(int page) {

		Pageable pageable = PageRequest.of(page, 10);

		return vocabularySituationRepository.findAllByOrderBySortOrderAscIdAsc(pageable);
	}

	// Retrieves a category using its database ID.
	public VocabularySituationEntity getSituationById(Long id) {
		return vocabularySituationRepository.findById(id)
				.orElseThrow();
	}

	// Calculates the next available display position.
	public Integer getNextSortOrder() {
		VocabularySituationEntity lastSituation = vocabularySituationRepository.findTopByOrderBySortOrderDesc();

		return lastSituation == null ? 1 : lastSituation.getSortOrder() + 1;
	}

	// ---------- Update ----------

	// Updates an existing category's information and display position.
	@Transactional
	public VocabularySituationEntity editVocabularySituation(
			Long id, String code, String name, String description,
			Integer sortOrder, Boolean isPublished) {

		// Retrieve the category being edited.
		VocabularySituationEntity situation = vocabularySituationRepository.findById(id)
				.orElseThrow();

		//Check whether the category name or code is already in use.
		validateUniqueCategoryDetails(code, name, id);

		// Retrieve all categories to determine the valid position range.
		List<VocabularySituationEntity> situations = getAllSituations();

		// Editing an existing category must not create an additional position.
		if (sortOrder == null || sortOrder < 1 || sortOrder > situations.size()) {
			throw new IllegalArgumentException(
					"Display order must be between 1 and " + situations.size() + ".");
		}

		Integer currentSortOrder = situation.getSortOrder();

		// Move other categories up when this category moves to an earlier position.
		if (sortOrder < currentSortOrder) {
			for (VocabularySituationEntity existing : situations) {
				if (!existing.getId().equals(id)
						&& existing.getSortOrder() >= sortOrder
						&& existing.getSortOrder() < currentSortOrder) {
					existing.setSortOrder(existing.getSortOrder() + 1);
				}
			}
		}

		// Move other categories down when this category moves to a later position.
		else if (sortOrder > currentSortOrder) {
			for (VocabularySituationEntity existing : situations) {
				if (!existing.getId().equals(id)
						&& existing.getSortOrder() > currentSortOrder
						&& existing.getSortOrder() <= sortOrder) {
					existing.setSortOrder(existing.getSortOrder() - 1);
				}
			}
		}

		// Update the category's information and display position.
		situation.setCode(code);
		situation.setName(formatCategoryName(name));
		situation.setDescription(description);
		situation.setSortOrder(sortOrder);
		situation.setIsPublished(isPublished);

		return vocabularySituationRepository.save(situation);
	}

	// ---------- Delete ----------

	// Deletes a category and will later close the gap in display positions.
	@Transactional
	public void deleteVocabularySituation(Long id) {

		// Retrieve the category before deleting it.
		VocabularySituationEntity situation = vocabularySituationRepository.findById(id)
				.orElseThrow();

		Integer deletedSortOrder = situation.getSortOrder();

		//Delete assignments connected to this category.
		vocabularySenseSituationRepository.deleteBySituation_Id(id);

		// Delete the category.
		vocabularySituationRepository.delete(situation);

		// Shift remaining categories up to close the gap.
		List<VocabularySituationEntity> situations = getAllSituations();

		for (VocabularySituationEntity existing : situations) {
			if (existing.getSortOrder() > deletedSortOrder) {
				existing.setSortOrder(existing.getSortOrder() - 1);
			}
		}
	}

	// ---------- Private Helper Methods (Reusable Methods) ----------

	// Validates the requested display position.
	private void validateSortOrder(Integer sortOrder) {
		Integer nextSortOrder = getNextSortOrder();

		if (sortOrder == null || sortOrder < 1 || sortOrder > nextSortOrder) {
			throw new IllegalArgumentException(
					"Display order must be between 1 and " + nextSortOrder + ".");
		}
	}

	// Formats category names using Title Case.
	private String formatCategoryName(String name) {

		String[] words = name.trim().toLowerCase().split("\\s+");

		StringBuilder formattedName = new StringBuilder();

		for (String word : words) {

			if (formattedName.length() > 0) {
				formattedName.append(" ");
			}

			formattedName.append(Character.toUpperCase(word.charAt(0)));
			formattedName.append(word.substring(1));

		}

		return formattedName.toString();

	}

	// Checks whether the category name or code is already in use.
	private void validateUniqueCategoryDetails(String code, String name, Long id) {

		String normalizedCode = code.trim().toLowerCase();
		String normalizedName = formatCategoryName(name);

		List<VocabularySituationEntity> situations = getAllSituations();

		for (VocabularySituationEntity existing : situations) {

			// Skip the current category when editing.
			if (id != null && existing.getId().equals(id)) {
				continue;
			}

			// Check for duplicate category names.
			if (formatCategoryName(existing.getName()).equalsIgnoreCase(normalizedName)) {
				throw new DuplicateResourceException(
						"The category name '" + normalizedName + "' is already in use.");
			}

			// Check for duplicate category codes.
			if (existing.getCode().trim().equalsIgnoreCase(normalizedCode)) {
				throw new DuplicateResourceException(
						"The category code '" + normalizedCode + "' is already in use.");
			}
		}
	}

}
