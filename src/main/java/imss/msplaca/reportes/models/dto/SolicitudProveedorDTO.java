package imss.msplaca.reportes.models.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SolicitudProveedorDTO {

	private Long idSolicitudProveedor;
	private String desFolio;

	private Long idEstatus;
	private String desEstatus;

	//ver de donde se recupera
	private Long idUmf;
	private String unidad;
	private String coordinacion;
	
	private String fechaInicio;
	private String fechaFin;

	private Long idUsuarioResponsable;
	private String nomUsuarioResponsable;
	private String matriculaResponsable;
	private String rolResponsable;

	private Long idUsuarioAutorizado;
	private String nomUsuarioAutorizado;
	private String matriculaAutorizado;
	private String rolAutorizado;
	

	private String fechaRegistro;
	private String fechaEntrega;



	private List<SolicitudIngredienteDTO> ingredientesSolicitud;
	private List<SolicitudIngredienteDTO> ingredientesSolicitudReporte;
}
