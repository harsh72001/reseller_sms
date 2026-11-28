package com.hti.exception;

/**
 * AuthenticationExceptionFailed.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

public class AuthenticationExceptionFailed extends RuntimeException {
	private static final long serialVersionUID = 1106671598754207461L;

	public AuthenticationExceptionFailed(String message) {
		super(message);
	}
}
