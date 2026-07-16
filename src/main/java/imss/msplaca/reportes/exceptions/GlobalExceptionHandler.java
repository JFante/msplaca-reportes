package imss.msplaca.reportes.exceptions;

import java.time.LocalDateTime;

import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import imss.msplaca.reportes.common.response.ApiErrorResponse;
import imss.msplaca.reportes.utils.Mensajes;
import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleAllUnknowExceptions(Exception ex, HttpServletRequest request) {

		log.error("Error en INTERNAL_ERROR: ", ex);

		return this.buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "error interno del servidor",
				"SERVER_ERROR", request.getRequestURI());
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleNotFoundExceptions(NotFoundException ex, HttpServletRequest request) {
		log.error("Error en NOT_FOUND: ", ex);
		return this.buildErrorResponse(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), "RESOURCE_NOT_FOUND",
				request.getRequestURI());
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ApiErrorResponse> handleBadRequestExceptions(BadRequestException ex,
			HttpServletRequest request) {
		log.error("Error en BAD_REQUEST: ", ex);

		return this.buildErrorResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.getMessage(), "INVALID_REQUEST",
				request.getRequestURI());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handlerValidation(MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		log.error("Error en ArgumentNotValid:", exception);
		String mensaje = exception.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + ":" + err.getDefaultMessage()).findFirst().orElse("Error de validacion");
		return buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", mensaje, "INVALID_FIELDS",
				request.getRequestURI());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleDuplicate(DataIntegrityViolationException ex,
			HttpServletRequest request) {

		return buildErrorResponse(HttpStatus.BAD_REQUEST, "DUPLICATE_KEY", "El registro ya existe", "DUPLICATE_ENTRY",
				request.getRequestURI());
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiErrorResponse> handleBadCredentialsException(BadCredentialsException ex,
			HttpServletRequest request) {
		log.error("Error en NOT_FOUND: ", ex);
		return this.buildErrorResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(),
				Mensajes.MSG001.getMensaje(), request.getRequestURI());

	}

	private ResponseEntity<ApiErrorResponse> buildErrorResponse(HttpStatus status, String error, String mensaje,
			String errorCode, String path) {
		ApiErrorResponse response = ApiErrorResponse.builder().estatus(status.value()).timestamp(LocalDateTime.now())
				.error(error).mensaje(mensaje).path(path).errorCodigo(errorCode)
				.correlacionId(MDC.get("X-Correlacion-Id")).build();
		return new ResponseEntity<ApiErrorResponse>(response, status);
	}
}
