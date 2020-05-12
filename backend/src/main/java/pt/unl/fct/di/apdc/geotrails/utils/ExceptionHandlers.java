package pt.unl.fct.di.apdc.geotrails.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependencyException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ForbiddenException;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.exceptions.LockedException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptableException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequiredException;

@ControllerAdvice
public class ExceptionHandlers extends ResponseEntityExceptionHandler {

	@SuppressWarnings("unused")
	private static class Error {
		private String msg, clazz, path, now;
		private int status;

		private Error(Exception ex, String path, HttpStatus status) {
			this.msg = ex.getMessage();
			this.clazz = ex.getClass().getSimpleName();
			this.path = path;
			this.status = status.value();
			this.now = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(LocalDateTime.now());
		}
	}
	
	@ExceptionHandler(ExpiredJwtException.class)
	public ResponseEntity<Object> handleExpiredJwtException(ExpiredJwtException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
	}
	
	@ExceptionHandler(UpdateRequiredException.class)
	public ResponseEntity<Object> handleUpdateRequiredException(UpdateRequiredException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.UPGRADE_REQUIRED, request);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
	}

	@ExceptionHandler(SignatureException.class)
	public ResponseEntity<Object> handleSignatureException(SignatureException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.PRECONDITION_FAILED, request);
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Object> handleBadRequestException(BadRequestException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<Object> handleConflictException(ConflictException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.CONFLICT, request);
	}

	@ExceptionHandler(FailedDependencyException.class)
	public ResponseEntity<Object> handleFailedDependencyException(FailedDependencyException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.FAILED_DEPENDENCY, request);
	}

	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<Object> handleForbiddenException(ForbiddenException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
	}

	@ExceptionHandler(InternalServerException.class)
	public ResponseEntity<Object> handleInternalServerException(InternalServerException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
	}

	@ExceptionHandler(LockedException.class)
	public ResponseEntity<Object> handleLockedException(LockedException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.LOCKED, request);
	}

	@ExceptionHandler(NotAcceptableException.class)
	public ResponseEntity<Object> handleNotAcceptableException(NotAcceptableException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.NOT_ACCEPTABLE, request);
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<Object> handleNotFoundException(NotFoundException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<Object> handleUnauthorizedException(UnauthorizedException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
	}

	// override spring's default ones

	@Override
	protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException ex,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		return handleException(ex, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		return handleException(ex, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleMissingPathVariable(MissingPathVariableException ex, HttpHeaders headers,
			HttpStatus status, WebRequest request) {
		return handleException(ex, headers, HttpStatus.BAD_REQUEST, request);
	}

	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
			HttpStatus status, WebRequest request) {
		return handleException(ex, headers, status, request);
	}

	protected ResponseEntity<Object> handleException(Exception ex, HttpHeaders headers, HttpStatus status,
			WebRequest request) {
		logger.error(ex.getMessage(), ex);
		String uri = ((ServletWebRequest) request).getRequest().getRequestURI().toString();
		return new ResponseEntity<Object>(new Error(ex, uri, status), headers, status);
	}
}