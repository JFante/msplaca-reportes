package imss.msplaca.reportes.models.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteDto {

    private Long idReporte;
    private Long idUmf;
    private Long idServicio;
    private Long idTipoReporte;
    private Long idPeriodo;
    private String desFolio;
    private String cveGrupo;
    private Long numConsecutivo;
    private Integer numAnio;
    private LocalDateTime fecGeneracion;
    private LocalDate fecMinuta;
    private String fechaInicio;
    private String fechaFin;

    private Boolean indActivo;
    private Long idUsuarioAlta;
    private LocalDateTime stpAltaRegistro;
    
}
