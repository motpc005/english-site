package com.english.site.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.english.site.entity.GrammarExampleEntity;
import com.english.site.entity.GrammarLessonEntity;
import com.english.site.repository.GrammarExampleRepository;
import com.english.site.repository.GrammarLessonRepository;

@Service
public class GrammarExampleService {

    private final GrammarExampleRepository grammarExampleRepository;
    private final GrammarLessonRepository grammarLessonRepository;

    public GrammarExampleService(
            GrammarExampleRepository grammarExampleRepository,
            GrammarLessonRepository grammarLessonRepository) {
        this.grammarExampleRepository = grammarExampleRepository;
        this.grammarLessonRepository = grammarLessonRepository;
    }

    // ---------- Create ----------

    // Creates an example under the selected lesson.
    @Transactional
    public GrammarExampleEntity createExample(
            Long lessonId,
            String sentence,
            String sentenceJa,
            String explanation,
            Integer displayOrder) {

        GrammarLessonEntity lesson = getLessonById(lessonId);

        List<GrammarExampleEntity> examples =
                grammarExampleRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

        if (displayOrder == null) {
            displayOrder = examples.size() + 1;
        }

        validateDisplayOrder(displayOrder, examples.size() + 1);

        for (GrammarExampleEntity example : examples) {
            if (example.getDisplayOrder() >= displayOrder) {
                example.setDisplayOrder(example.getDisplayOrder() + 1);
            }
        }

        GrammarExampleEntity example = new GrammarExampleEntity(
                lesson,
                displayOrder,
                sentence,
                sentenceJa,
                explanation);

        return grammarExampleRepository.save(example);
    }

    // ---------- Read ----------

    // Retrieves all examples belonging to a lesson.
    public List<GrammarExampleEntity> getExamplesByLesson(Long lessonId) {
        GrammarLessonEntity lesson = getLessonById(lessonId);

        return grammarExampleRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);
    }

    // Retrieves one example by ID.
    public GrammarExampleEntity getExampleById(Long id) {
        return grammarExampleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Example not found."));
    }

    // ---------- Update ----------

    // Updates an example and adjusts its display order.
    @Transactional
    public GrammarExampleEntity editExample(
            Long id,
            String sentence,
            String sentenceJa,
            String explanation,
            Integer displayOrder) {

        GrammarExampleEntity example = getExampleById(id);
        GrammarLessonEntity lesson = example.getLesson();

        List<GrammarExampleEntity> examples =
                grammarExampleRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

        if (displayOrder == null) {
            displayOrder = example.getDisplayOrder();
        }

        validateDisplayOrder(displayOrder, examples.size());

        int oldDisplayOrder = example.getDisplayOrder();

        if (displayOrder < oldDisplayOrder) {
            for (GrammarExampleEntity other : examples) {
                if (!other.getId().equals(id)
                        && other.getDisplayOrder() >= displayOrder
                        && other.getDisplayOrder() < oldDisplayOrder) {
                    other.setDisplayOrder(other.getDisplayOrder() + 1);
                }
            }
        } else if (displayOrder > oldDisplayOrder) {
            for (GrammarExampleEntity other : examples) {
                if (!other.getId().equals(id)
                        && other.getDisplayOrder() > oldDisplayOrder
                        && other.getDisplayOrder() <= displayOrder) {
                    other.setDisplayOrder(other.getDisplayOrder() - 1);
                }
            }
        }

        example.setSentence(sentence);
        example.setSentenceJa(sentenceJa);
        example.setExplanation(explanation);
        example.setDisplayOrder(displayOrder);

        return grammarExampleRepository.save(example);
    }

    // ---------- Delete ----------

    // Deletes an example and adjusts the remaining display order.
    @Transactional
    public void deleteExample(Long id) {
        GrammarExampleEntity example = getExampleById(id);
        GrammarLessonEntity lesson = example.getLesson();

        int deletedDisplayOrder = example.getDisplayOrder();

        grammarExampleRepository.delete(example);

        List<GrammarExampleEntity> examples =
                grammarExampleRepository.findByLessonOrderByDisplayOrderAscIdAsc(lesson);

        for (GrammarExampleEntity other : examples) {
            if (other.getDisplayOrder() > deletedDisplayOrder) {
                other.setDisplayOrder(other.getDisplayOrder() - 1);
            }
        }
    }

    // ---------- Private Helper Methods ----------

    // Retrieves a lesson by ID.
    private GrammarLessonEntity getLessonById(Long lessonId) {
        return grammarLessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found."));
    }

    // Checks whether the display order is within the allowed range.
    private void validateDisplayOrder(Integer displayOrder, int maximum) {
        if (displayOrder < 1 || displayOrder > maximum) {
            throw new IllegalArgumentException(
                    "Display order must be between 1 and " + maximum + ".");
        }
    }
}
