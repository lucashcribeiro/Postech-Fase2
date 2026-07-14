package br.com.fiap.restaurantes.infrastructure.web.exception;

import java.time.OffsetDateTime;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import br.com.fiap.restaurantes.application.exception.BusinessConflictException;
import br.com.fiap.restaurantes.application.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurantes.application.exception.SenhaObrigatoriaException;
import br.com.fiap.restaurantes.domain.exception.DomainException;
import br.com.fiap.restaurantes.application.exception.ResourceNotFoundException;
import br.com.fiap.restaurantes.infrastructure.web.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return build(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), request);
	}

	@ExceptionHandler(BusinessConflictException.class)
	public ResponseEntity<ErrorResponse> handleConflict(BusinessConflictException ex, WebRequest request) {
		return build(HttpStatus.CONFLICT, "Conflito de regra de negócio", ex.getMessage(), request);
	}

	@ExceptionHandler(CredenciaisInvalidasException.class)
	public ResponseEntity<ErrorResponse> handleCredenciaisInvalidas(CredenciaisInvalidasException ex,
			WebRequest request) {
		return build(HttpStatus.UNAUTHORIZED, "Não autenticado", ex.getMessage(), request);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		return build(HttpStatus.CONFLICT, "Conflito de integridade",
				"A operação viola uma restrição de unicidade ou referência", request);
	}

	@ExceptionHandler(DomainException.class)
	public ResponseEntity<ErrorResponse> handleDomain(DomainException ex, WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), request);
	}

	@ExceptionHandler(SenhaObrigatoriaException.class)
	public ResponseEntity<ErrorResponse> handleSenhaObrigatoria(SenhaObrigatoriaException ex, WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		String detalhe = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining("; "));
		return build(HttpStatus.BAD_REQUEST, "Validação falhou", detalhe, request);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex, WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Requisição inválida",
				"Corpo da requisição inválido ou malformado", request);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			WebRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Requisição inválida",
				"Parâmetro '" + ex.getName() + "' possui valor inválido", request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, WebRequest request) {
		log.error("Erro não tratado na requisição {}", caminho(request), ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado", request);
	}

	private ResponseEntity<ErrorResponse> build(HttpStatus status, String titulo, String detalhe, WebRequest request) {
		ErrorResponse body = new ErrorResponse(
				status.value(),
				titulo,
				detalhe,
				caminho(request),
				OffsetDateTime.now());
		return ResponseEntity.status(status).body(body);
	}

	private String caminho(WebRequest request) {
		if (request instanceof ServletWebRequest servletWebRequest) {
			return servletWebRequest.getRequest().getRequestURI();
		}
		return "";
	}
}
