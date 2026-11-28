package com.hti.exception;

/**
 * ApplicationExceptionHandler.java
 *
 * This class is part of the SMPP Common Service.
 *
 * @author VINOD YOGI
 * @designation Senior Team Lead
 * @contact rajguruv737@gmail.com | +91 6263815568
 * @since 2026-01-22
 * @version 1.0
 */

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Global exception handler for the Spring application. Catches various
 * exceptions and provides appropriate responses.
 */

@RestControllerAdvice
public class ApplicationExceptionHandler {
	/**
	 * Handles UnauthorizedException, returns a response with status UNAUTHORIZED.
	 */

//	@Value("${sentry.environment}")
//	private String sentryEnvironment;
//
//	@Value("${sentry.release}")
//	private String sentryRelease;
//
//	@Value("${sentry.server-name}")
//	private String sentryServerName;

	private ResponseEntity<ExceptionResponse> buildErrorResponse(Exception ex, HttpStatus status,
			HttpServletRequest request, String errorCode) {
		LocalDateTime current = LocalDateTime.now();
		ExceptionResponse response = new ExceptionResponse(ex.getMessage(), toUtc(current), status.value(),
				status.getReasonPhrase(), request.getRequestURI(), errorCode);
		// Capture exception details in Sentry
//		captureErrorInSentry(ex, request, status, errorCode);
		return new ResponseEntity<>(response, status);
	}

	/**
	 * Same envelope as above, but for framework exceptions where we supply a custom
	 * message (no Sentry: these are 4xx).
	 */
	private ResponseEntity<ExceptionResponse> buildErrorResponse(String message, HttpStatus status,
			HttpServletRequest request, String errorCode) {
		ExceptionResponse response = new ExceptionResponse(message, toUtc(LocalDateTime.now()), status.value(),
				status.getReasonPhrase(), request.getRequestURI(), errorCode);
		return new ResponseEntity<>(response, status);
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<ExceptionResponse> handleUnauthorizedException(UnauthorizedException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.UNAUTHORIZED, request, "UNAUTHORIZED");
	}

