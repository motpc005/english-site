package com.english.site.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.english.site.dto.VocabularyCollocationForm;
import com.english.site.dto.VocabularySenseForm;
import com.english.site.dto.VocabularySenseSituationForm;
import com.english.site.dto.VocabularySynonymForm;
import com.english.site.dto.VocabularyWordForm;
import com.english.site.entity.VocabularyCollocationEntity;
import com.english.site.entity.VocabularySenseEntity;
import com.english.site.entity.VocabularySenseSituationEntity;
import com.english.site.entity.VocabularySynonymEntity;
import com.english.site.entity.VocabularyWordEntity;
import com.english.site.exception.VocabularyFormValidationException;
import com.english.site.service.VocabularyCollocationService;
import com.english.site.service.VocabularySenseService;
import com.english.site.service.VocabularySituationService;
import com.english.site.service.VocabularySynonymService;
import com.english.site.service.VocabularyWordService;

@Controller
public class VocabularyController {

    // ---------- Fields (Dependencies) ----------

    private final VocabularyCollocationService vocabularyCollocationService;
    private final VocabularySenseService vocabularySenseService;
    private final VocabularySynonymService vocabularySynonymService;
    private final VocabularyWordService vocabularyWordService;
    private final VocabularySituationService vocabularySituationService;

    // ---------- Constructor ----------

    public VocabularyController(
            VocabularyCollocationService vocabularyCollocationService,
            VocabularySenseService vocabularySenseService,
            VocabularySynonymService vocabularySynonymService,
            VocabularyWordService vocabularyWordService,
            VocabularySituationService vocabularySituationService) {

        this.vocabularyCollocationService = vocabularyCollocationService;
        this.vocabularySenseService = vocabularySenseService;
        this.vocabularySynonymService = vocabularySynonymService;
        this.vocabularyWordService = vocabularyWordService;
        this.vocabularySituationService = vocabularySituationService;
    }

    // ---------- Public Vocabulary Pages ----------

    @GetMapping("/vocabulary")
    public String showVocabularyPage(Model model) {

        model.addAttribute("situations",
                vocabularySituationService.getAllSituations());

        model.addAttribute("words",
                vocabularyWordService.getAllVocabulary());

        model.addAttribute("firstSense",
                vocabularySenseService.getFirstSenses());

        return "vocabulary/index";
    }

    @GetMapping("/vocabulary/words/{id}/details")
    public String showVocabularyDetails(Model model, @PathVariable Long id) {

        model.addAttribute("details",
                vocabularyWordService.getWordById(id));

        return "fragments/vocabularyDetail :: vocabularyDetail";
    }

    // ---------- Admin Vocabulary Word Management ----------

    // ----- List Words -----

