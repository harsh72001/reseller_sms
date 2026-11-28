package com.hti.exception;

/**
 * InvalidFormatException.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

public class InvalidFormatException extends Exception {
	public InvalidFormatException() {
		super();
	}

	public InvalidFormatException(int message) {
		super(String.valueOf(message));
	}

	public InvalidFormatException(String message, Exception e) {
		super(message, e);
	}
}
