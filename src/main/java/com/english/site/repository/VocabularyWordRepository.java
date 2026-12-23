
package com.english.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.english.site.entity.ToeicFrequency;
import com.english.site.entity.VocabularyWordEntity;

// Provides database operations for vocabulary words.
public interface VocabularyWordRepository extends JpaRepository<VocabularyWordEntity, Long> {

	// Finds published words with their senses, sorted alphabetically.
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findByIsPublishedTrueOrderByHeadwordAsc();

	// Finds all published words alphabetically, with pagination.
	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findByIsPublishedTrueOrderByHeadwordAsc(Pageable pageable);

	// Finds all words with their senses, sorted alphabetically.
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findAllByOrderByHeadwordAsc();

	// Finds a word by ID with its senses.
	@EntityGraph(attributePaths = "senses")
	Optional<VocabularyWordEntity> findWithSensesById(Long id);

	// Finds all words with their senses, sorted alphabetically, using pagination.
	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findAllByOrderByHeadwordAsc(Pageable pageable);

	// Searches words by headword, ignoring case, with pagination.
	@EntityGraph(attributePaths = "senses")
	Page<VocabularyWordEntity> findByHeadwordContainingIgnoreCaseOrderByHeadwordAsc(
			String headword, Pageable pageable);

	// Finds published words assigned to a specific situation, with pagination.
	@EntityGraph(attributePaths = "senses")
	@Query("""
			SELECT DISTINCT word
			FROM VocabularyWordEntity word
			JOIN word.senses sense
			JOIN sense.situationAssignments assignment
			WHERE word.isPublished = true
			AND assignment.situation.id = :situationId
			ORDER BY word.headword ASC
			""")
	Page<VocabularyWordEntity> findPublishedBySituationId(
			@Param("situationId") Long situationId,
			Pageable pageable);

	// Finds IDs of published words using optional keyword, situation and frequency filters.
	@Query(value = """
			SELECT word.id
			FROM VocabularyWordEntity word
			WHERE word.isPublished = true
			AND (
				:keyword IS NULL
				OR LOWER(word.headword) LIKE LOWER(CONCAT('%', :keyword, '%'))
				OR EXISTS (
					SELECT sense
					FROM VocabularySenseEntity sense
					WHERE sense.word = word
					AND LOWER(sense.meaningJa) LIKE LOWER(CONCAT('%', :keyword, '%'))
				)
			)
			AND (
				:situationId IS NULL
				OR EXISTS (
					SELECT assignment
					FROM VocabularySenseSituationEntity assignment
					WHERE assignment.sense.word = word
					AND assignment.situation.id = :situationId
				)
			)
			AND (
				:frequency IS NULL
				OR EXISTS (
					SELECT sense
					FROM VocabularySenseEntity sense
					WHERE sense.word = word
					AND sense.senseOrder = 1
					AND sense.toeicFrequency = :frequency
				)
			)
			ORDER BY word.headword ASC
			""", countQuery = """
			SELECT COUNT(word)
			FROM VocabularyWordEntity word
			WHERE word.isPublished = true
			AND (
				:keyword IS NULL
				OR LOWER(word.headword) LIKE LOWER(CONCAT('%', :keyword, '%'))
				OR EXISTS (
					SELECT sense
					FROM VocabularySenseEntity sense
					WHERE sense.word = word
					AND LOWER(sense.meaningJa) LIKE LOWER(CONCAT('%', :keyword, '%'))
				)
			)
			AND (
				:situationId IS NULL
				OR EXISTS (
					SELECT assignment
					FROM VocabularySenseSituationEntity assignment
					WHERE assignment.sense.word = word
					AND assignment.situation.id = :situationId
				)
			)
			AND (
				:frequency IS NULL
				OR EXISTS (
					SELECT sense
					FROM VocabularySenseEntity sense
					WHERE sense.word = word
					AND sense.senseOrder = 1
					AND sense.toeicFrequency = :frequency
				)
			)
			""")
	Page<Long> findPublishedVocabularyIds(
			@Param("keyword") String keyword,
			@Param("situationId") Long situationId,
			@Param("frequency") ToeicFrequency frequency,
			Pageable pageable);

	// Finds vocabulary words with their senses using a list of IDs.
	@EntityGraph(attributePaths = "senses")
	List<VocabularyWordEntity> findWithSensesByIdIn(List<Long> ids);

}
