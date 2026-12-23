package com.english.site.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.entity.GrammarCategoryEntity;
import com.english.site.entity.GrammarLessonEntity;
import com.english.site.entity.GrammarLessonRelatedEntity;
import com.english.site.entity.GrammarSubcategoryEntity;
import com.english.site.service.GrammarCategoryService;
import com.english.site.service.GrammarComparisonRowService;
import com.english.site.service.GrammarExampleService;
import com.english.site.service.GrammarLessonRelatedService;
import com.english.site.service.GrammarLessonService;
import com.english.site.service.GrammarMistakeService;
import com.english.site.service.GrammarSubcategoryService;

@Controller
public class GrammarLessonController {

	// ---------- Fields (Dependencies) ----------

	private final GrammarCategoryService grammarCategoryService;
	private final GrammarLessonService grammarLessonService;
	private final GrammarSubcategoryService grammarSubcategoryService;
	private final GrammarComparisonRowService grammarComparisonRowService;
	private final GrammarExampleService grammarExampleService;
	private final GrammarMistakeService grammarMistakeService;
	private final GrammarLessonRelatedService grammarLessonRelatedService;

	// ---------- Constructor ----------

	public GrammarLessonController(
			GrammarCategoryService grammarCategoryService,
			GrammarLessonService grammarLessonService,
			GrammarSubcategoryService grammarSubcategoryService,
			GrammarComparisonRowService grammarComparisonRowService,
			GrammarExampleService grammarExampleService,
			GrammarMistakeService grammarMistakeService,
			GrammarLessonRelatedService grammarLessonRelatedService) {

		this.grammarCategoryService = grammarCategoryService;
		this.grammarLessonService = grammarLessonService;
		this.grammarSubcategoryService = grammarSubcategoryService;
		this.grammarComparisonRowService = grammarComparisonRowService;
		this.grammarExampleService = grammarExampleService;
		this.grammarMistakeService = grammarMistakeService;
		this.grammarLessonRelatedService = grammarLessonRelatedService;
	}

	// ---------- Public Lesson Page ----------

	@GetMapping("/grammar/lessons/{id}")
	public String showGrammarLesson(@PathVariable Long id, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(id);

		// Only published lessons are available to public visitors.
		if (!Boolean.TRUE.equals(lesson.getIsPublished())) {
			return "redirect:/grammar";
		}

		// Lesson content.
		model.addAttribute("lesson", lesson);
		model.addAttribute("comparisonRows",
				grammarComparisonRowService.getComparisonRowsByLesson(id));
		model.addAttribute("examples",
				grammarExampleService.getExamplesByLesson(id));
		model.addAttribute("mistakes",
				grammarMistakeService.getMistakesByLesson(id));

		// Only display published related lessons.
		List<GrammarLessonRelatedEntity> relatedLessons = new ArrayList<>();

		for (GrammarLessonRelatedEntity related : grammarLessonRelatedService.getRelatedLessons(id)) {

			if (Boolean.TRUE.equals(related.getRelatedLesson().getIsPublished())) {
				relatedLessons.add(related);
			}
		}

		model.addAttribute("relatedLessons", relatedLessons);

		// Sidebar categories and lessons.
		List<GrammarCategoryEntity> categories = grammarCategoryService.getAllCategories();

		Map<Long, List<GrammarSubcategoryEntity>> subcategoriesByCategory = new LinkedHashMap<>();
		Map<Long, List<GrammarLessonEntity>> lessonsBySubcategory = new LinkedHashMap<>();

		for (GrammarCategoryEntity category : categories) {

			List<GrammarSubcategoryEntity> subcategories = grammarSubcategoryService
					.getSubcategoriesByCategory(category.getId());

			subcategoriesByCategory.put(category.getId(), subcategories);

			for (GrammarSubcategoryEntity subcategory : subcategories) {

				lessonsBySubcategory.put(
						subcategory.getId(),
						grammarLessonService.getPublishedLessonsBySubcategory(subcategory.getId()));
			}
		}

		model.addAttribute("categories", categories);
		model.addAttribute("subcategoriesByCategory", subcategoriesByCategory);
		model.addAttribute("lessonsBySubcategory", lessonsBySubcategory);

		return "user/grammar/lesson";
	}

	// ---------- Load Lesson Details (AJAX) ----------

