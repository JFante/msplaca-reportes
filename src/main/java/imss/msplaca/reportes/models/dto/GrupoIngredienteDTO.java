package imss.msplaca.reportes.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrupoIngredienteDTO {

	private Long idGrupoIngrediente;
	private String desGrupoIngrediente;
	private String cveGrupo;
	// Unidad
	private String letraGrupoIngrediente;
	
	private String letraUnidadGrupoIngrediente;
	// presentacion
	private String letraPresentacionGrupoIngrediente;
	private String presentacionGrupo;
	

}
