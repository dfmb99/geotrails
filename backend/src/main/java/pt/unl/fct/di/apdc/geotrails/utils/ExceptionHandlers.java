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
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Forbidden403Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.ImATeapot418Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Locked423Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequired426Exception;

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
	
	@ExceptionHandler(UpdateRequired426Exception.class)
	public ResponseEntity<Object> handleUpdateRequiredException(UpdateRequired426Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.UPGRADE_REQUIRED, request);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
	}

	@ExceptionHandler(SignatureException.class)
	public ResponseEntity<Object> handleSignatureException(SignatureException ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
	}
	
	@ExceptionHandler(ImATeapot418Exception.class)
	public ResponseEntity<Object> handleTeapotException(ImATeapot418Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.I_AM_A_TEAPOT, request);
	}

	@ExceptionHandler(BadRequest400Exception.class)
	public ResponseEntity<Object> handleBadRequestException(BadRequest400Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
	}

	@ExceptionHandler(Conflict409Exception.class)
	public ResponseEntity<Object> handleConflictException(Conflict409Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.CONFLICT, request);
	}

	@ExceptionHandler(FailedDependency424Exception.class)
	public ResponseEntity<Object> handleFailedDependencyException(FailedDependency424Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.FAILED_DEPENDENCY, request);
	}

	@ExceptionHandler(Forbidden403Exception.class)
	public ResponseEntity<Object> handleForbiddenException(Forbidden403Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
	}

	@ExceptionHandler(InternalServer500Exception.class)
	public ResponseEntity<Object> handleInternalServerException(InternalServer500Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
	}

	@ExceptionHandler(Locked423Exception.class)
	public ResponseEntity<Object> handleLockedException(Locked423Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.LOCKED, request);
	}

	@ExceptionHandler(NotAcceptable406Exception.class)
	public ResponseEntity<Object> handleNotAcceptableException(NotAcceptable406Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.NOT_ACCEPTABLE, request);
	}

	@ExceptionHandler(NotFound404Exception.class)
	public ResponseEntity<Object> handleNotFoundException(NotFound404Exception ex, WebRequest request) {
		return handleException(ex, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
	}

	@ExceptionHandler(Unauthorized401Exception.class)
	public ResponseEntity<Object> handleUnauthorizedException(Unauthorized401Exception ex, WebRequest request) {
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