	@GetMapping("/grammar/lessons/{id}/details")
	public String showGrammarLessonDetails(@PathVariable Long id, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(id);

		if (!Boolean.TRUE.equals(lesson.getIsPublished())) {
			throw new org.springframework.web.server.ResponseStatusException(
					org.springframework.http.HttpStatus.NOT_FOUND);
		}

		model.addAttribute("lesson", lesson);
		model.addAttribute("comparisonRows",
				grammarComparisonRowService.getComparisonRowsByLesson(id));
		model.addAttribute("examples",
				grammarExampleService.getExamplesByLesson(id));
		model.addAttribute("mistakes",
				grammarMistakeService.getMistakesByLesson(id));

		List<GrammarLessonRelatedEntity> relatedLessons = new ArrayList<>();

		for (GrammarLessonRelatedEntity related : grammarLessonRelatedService.getRelatedLessons(id)) {

			if (Boolean.TRUE.equals(related.getRelatedLesson().getIsPublished())) {
				relatedLessons.add(related);
			}
		}

		model.addAttribute("relatedLessons", relatedLessons);

		return "fragments/grammarLessonDetail :: grammarLessonDetail";
	}

	// ---------- Lesson Management ----------

	// Displays lessons belonging to a subcategory.
	@GetMapping("/admin/grammar/subcategories/{subcategoryId}/lessons")
	public String showLessons(@PathVariable Long subcategoryId, Model model) {

		GrammarSubcategoryEntity subcategory = grammarSubcategoryService.getSubcategoryById(subcategoryId);

		model.addAttribute("subcategory", subcategory);
		model.addAttribute("lessons",
				grammarLessonService.getLessonsBySubcategory(subcategoryId));

		return "admin/grammar/lessons/list";
	}

	// Displays the create lesson form.
	@GetMapping("/admin/grammar/subcategories/{subcategoryId}/lessons/create")
	public String showCreateLessonForm(@PathVariable Long subcategoryId, Model model) {

		GrammarSubcategoryEntity subcategory = grammarSubcategoryService.getSubcategoryById(subcategoryId);
		model.addAttribute("subcategory", subcategory);

		return "admin/grammar/lessons/create";
	}

	// Displays the edit lesson form.
	@GetMapping("/admin/grammar/lessons/{id}/edit")
	public String showEditLessonForm(@PathVariable Long id, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(id);

		model.addAttribute("lesson", lesson);
		model.addAttribute("subcategory", lesson.getSubcategory());

		return "admin/grammar/lessons/edit";
	}

	// Saves a new lesson.
	@PostMapping("/admin/grammar/subcategories/{subcategoryId}/lessons")
	public String createLesson(
			@PathVariable Long subcategoryId,
			@RequestParam String title,
			@RequestParam(required = false) String quickExplanation,
			@RequestParam(required = false) String detailedExplanation,
			@RequestParam(required = false) String usageNotes,
			@RequestParam(required = false) String toeicApplication,
			@RequestParam(required = false) Boolean isPublished,
			@RequestParam(required = false) Integer displayOrder) {

		grammarLessonService.createLesson(
				subcategoryId, title, quickExplanation, detailedExplanation,
				usageNotes, toeicApplication, isPublished, displayOrder);

		return "redirect:/admin/grammar/subcategories/" + subcategoryId + "/lessons";
	}

	// Saves changes to a lesson.
	@PostMapping("/admin/grammar/lessons/{id}/edit")
	public String editLesson(
			@PathVariable Long id,
			@RequestParam String title,
			@RequestParam(required = false) String quickExplanation,
			@RequestParam(required = false) String detailedExplanation,
			@RequestParam(required = false) String usageNotes,
			@RequestParam(required = false) String toeicApplication,
			@RequestParam(required = false) Boolean isPublished,
			@RequestParam(required = false) Integer displayOrder) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(id);
		Long subcategoryId = lesson.getSubcategory().getId();

		grammarLessonService.editLesson(
				id, title, quickExplanation, detailedExplanation,
				usageNotes, toeicApplication, isPublished, displayOrder);

