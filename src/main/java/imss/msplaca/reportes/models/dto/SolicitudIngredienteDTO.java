package imss.msplaca.reportes.models.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudIngredienteDTO {

    private Long idSolicitudIngrediente;

    private Long idIngrediente;
    private String cveIngrediente;
    private String desIngrediente;

    private String descUnidad;
    
    private Long idPresentacion;
    private String desPresentacion;
    private String letraPresentacion;

    private BigDecimal numCantidad;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate fecEntrega;

    private Long idGrupoIngrediente;
    private String desGrupoIngrediente;
    private String letraGrupoIngrediente;
   
    //va por orden
    private List<Integer> numCantidadPorDia;

}
