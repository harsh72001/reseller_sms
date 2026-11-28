package com.hti.exception;

/**
 * NumberFormatError.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

public class NumberFormatError extends RuntimeException{

	private static final long serialVersionUID = 4957272142082358402L;

	public NumberFormatError(String message) {
		super(message);
	}
	
	

}
