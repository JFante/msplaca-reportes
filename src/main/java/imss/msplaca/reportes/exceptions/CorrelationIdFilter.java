package imss.msplaca.reportes.exceptions;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

	public static final String HEADER_NAME = "X-Correlacion-Id";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String correlacionId = request.getHeader(HEADER_NAME);

		if (correlacionId == null || correlacionId.isEmpty()) {
			correlacionId = "REQ-" + UUID.randomUUID();
		}
		// storage temporal por hilo
		MDC.put(HEADER_NAME, correlacionId);
		request.setAttribute(HEADER_NAME, correlacionId);

		response.setHeader(HEADER_NAME, correlacionId);

		try {

			filterChain.doFilter(request, response);

		} finally {

			MDC.remove(HEADER_NAME);
		}
	}
}
