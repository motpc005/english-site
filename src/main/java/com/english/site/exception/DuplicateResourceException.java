package com.english.site.exception;

public class DuplicateResourceException extends RuntimeException {

	// ---------- Constructor ----------

	// Creates an exception with a descriptive error message.
	public DuplicateResourceException(String message) {
		super(message);
	}
}