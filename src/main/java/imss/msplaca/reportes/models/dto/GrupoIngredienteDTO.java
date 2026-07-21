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
	// Unidad
	private String letraGrupoIngrediente;
	// dummy, ajustar query despues
	private String letraUnidadGrupoIngrediente;
	// presentacion
	private String presentacionGrupo;
	

}
