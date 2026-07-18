package imss.msplaca.reportes.models.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredienteRacionDTO {


    private Long idPlatillo;
    private String desFolio;
    private String nomPlatillo;

    private Long idIngrediente;
    private String cveIngrediente;
    private String desIngrediente;
    private String letraPresentacion;
    private String columnaP;

    //va por orden de indices: A, B, Blanda, Especial, HC, NA, LIP, Sin colesisto, C, E, Total (U va en letraPresentacion)
    private List<Integer> racionesPorDieta;
    private List<BigDecimal> cantidadIngredientePorDieta;

}
