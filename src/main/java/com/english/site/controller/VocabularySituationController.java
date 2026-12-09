
package com.english.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.entity.VocabularySituationEntity;
import com.english.site.exception.DuplicateResourceException;
import com.english.site.service.VocabularySituationService;

@Controller
public class VocabularySituationController {

	// ---------- Fields (Dependencies) ----------
	private final VocabularySituationService vocabularySituationService;

	// ---------- Constructor ----------
	public VocabularySituationController(VocabularySituationService vocabularySituationService) {
		this.vocabularySituationService = vocabularySituationService;
	}

	// ---------- Admin Category Management ----------

	// Displays all vocabulary categories and the next available display position.
	@GetMapping("/admin/vocabulary")
	public String showVocabularySituations(Model model) {
		model.addAttribute("categories", vocabularySituationService.getAllSituations());
		model.addAttribute("nextSortOrder", vocabularySituationService.getNextSortOrder());

		return "admin/vocabulary/categories/list";
	}

	// Displays the edit form for the selected category.
	@GetMapping("/admin/vocabulary/categories/{id}/edit")
	public String showEditSituationForm(@PathVariable Long id, Model model) {
		VocabularySituationEntity situation = vocabularySituationService.getSituationById(id);

		model.addAttribute("category", situation);
		model.addAttribute("categories", vocabularySituationService.getAllSituations());

		return "admin/vocabulary/categories/edit";
	}

	// ---------- Form Submissions ----------

	// Creates a new vocabulary category.
	@PostMapping("/admin/vocabulary/categories")
	public String createVocabularySituation(
			@RequestParam String code,
			@RequestParam String name,
			@RequestParam String description,
			@RequestParam Integer sortOrder,
			@RequestParam(defaultValue = "false") Boolean isPublished,
			Model model) {

		try {
			vocabularySituationService.createVocabularySituation(
					code, name, description, sortOrder, isPublished);

			return "redirect:/admin/vocabulary";

		} catch (DuplicateResourceException e) {
			model.addAttribute("errorMessage", e.getMessage());
			model.addAttribute("code", code);
			model.addAttribute("name", name);
			model.addAttribute("description", description);
			model.addAttribute("sortOrder", sortOrder);
			model.addAttribute("isPublished", isPublished);
			model.addAttribute("nextSortOrder", vocabularySituationService.getNextSortOrder());

			return "admin/vocabulary/categories/new";
		}
	}

	// Updates an existing vocabulary category.
	@PostMapping("/admin/vocabulary/categories/{id}/edit")
	public String editVocabularySituation(
			@PathVariable Long id,
			@RequestParam String code,
			@RequestParam String name,
			@RequestParam String description,
			@RequestParam Integer sortOrder,
			@RequestParam(defaultValue = "false") Boolean isPublished) {

		vocabularySituationService.editVocabularySituation(
				id, code, name, description, sortOrder, isPublished);

		return "redirect:/admin/vocabulary";
	}

	// Deletes the selected vocabulary category.
	@PostMapping("/admin/vocabulary/categories/{id}/delete")
	public String deleteVocabularySituation(@PathVariable Long id) {
		vocabularySituationService.deleteVocabularySituation(id);

		return "redirect:/admin/vocabulary";
	}

}
