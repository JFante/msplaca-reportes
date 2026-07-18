package imss.msplaca.reportes.models.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IngredienteRacionRowDTO {

	private String columna1;
	private String columna4;
	private String columna2;
	private String columnaP;

	private String a;
	private String b;
	private String blanda;
	private String especial;
	private String hc;
	private String na;
	private String lip;
	private String sinColesisto;
	private String c;
	private String e;
	private String total;

	public boolean esPlatillo() {
		return columna1 != null && !columna1.isBlank();
	}

	public boolean esIngrediente() {
		return !esPlatillo();
	}
}
