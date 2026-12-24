package com.english.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.entity.PronunciationCategoryEntity;
import com.english.site.service.PronunciationCategoryService;

@Controller
public class PronunciationCategoryController {

	// ---------- Fields (Dependencies) ----------
	private final PronunciationCategoryService pronunciationCategoryService;

	// ---------- Constructor ----------
	public PronunciationCategoryController(PronunciationCategoryService pronunciationCategoryService) {
		this.pronunciationCategoryService = pronunciationCategoryService;
	}

	// ---------- Request Handlers (Method Declarations) ----------

	// ---------- Public User Page ----------
	@GetMapping("/pronunciation")
	public String showPronunciationPage() {
		return "user/pronunciation/index";
	}

	// ---------- Admin Category Management ----------
	@GetMapping("/admin/pronunciation")
	public String showPronunciationCategories(Model model) {
		model.addAttribute("categories", pronunciationCategoryService.getAllCategories());
		return "admin/pronunciation/list";
	}

	@PostMapping("/admin/pronunciation/categories")
	public String createPronunciationCategory(
			@RequestParam String nameJa,
			@RequestParam String nameEn,
			@RequestParam(required = false) String description,
			@RequestParam Integer displayOrder) {
		pronunciationCategoryService.createPronunciationCategory(nameJa, nameEn, description, displayOrder);
		return "redirect:/admin/pronunciation";
	}

	@PostMapping("/admin/pronunciation/categories/{id}/delete")
	public String deletePronunciationCategory(@PathVariable Long id) {
		pronunciationCategoryService.deletePronunciationCategory(id);
		return "redirect:/admin/pronunciation";
	}

	@PostMapping("/admin/pronunciation/categories/{id}/edit")
	public String editPronunciationCategory(
			@PathVariable Long id,
			@RequestParam String nameJa,
			@RequestParam String nameEn,
			@RequestParam(required = false) String description,
			@RequestParam Integer displayOrder) {
		pronunciationCategoryService.editPronunciationCategory(id, nameJa, nameEn, description, displayOrder);
		return "redirect:/admin/pronunciation";
	}

	@GetMapping("/admin/pronunciation/categories/{id}/edit")
	public String showEditCategoryForm(@PathVariable Long id, Model model) {
		PronunciationCategoryEntity category = pronunciationCategoryService.getCategoryById(id);
		model.addAttribute("category", category);
		return "admin/pronunciation/edit-category";
	}
}