package imss.msplaca.reportes.common.response;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiErrorResponse {
	private LocalDateTime timestamp;
	private int estatus;
	private String error;
	private String mensaje;
	private String path;
	private String errorCodigo;
	private String correlacionId;
}
