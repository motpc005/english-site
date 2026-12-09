package com.english.site.exception;

public class VocabularyFormValidationException extends RuntimeException {

	// ---------- Constructor ----------

	// Creates an exception for vocabulary form validation errors.
	public VocabularyFormValidationException(String message) {
		super(message);
	}

}