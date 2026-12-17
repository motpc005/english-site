package com.english.site.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.english.site.entity.GrammarCategoryEntity;
import com.english.site.entity.GrammarSubcategoryEntity;
import com.english.site.service.GrammarCategoryService;
import com.english.site.service.GrammarSubcategoryService;

@Controller
public class GrammarCategoryController {

	// ---------- Fields (Dependencies) ----------

	private final GrammarCategoryService grammarCategoryService;
	private final GrammarSubcategoryService grammarSubcategoryService;

	// ---------- Constructor ----------

	public GrammarCategoryController(
			GrammarCategoryService grammarCategoryService,
			GrammarSubcategoryService grammarSubcategoryService) {
		this.grammarCategoryService = grammarCategoryService;
		this.grammarSubcategoryService = grammarSubcategoryService;
	}

	// ---------- Public User Page ----------

	@GetMapping("/grammar")
	public String showGrammarPage() {
		return "user/grammar/index";
	}

	// ---------- Category Management ----------

	// Redirects to the category list.
	@GetMapping("/admin/grammar")
	public String redirectToGrammarCategories() {
		return "redirect:/admin/grammar/categories";
	}

	// Displays all categories.
	@GetMapping("/admin/grammar/categories")
	public String showGrammarCategories(Model model) {
		model.addAttribute("categories", grammarCategoryService.getAllCategories());
		return "admin/grammar/categories/list";
	}

	// Displays the create category form.
	@GetMapping("/admin/grammar/categories/create")
	public String showCreateCategoryForm() {
		return "admin/grammar/categories/create";
	}

	// Saves a new category.
	@PostMapping("/admin/grammar/categories")
	public String createGrammarCategory(
			@RequestParam String name,
			@RequestParam(required = false) String description,
			@RequestParam(required = false) Integer displayOrder) {

		grammarCategoryService.createGrammarCategory(name, description, displayOrder);
		return "redirect:/admin/grammar/categories";
	}

	// Displays the edit category form.
	@GetMapping("/admin/grammar/categories/{id}/edit")
	public String showEditCategoryForm(@PathVariable Long id, Model model) {

		GrammarCategoryEntity category = grammarCategoryService.getCategoryById(id);
		model.addAttribute("category", category);

		return "admin/grammar/categories/edit";
	}

	// Saves changes to a category.
	@PostMapping("/admin/grammar/categories/{id}/edit")
	public String editGrammarCategory(
			@PathVariable Long id,
			@RequestParam String name,
			@RequestParam(required = false) String description,
			@RequestParam(required = false) Integer displayOrder) {

		grammarCategoryService.editGrammarCategory(id, name, description, displayOrder);
		return "redirect:/admin/grammar/categories";
	}

	// Deletes a category.
	@PostMapping("/admin/grammar/categories/{id}/delete")
	public String deleteGrammarCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		try {

			grammarCategoryService.deleteGrammarCategory(id);

			redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");

		} catch (IllegalStateException e) {

			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

		}

		return "redirect:/admin/grammar/categories";
	}

	// ---------- Subcategory Management ----------

	// Displays subcategories belonging to a category.
	@GetMapping("/admin/grammar/categories/{categoryId}/subcategories")
	public String showSubcategories(@PathVariable Long categoryId, Model model) {

		GrammarCategoryEntity category = grammarCategoryService.getCategoryById(categoryId);

		model.addAttribute("category", category);
		model.addAttribute("subcategories",
				grammarSubcategoryService.getSubcategoriesByCategory(categoryId));

		return "admin/grammar/subcategories/list";
	}

	// Displays the create subcategory form.
	@GetMapping("/admin/grammar/categories/{categoryId}/subcategories/create")
	public String showCreateSubcategoryForm(@PathVariable Long categoryId, Model model) {

		GrammarCategoryEntity category = grammarCategoryService.getCategoryById(categoryId);
		model.addAttribute("category", category);

		return "admin/grammar/subcategories/create";
	}

	// Displays the edit subcategory form.
	@GetMapping("/admin/grammar/subcategories/{id}/edit")
	public String showEditSubcategoryForm(@PathVariable Long id, Model model) {

		GrammarSubcategoryEntity subcategory = grammarSubcategoryService.getSubcategoryById(id);

		model.addAttribute("subcategory", subcategory);
		model.addAttribute("category", subcategory.getCategory());

		return "admin/grammar/subcategories/edit";
	}

	// Saves a new subcategory.
	@PostMapping("/admin/grammar/categories/{categoryId}/subcategories")
	public String createSubcategory(
			@PathVariable Long categoryId,
			@RequestParam String name,
			@RequestParam(required = false) String description,
			@RequestParam(required = false) Integer displayOrder) {

		grammarSubcategoryService.createSubcategory(
				categoryId, name, description, displayOrder);

		return "redirect:/admin/grammar/categories/" + categoryId + "/subcategories";
	}

	// Saves changes to a subcategory.
	@PostMapping("/admin/grammar/subcategories/{id}/edit")
	public String editSubcategory(
			@PathVariable Long id,
			@RequestParam String name,
			@RequestParam(required = false) String description,
			@RequestParam(required = false) Integer displayOrder) {

		GrammarSubcategoryEntity subcategory = grammarSubcategoryService.getSubcategoryById(id);
		Long categoryId = subcategory.getCategory().getId();

		grammarSubcategoryService.editSubcategory(id, name, description, displayOrder);

		return "redirect:/admin/grammar/categories/" + categoryId + "/subcategories";
	}

	// Deletes a subcategory.
	@PostMapping("/admin/grammar/subcategories/{id}/delete")
	public String deleteSubcategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		Long categoryId = grammarSubcategoryService.getSubcategoryById(id).getCategory().getId();

		try {

			grammarSubcategoryService.deleteSubcategory(id);

			redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");

		} catch (IllegalStateException e) {

			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());

		}

		return "redirect:/admin/grammar/categories/" + categoryId + "/subcategories";
	}
}
