package imss.msplaca.reportes.models.response;

import java.io.Serializable;

import lombok.Data;

@Data
public class AdjuntoDto implements Serializable {

	private static final long serialVersionUID = 8313109339416624461L;
	private String nombreAdjunto;
	private byte[] adjuntoBase64;
}