package com.english.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.english.site.entity.WordFamilyMemberEntity;

public interface WordFamilyMemberRepository extends JpaRepository<WordFamilyMemberEntity, Long> {

	@Modifying
	@Query("UPDATE WordFamilyMemberEntity member SET member.word = NULL WHERE member.word.id = :wordId")
	void clearWordReference(@Param("wordId") Long wordId);

}
