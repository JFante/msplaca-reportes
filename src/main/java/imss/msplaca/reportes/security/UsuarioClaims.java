package imss.msplaca.reportes.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioClaims {
	private String nombreCompleto;
	private String unidad;
	private String claveUnidad;
	private Long idUnidad;
	private String ooad;
	private Long idOoad;
	private String matricula;
	private String rol;
	private Long idUsuario;
	private Long idRol;

}