    @GetMapping("/admin/vocabulary/words")
    public String adminVocabularyWords(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        int pageSize = 10;

        Page<VocabularyWordEntity> wordPage =
                vocabularyWordService.getVocabularyForAdmin(
                        keyword, page, pageSize);

        model.addAttribute("words", wordPage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", wordPage.getTotalPages());
        model.addAttribute("totalCount", wordPage.getTotalElements());

        return "admin/vocabulary/words/list";
    }

    // ----- Open New Word Form -----

    @GetMapping("/admin/vocabulary/words/new")
    public String showNewVocabularyWordForm(Model model) {

        VocabularyWordForm form = new VocabularyWordForm();

        VocabularySenseForm newSense = new VocabularySenseForm();
        newSense.setSenseOrder(1);

        form.setSenses(new ArrayList<>(List.of(newSense)));

        model.addAttribute("wordForm", form);
        model.addAttribute("wordId", null);
        addSituationOptions(model);

        return "admin/vocabulary/words/edit";
    }

    // ----- Create Word -----

    @PostMapping("/admin/vocabulary/words")
    public String createVocabularyWord(
            @ModelAttribute VocabularyWordForm form,
            Model model) {

        try {

            vocabularyWordService.createVocabularyWord(form);

            return "redirect:/admin/vocabulary/words";

        } catch (VocabularyFormValidationException e) {

            model.addAttribute("wordForm", form);
            model.addAttribute("wordId", null);
            model.addAttribute("errorMessage", e.getMessage());
            addSituationOptions(model);

            return "admin/vocabulary/words/edit";
        }
    }

    // ----- Edit Word -----

    @Transactional(readOnly = true)
    @GetMapping("/admin/vocabulary/words/{id}/edit")
    public String showVocabularyWordEdit(
            @PathVariable Long id, Model model) {

        VocabularyWordEntity word = vocabularyWordService.getWordById(id);
        VocabularyWordForm form = convertToForm(word);

        model.addAttribute("wordForm", form);
        model.addAttribute("wordId", id);
        addSituationOptions(model);

        return "admin/vocabulary/words/edit";
    }

    @PostMapping("/admin/vocabulary/words/{id}/edit")
    public String editVocabularyWord(
            @PathVariable Long id,
            @ModelAttribute VocabularyWordForm form,
            Model model) {

        try {

            vocabularyWordService.editVocabularyWord(id, form);

            return "redirect:/admin/vocabulary/words";

        } catch (VocabularyFormValidationException e) {

            model.addAttribute("wordForm", form);
            model.addAttribute("wordId", id);
            model.addAttribute("errorMessage", e.getMessage());
            addSituationOptions(model);

            return "admin/vocabulary/words/edit";
        }
    }

    // ----- Add Situation Options to Model -----

    private void addSituationOptions(Model model) {

        model.addAttribute("situations",
                vocabularySituationService.getAllSituations());
    }

    // ----- Convert Entity to Form -----

    private VocabularyWordForm convertToForm(VocabularyWordEntity word) {

        VocabularyWordForm form = new VocabularyWordForm();

        form.setHeadword(word.getHeadword());
        form.setIpa(word.getIpa());
        form.setKatakana(word.getKatakana());
        form.setIsPublished(word.getIsPublished());

        List<VocabularySenseForm> senses = new ArrayList<>();

        List<VocabularySynonymEntity> allSynonyms =
                vocabularySynonymService.getAllSynonyms();

        List<VocabularyCollocationEntity> allCollocations =
                vocabularyCollocationService.getAllCollocations();

        for (VocabularySenseEntity sense : word.getSenses()) {

            VocabularySenseForm senseForm = new VocabularySenseForm();

            senseForm.setId(sense.getId());
            senseForm.setSenseOrder(sense.getSenseOrder());
            senseForm.setPartOfSpeech(sense.getPartOfSpeech());
            senseForm.setToeicFrequency(sense.getToeicFrequency());
            senseForm.setMeaningJa(sense.getMeaningJa());
            senseForm.setDefinition(sense.getDefinition());
            senseForm.setExample(sense.getExample());
            senseForm.setExampleJa(sense.getExampleJa());
            senseForm.setIpaOverride(sense.getIpaOverride());
            senseForm.setKatakanaOverride(sense.getKatakanaOverride());
            senseForm.setUsageNote(sense.getUsageNote());

            // Load synonyms belonging to this sense.

            List<VocabularySynonymForm> synonyms = new ArrayList<>();

            for (VocabularySynonymEntity synonym : allSynonyms) {

                if (synonym.getSense().getId().equals(sense.getId())) {

                    VocabularySynonymForm synonymForm =
                            new VocabularySynonymForm();

                    synonymForm.setId(synonym.getId());
                    synonymForm.setSynonym(synonym.getSynonym());

                    synonyms.add(synonymForm);
                }
            }

            senseForm.setSynonyms(synonyms);

            // Load collocations belonging to this sense.

            List<VocabularyCollocationForm> collocations =
                    new ArrayList<>();

            for (VocabularyCollocationEntity collocation : allCollocations) {

                if (collocation.getSense().getId().equals(sense.getId())) {

                    VocabularyCollocationForm collocationForm =
                            new VocabularyCollocationForm();

                    collocationForm.setId(collocation.getId());
                    collocationForm.setCollocation(
                            collocation.getCollocation());

                    collocationForm.setKatakanaPronunciation(
                            collocation.getKatakanaPronunciation());

                    collocations.add(collocationForm);
                }
            }

            senseForm.setCollocations(collocations);

            // Load situation assignments belonging to this sense.

            List<VocabularySenseSituationForm> situations =
                    new ArrayList<>();

            for (VocabularySenseSituationEntity assignment
                    : sense.getSituationAssignments()) {

                VocabularySenseSituationForm situationForm =
                        new VocabularySenseSituationForm();

                situationForm.setId(assignment.getId());
                situationForm.setSituationId(
                        assignment.getSituation().getId());

                situations.add(situationForm);
            }

            senseForm.setSituations(situations);

            senses.add(senseForm);
        }

        if (senses.isEmpty()) {

            VocabularySenseForm newSense = new VocabularySenseForm();
            newSense.setSenseOrder(1);

            senses.add(newSense);
        }

        form.setSenses(senses);

        return form;
    }

    // ---------- Delete Sense ----------

    @PostMapping("/admin/vocabulary/words/{wordId}/senses/{senseId}/delete")
    public String deleteVocabularySense(
            @PathVariable Long wordId,
            @PathVariable Long senseId) {

        vocabularySenseService.deleteVocabularySense(wordId, senseId);

        return "redirect:/admin/vocabulary/words/" + wordId + "/edit";
    }

    // ---------- Delete Word ----------

    @PostMapping("/admin/vocabulary/words/{id}/delete")
    public String deleteVocabularyWord(@PathVariable Long id) {

        vocabularyWordService.deleteVocabularyWord(id);

        return "redirect:/admin/vocabulary/words";
    }
}
