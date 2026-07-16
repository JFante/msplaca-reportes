package imss.msplaca.reportes.exceptions;


import java.io.IOException;
import java.time.LocalDateTime;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import imss.msplaca.reportes.common.response.ApiErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint{

	private final ObjectMapper objMapper;
	private static final org.slf4j.Logger log =
	        org.slf4j.LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);
	

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		  log.error("Error de autenticación", authException);

	        String correlationId =
	                (String) request.getAttribute(
	                        CorrelationIdFilter.HEADER_NAME);

	        if (correlationId == null) {
	            correlationId =
	                    MDC.get(CorrelationIdFilter.HEADER_NAME);
	        }

	        ApiErrorResponse errorResponse =
	                ApiErrorResponse.builder()
	                        .timestamp(LocalDateTime.now())
	                        .estatus(HttpStatus.UNAUTHORIZED.value())
	                        .error("UNAUTHORIZED")
	                        .mensaje("Token inválido o expirado")
	                        .path(request.getRequestURI())
	                        .errorCodigo("AUTH_401")
	                        .correlacionId(correlationId)
	                        .build();

	        response.setStatus(HttpStatus.UNAUTHORIZED.value());
	        response.setContentType("application/json");

	        objMapper.writeValue(
	                response.getOutputStream(),
	                errorResponse);
		
	}
}
