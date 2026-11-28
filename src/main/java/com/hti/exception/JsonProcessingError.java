package com.hti.exception;

/**
 * JsonProcessingError.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

public class JsonProcessingError extends RuntimeException{

	private static final long serialVersionUID = 1366540769699142818L;

	public JsonProcessingError(String message) {
		super(message);
	}
	
	

}
