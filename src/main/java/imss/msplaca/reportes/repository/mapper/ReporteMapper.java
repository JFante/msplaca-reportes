package imss.msplaca.reportes.repository.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.dto.ReporteDto;

@Mapper
public interface ReporteMapper {

    @Insert("""
            INSERT INTO reporte.reporte (
                id_umf, id_servicio, id_tipo_reporte, id_periodo, folio,
                num_consecutivo, num_anio, fecha_minuta, stp_generacion, ind_activo,
                cve_usuario_alta, stp_alta
            )
            VALUES (
                #{r.idUmf}, #{r.idServicio}, #{r.idTipoReporte}, #{r.idPeriodo}, #{r.desFolio},
                #{r.numConsecutivo}, #{r.numAnio}, #{r.fecMinuta}, NOW(), #{r.indActivo},
                #{r.idUsuarioAlta}, NOW()
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "r.idReporte", keyColumn = "id_reporte")
    int insert(@Param("r") ReporteDto reporte);

    @Select("""
            SELECT COALESCE(MAX(num_consecutivo), 0) + 1
            FROM reporte.reporte
            WHERE id_tipo_reporte = #{idTipoReporte}
            AND SUBSTRING(folio, 16, 2) = #{anioActual}
            """)
    Long obtenerSiguienteConsecutivo(@Param("idTipoReporte") Long idTipoReporte, @Param("anioActual") String anioActual);

}
