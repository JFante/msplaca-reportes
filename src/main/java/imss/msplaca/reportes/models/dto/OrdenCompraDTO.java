package imss.msplaca.reportes.models.dto;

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
public class OrdenCompraDTO {

	private String desFolio;
	
	private String unidad;
	private String coordinacion;
	
	private String fechaInicio;
	private String fechaFin;

	private Integer numeroMinuta;
	private String fechaMinuta;
	private String descServicio;

}
