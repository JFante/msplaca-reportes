package imss.msplaca.reportes.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.response.AnioResponse;
import imss.msplaca.reportes.models.response.CatalogoResponse;
import imss.msplaca.reportes.models.response.PeriodoAnioResponse;

@Mapper
public interface CatalogoMapper {

	@Select("""
			SELECT id_servicio AS value, cve_servicio AS clave, descripcion_servicio AS label
			FROM catalogo.servicio
			WHERE id_servicio = #{idServicio}
			""")
	CatalogoResponse buscarServicioPorId(@Param("idServicio") Long idServicio);

	@Select("""
			SELECT id_umf AS value, cve_umf AS clave, descripcion_umf AS label
			FROM catalogo.umf
			WHERE id_umf = #{idUmf}
			""")
	CatalogoResponse buscarUmfPorId(@Param("idUmf") Long idUmf);

	@Select("""
			SELECT ppd.id_anio_planeacion AS idPeriodo, ppd.descripcion_anio AS numPeriodo
			FROM catalogo.anio_planeacion ppd
			WHERE ppd.ind_activo = TRUE
			ORDER BY ppd.descripcion_anio ASC
			    """)
	List<AnioResponse> consultarAnios();

	@Select("""
		SELECT
	pd.id_periodo_planeacion AS idPeriodo,
	ppp.num_periodo::text AS periodo
	FROM planeacion.periodo_dia pd
	JOIN catalogo.periodo_planeacion ppp
	ON ppp.id_periodo_planeacion = pd.id_periodo_planeacion
	WHERE pd.id_anio_planeacion = #{idPeriodo}
	GROUP BY pd.id_periodo_planeacion, ppp.num_periodo
	ORDER BY ppp.num_periodo
			    """)
	List<PeriodoAnioResponse> consultarFechasPeriodo(@Param("idPeriodo")Long idPeriodo);


}
