package imss.msplaca.reportes.models.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request principal para generar la Orden de Compra IMSS.
 * 
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdenReporteRequest {

	private Long idReporte;

	private Long idOoad;
	private Long idUnidad;
	private Long idServicio;

	private Integer numAnio;
	private Long idPeriodo;
	private String fecha;
	
	private Integer idFormato;

	private String fechaInicio;
	private String fechaFin;

}
