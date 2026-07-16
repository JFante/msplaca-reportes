package imss.msplaca.reportes.filters;

import java.io.IOException;
import java.util.ArrayList;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import imss.msplaca.reportes.security.UsuarioClaims;
import imss.msplaca.reportes.services.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String header = request.getHeader("Authorization");

		if (header == null || !header.startsWith("Bearer ")) {

			filterChain.doFilter(request, response);
			return;
		}

		String token = header.substring(7);

		try {

			 if (!jwtService.isTokenValid(token)) {

				 throw new AuthenticationCredentialsNotFoundException(
		                    "Token inválido o expirado");
		        }

		        Claims claims = jwtService.extractClaims(token);

		        UsuarioClaims jwtUser = UsuarioClaims.builder()
		                .idUsuario(claims.get("idUsuario", Long.class))
		                .idRol(claims.get("idRol", Long.class))
		                .rol(claims.get("rol", String.class))
		                .matricula(claims.get("matricula", String.class))
		                .nombreCompleto(claims.get("nombreCompleto", String.class))
		                .ooad(claims.get("ooad", String.class))
		                .unidad(claims.get("unidad", String.class))
		                .claveUnidad(claims.get("claveUnidad", String.class))
		                .idOoad(claims.get("idOoad", Long.class))
		                .idUnidad(claims.get("idUnidad", Long.class))
		                .build();

		        UsernamePasswordAuthenticationToken authentication =
		                new UsernamePasswordAuthenticationToken(
		                        jwtUser,
		                        null,
		                        new ArrayList<>());

		        SecurityContextHolder.getContext()
		                .setAuthentication(authentication);
		} catch (Exception ex) {

			 SecurityContextHolder.clearContext();

	            throw new AuthenticationCredentialsNotFoundException(
	                    "Token inválido o expirado",
	                    ex);
			
		}

		filterChain.doFilter(request, response);
	}
}