	@ExceptionHandler(AccountExpiredException.class)
	public ResponseEntity<ExceptionResponse> handleAccountExpired(AccountExpiredException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.FORBIDDEN, request, "ACCOUNT_EXPIRED");
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ExceptionResponse> handleBadRequestException(BadRequestException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.BAD_REQUEST, request, "BAD_REQUEST");
	}

	/**
	 * Handles NotFoundException, returns a response with status NOT_FOUND.
	 */
	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ExceptionResponse> handleNotFoundException(NotFoundException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.NOT_FOUND, request, "NOT_FOUND");
	}

	@ExceptionHandler(InvalidOtpException.class)
	public ResponseEntity<ExceptionResponse> handleInvalidOtpException(InvalidOtpException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.GONE, request, "INVALID_OTP");
	}

	/**
	 * Handles AuthenticationExceptionFailed (bad credentials / unknown user).
	 * Returns 401 UNAUTHORIZED — a failed login is a client auth problem, not an
	 * upstream gateway failure. Returning 502 here made every wrong password look
	 * like a backend outage to the api-gateway/ingress (risking circuit-breaking).
	 */

	@ExceptionHandler(AuthenticationExceptionFailed.class)
	public ResponseEntity<ExceptionResponse> handleAuthenticationExceptionFailed(
			AuthenticationExceptionFailed exception, HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.UNAUTHORIZED, request, "AUTHENTICATION_FAILED");
	}

	/**
	 * Handles TooManyRequestsException (login-limit / OTP lockout). Returns 429.
	 */
	@ExceptionHandler(TooManyRequestsException.class)
	public ResponseEntity<ExceptionResponse> handleTooManyRequests(TooManyRequestsException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.TOO_MANY_REQUESTS, request, "TOO_MANY_REQUESTS");
	}

	/**
	 * Handles ConflictException (e.g. a single-session user already has an active
	 * session). Returns 409.
	 */
	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ExceptionResponse> handleConflict(ConflictException exception, HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.CONFLICT, request, "CONFLICT");
	}

	/**
	 * Handles InternalServerException, returns a response with status
	 * INTERNAL_SERVER_ERROR.
	 */

	@ExceptionHandler(InternalServerException.class)
	public ResponseEntity<ExceptionResponse> handleInternalServerException(InternalServerException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.INTERNAL_SERVER_ERROR, request, "INTERNAL_SERVER_ERROR");
	}

	@ExceptionHandler(PasswordExpiredException.class)
	public ResponseEntity<ExceptionResponse> handlePasswordExpiredException(PasswordExpiredException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.LOCKED, request, "PASSWORD_EXPIRED");
	}

	/**
	 * Handles InsufficientBalanceException, returns a response with status
	 * BAD_REQUEST.
	 */

	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<ExceptionResponse> handleInsufficientBalanceException(InsufficientBalanceException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.BAD_REQUEST, request, "INSUFFICIENT_BALANCE");
	}

	/**
	 * Handles ScheduledTimeException, returns a response with status BAD_REQUEST.
	 */

	@ExceptionHandler(ScheduledTimeException.class)
	public ResponseEntity<ExceptionResponse> handleScheduledTimeException(ScheduledTimeException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.BAD_REQUEST, request, "SCHEDULED_TIME_ERROR");
	}

	/**
	 * Handles validation errors for method arguments, returns a map of field
	 * errors.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ExceptionResponse> handleInvalidArgument(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage()).reduce((a, b) -> a + "; " + b)
				.orElse("Validation failed");
		return buildErrorResponse(message, HttpStatus.BAD_REQUEST, request, "VALIDATION_ERROR");
	}

	/**
	 * Handles AccessDataException, returns a response with status BAD_GATEWAY.
	 */

	@ExceptionHandler(AccessDataException.class)
	public ResponseEntity<ExceptionResponse> handleAccessDataException(AccessDataException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.BAD_GATEWAY, request, "ACCESS_DATA_ERROR");
	}

	/**
	 * Handles JSON processing errors, returns a response with status
	 * INTERNAL_SERVER_ERROR.
	 */

	@ExceptionHandler(JsonProcessingError.class)
	public ResponseEntity<ExceptionResponse> handleJsonProcessingError(JsonProcessingError exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.INTERNAL_SERVER_ERROR, request, "JSON_PROCESSING_ERROR");
	}

	/**
	 * Handles workbook-related exceptions, returns a response with status
	 * INTERNAL_SERVER_ERROR.
	 */

	@ExceptionHandler(WorkBookException.class)
	public ResponseEntity<ExceptionResponse> handleWorkBookException(WorkBookException exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.INTERNAL_SERVER_ERROR, request, "WORK_BOOK_ERROR");
	}

	@ExceptionHandler(NumberFormatError.class)
	public ResponseEntity<ExceptionResponse> handleNumberFormatException(NumberFormatError exception,
			HttpServletRequest request) {
		return buildErrorResponse(exception, HttpStatus.BAD_REQUEST, request, "NUMBER_FORMAT_ERROR");
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ExceptionResponse> handleMaxSizeException(MaxUploadSizeExceededException ex,
			HttpServletRequest request) {
		return buildErrorResponse("Uploaded file exceeds the maximum allowed size.", HttpStatus.PAYLOAD_TOO_LARGE,
				request, "PAYLOAD_TOO_LARGE");
	}

	/** A required request header (e.g. username / ipAddress) was not sent. */
	@ExceptionHandler(MissingRequestHeaderException.class)
	public ResponseEntity<ExceptionResponse> handleMissingHeader(MissingRequestHeaderException ex,
			HttpServletRequest request) {
		return buildErrorResponse("Required header '" + ex.getHeaderName() + "' is missing.", HttpStatus.BAD_REQUEST,
				request, "MISSING_HEADER");
	}

	/** A required query/form parameter was not sent. */
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ExceptionResponse> handleMissingParam(MissingServletRequestParameterException ex,
			HttpServletRequest request) {
		return buildErrorResponse("Required parameter '" + ex.getParameterName() + "' is missing.",
				HttpStatus.BAD_REQUEST, request, "MISSING_PARAMETER");
	}

	/**
	 * A parameter could not be converted to its target type (unknown enum value,
	 * non-numeric id, etc.).
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ExceptionResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			HttpServletRequest request) {
		String expected = ex.getRequiredType() != null ? " (expected " + ex.getRequiredType().getSimpleName() + ")"
				: "";
		return buildErrorResponse(
				"Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'" + expected + ".",
				HttpStatus.BAD_REQUEST, request, "TYPE_MISMATCH");
	}

	/** Malformed / unparseable JSON request body. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ExceptionResponse> handleUnreadable(HttpMessageNotReadableException ex,
			HttpServletRequest request) {
		return buildErrorResponse("Malformed request body: the JSON could not be parsed.", HttpStatus.BAD_REQUEST,
				request, "MALFORMED_BODY");
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ExceptionResponse> handleIllegalArgument(IllegalArgumentException ex,
			HttpServletRequest req) {
		return build(ex.getMessage() == null ? "Invalid request parameter" : ex.getMessage(), req, "INVALID_ARGUMENT");
	}

	private ResponseEntity<ExceptionResponse> build(String message, HttpServletRequest req, String errorCode) {
		ExceptionResponse resp = new ExceptionResponse(null, null, 0, null, null, null);
		resp.setTimestamp(LocalDateTime.now());
		resp.setStatus(HttpStatus.BAD_REQUEST.value());
		resp.setError(HttpStatus.BAD_REQUEST.getReasonPhrase());
		resp.setMessage(message);
		resp.setRequestUri(req == null ? null : req.getRequestURI());
		resp.setErrorCode(errorCode);
		return ResponseEntity.badRequest().body(resp);
	}

	/**
	 * Converts the current local time to UTC.
	 */
	private LocalDateTime toUtc(LocalDateTime current) {
		return current.atOffset(ZoneOffset.UTC).toLocalDateTime();
	}
}
