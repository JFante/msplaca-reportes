package imss.msplaca.reportes.models.dto;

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
public class IngredienteDTO {


    private Long idIngrediente;
    private String cveIngrediente;
    private String desIngrediente;
    // dummy, ajustar query despues
    private String unidadIngrediente;
    
    private Long idPresentacion;
    private String desPresentacion;
    private String letraPresentacion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate fecEntrega;

    private Long idGrupoIngrediente;
    private String desGrupoIngrediente;
    private String presentacionGrupo;
    private String letraGrupoIngrediente;
    // dummy, ajustar query despues
    private String letraUnidadGrupoIngrediente;

    //va por orden
    private List<Integer> numCantidadPorDia;

}
