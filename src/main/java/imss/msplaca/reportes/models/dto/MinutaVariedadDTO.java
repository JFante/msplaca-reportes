package imss.msplaca.reportes.models.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MinutaVariedadDTO {

	private Long idMinutaVariedad;
	private Long idVariedad;
	private Long idServicio;
	private LocalDate fecha;
	private Long numMinuta;

}
