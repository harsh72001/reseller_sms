package com.hti.exception;

/**
 * EntryNotFoundException.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

public class EntryNotFoundException extends Exception {
	public EntryNotFoundException() {
		super("EntryNotFoundException");
	}

	public EntryNotFoundException(String message) {
		super(message);
	}
}