		return "redirect:/admin/grammar/subcategories/" + subcategoryId + "/lessons";
	}

	// Deletes a lesson.
	@PostMapping("/admin/grammar/lessons/{id}/delete")
	public String deleteLesson(@PathVariable Long id) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(id);
		Long subcategoryId = lesson.getSubcategory().getId();

		grammarLessonService.deleteLesson(id);

		return "redirect:/admin/grammar/subcategories/" + subcategoryId + "/lessons";
	}

	// ---------- Comparison Management ----------

	// Displays comparison rows belonging to a lesson.
	@GetMapping("/admin/grammar/lessons/{lessonId}/comparisons")
	public String showComparisonRows(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);

		model.addAttribute("lesson", lesson);
		model.addAttribute("comparisonRows",
				grammarComparisonRowService.getComparisonRowsByLesson(lessonId));

		return "admin/grammar/comparisons/list";
	}

	// Displays the create comparison row form.
	@GetMapping("/admin/grammar/lessons/{lessonId}/comparisons/create")
	public String showCreateComparisonRowForm(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);
		model.addAttribute("lesson", lesson);

		return "admin/grammar/comparisons/create";
	}

	// Displays the edit comparison row form.
	@GetMapping("/admin/grammar/comparisons/{id}/edit")
	public String showEditComparisonRowForm(@PathVariable Long id, Model model) {

		var comparisonRow = grammarComparisonRowService.getComparisonRowById(id);

		model.addAttribute("comparisonRow", comparisonRow);
		model.addAttribute("lesson", comparisonRow.getLesson());

		return "admin/grammar/comparisons/edit";
	}

	// Saves a new comparison row.
	@PostMapping("/admin/grammar/lessons/{lessonId}/comparisons")
	public String createComparisonRow(
			@PathVariable Long lessonId,
			@RequestParam String leftLabel,
			@RequestParam String leftContent,
			@RequestParam String rightLabel,
			@RequestParam String rightContent,
			@RequestParam(required = false) Integer displayOrder) {

		grammarComparisonRowService.createComparisonRow(
				lessonId, leftLabel, leftContent, rightLabel, rightContent, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/comparisons";
	}

	// Saves changes to a comparison row.
	@PostMapping("/admin/grammar/comparisons/{id}/edit")
	public String editComparisonRow(
			@PathVariable Long id,
			@RequestParam String leftLabel,
			@RequestParam String leftContent,
			@RequestParam String rightLabel,
			@RequestParam String rightContent,
			@RequestParam(required = false) Integer displayOrder) {

		Long lessonId = grammarComparisonRowService.getComparisonRowById(id).getLesson().getId();

		grammarComparisonRowService.editComparisonRow(
				id, leftLabel, leftContent, rightLabel, rightContent, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/comparisons";
	}

	// Deletes a comparison row.
	@PostMapping("/admin/grammar/comparisons/{id}/delete")
	public String deleteComparisonRow(@PathVariable Long id) {

		Long lessonId = grammarComparisonRowService.getComparisonRowById(id).getLesson().getId();

		grammarComparisonRowService.deleteComparisonRow(id);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/comparisons";
	}

	// ---------- Example Management ----------

	// Displays examples belonging to a lesson.
	@GetMapping("/admin/grammar/lessons/{lessonId}/examples")
	public String showExamples(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);

		model.addAttribute("lesson", lesson);
		model.addAttribute("examples", grammarExampleService.getExamplesByLesson(lessonId));

		return "admin/grammar/examples/list";
	}

	// Displays the create example form.
	@GetMapping("/admin/grammar/lessons/{lessonId}/examples/create")
	public String showCreateExampleForm(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);
		model.addAttribute("lesson", lesson);

		return "admin/grammar/examples/create";
	}

	// Displays the edit example form.
	@GetMapping("/admin/grammar/examples/{id}/edit")
	public String showEditExampleForm(@PathVariable Long id, Model model) {

		var example = grammarExampleService.getExampleById(id);

		model.addAttribute("example", example);
		model.addAttribute("lesson", example.getLesson());

		return "admin/grammar/examples/edit";
	}

	// Saves a new example.
	@PostMapping("/admin/grammar/lessons/{lessonId}/examples")
	public String createExample(
			@PathVariable Long lessonId,
			@RequestParam String sentence,
			@RequestParam(required = false) String sentenceJa,
			@RequestParam(required = false) String explanation,
			@RequestParam(required = false) Integer displayOrder) {

		grammarExampleService.createExample(
				lessonId, sentence, sentenceJa, explanation, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/examples";
	}

	// Saves changes to an example.
	@PostMapping("/admin/grammar/examples/{id}/edit")
	public String editExample(
			@PathVariable Long id,
			@RequestParam String sentence,
			@RequestParam(required = false) String sentenceJa,
			@RequestParam(required = false) String explanation,
			@RequestParam(required = false) Integer displayOrder) {

		Long lessonId = grammarExampleService.getExampleById(id).getLesson().getId();

		grammarExampleService.editExample(id, sentence, sentenceJa, explanation, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/examples";
	}

	// Deletes an example.
	@PostMapping("/admin/grammar/examples/{id}/delete")
	public String deleteExample(@PathVariable Long id) {

		Long lessonId = grammarExampleService.getExampleById(id).getLesson().getId();

		grammarExampleService.deleteExample(id);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/examples";
	}

	// ---------- Mistake Management ----------

	// Displays common mistakes belonging to a lesson.
	@GetMapping("/admin/grammar/lessons/{lessonId}/mistakes")
	public String showMistakes(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);

		model.addAttribute("lesson", lesson);
		model.addAttribute("mistakes", grammarMistakeService.getMistakesByLesson(lessonId));

		return "admin/grammar/mistakes/list";
	}

	// Displays the create mistake form.
	@GetMapping("/admin/grammar/lessons/{lessonId}/mistakes/create")
	public String showCreateMistakeForm(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);
		model.addAttribute("lesson", lesson);

		return "admin/grammar/mistakes/create";
	}

	// Displays the edit mistake form.
	@GetMapping("/admin/grammar/mistakes/{id}/edit")
	public String showEditMistakeForm(@PathVariable Long id, Model model) {

		var mistake = grammarMistakeService.getMistakeById(id);

		model.addAttribute("mistake", mistake);
		model.addAttribute("lesson", mistake.getLesson());

		return "admin/grammar/mistakes/edit";
	}

	// Saves a new common mistake.
	@PostMapping("/admin/grammar/lessons/{lessonId}/mistakes")
	public String createMistake(
			@PathVariable Long lessonId,
			@RequestParam String incorrectText,
			@RequestParam String correctText,
			@RequestParam(required = false) String explanation,
			@RequestParam(required = false) Integer displayOrder) {

		grammarMistakeService.createMistake(
				lessonId, incorrectText, correctText, explanation, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/mistakes";
	}

	// Saves changes to a common mistake.
	@PostMapping("/admin/grammar/mistakes/{id}/edit")
	public String editMistake(
			@PathVariable Long id,
			@RequestParam String incorrectText,
			@RequestParam String correctText,
			@RequestParam(required = false) String explanation,
			@RequestParam(required = false) Integer displayOrder) {

		Long lessonId = grammarMistakeService.getMistakeById(id).getLesson().getId();

		grammarMistakeService.editMistake(
				id, incorrectText, correctText, explanation, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/mistakes";
	}

	// Deletes a common mistake.
	@PostMapping("/admin/grammar/mistakes/{id}/delete")
	public String deleteMistake(@PathVariable Long id) {

		Long lessonId = grammarMistakeService.getMistakeById(id).getLesson().getId();

		grammarMistakeService.deleteMistake(id);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/mistakes";
	}

	// ---------- Related Lesson Management ----------

	// Displays related lessons belonging to a lesson.
	@GetMapping("/admin/grammar/lessons/{lessonId}/related")
	public String showRelatedLessons(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);

		model.addAttribute("lesson", lesson);
		model.addAttribute("relatedLessons",
				grammarLessonRelatedService.getRelatedLessons(lessonId));

		return "admin/grammar/related/list";
	}

	// Displays the create related lesson form.
	@GetMapping("/admin/grammar/lessons/{lessonId}/related/create")
	public String showCreateRelatedLessonForm(@PathVariable Long lessonId, Model model) {

		GrammarLessonEntity lesson = grammarLessonService.getLessonById(lessonId);

		model.addAttribute("lesson", lesson);
		model.addAttribute("availableLessons", grammarLessonService.getAllLessons());

		return "admin/grammar/related/create";
	}

	// Displays the edit related lesson form.
	@GetMapping("/admin/grammar/related/{id}/edit")
	public String showEditRelatedLessonForm(@PathVariable Long id, Model model) {

		var related = grammarLessonRelatedService.getRelatedLessonById(id);

		model.addAttribute("related", related);
		model.addAttribute("lesson", related.getLesson());
		model.addAttribute("availableLessons", grammarLessonService.getAllLessons());

		return "admin/grammar/related/edit";
	}

	// Saves a new related lesson.
	@PostMapping("/admin/grammar/lessons/{lessonId}/related")
	public String createRelatedLesson(
			@PathVariable Long lessonId,
			@RequestParam Long relatedLessonId,
			@RequestParam(required = false) Integer displayOrder) {

		grammarLessonRelatedService.createRelatedLesson(
				lessonId, relatedLessonId, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/related";
	}

	// Saves changes to a related lesson.
	@PostMapping("/admin/grammar/related/{id}/edit")
	public String editRelatedLesson(
			@PathVariable Long id,
			@RequestParam Long relatedLessonId,
			@RequestParam(required = false) Integer displayOrder) {

		Long lessonId = grammarLessonRelatedService.getRelatedLessonById(id).getLesson().getId();

		grammarLessonRelatedService.editRelatedLesson(id, relatedLessonId, displayOrder);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/related";
	}

	// Deletes a related lesson.
	@PostMapping("/admin/grammar/related/{id}/delete")
	public String deleteRelatedLesson(@PathVariable Long id) {

		Long lessonId = grammarLessonRelatedService.getRelatedLessonById(id).getLesson().getId();

		grammarLessonRelatedService.deleteRelatedLesson(id);

		return "redirect:/admin/grammar/lessons/" + lessonId + "/related";
	}
}
