package imss.msplaca.reportes.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import imss.msplaca.reportes.models.dto.SolicitudIngredienteDTO;
import imss.msplaca.reportes.models.dto.SolicitudProveedorDTO;

@Mapper
public interface SolicitudProveedorMapper {



    @Select("""
            SELECT sp.id_solicitud_proveedor AS idSolicitudProveedor,
            
                   sp.folio AS desFolio,
                   
                   sp.id_umf AS idUmf,
                   umf.descripcion_umf AS unidad,
                   
                   sp.id_usuario_responsable AS idUsuarioResponsable,
    			   CONCAT(u.nombre, ' ', u.apellido_paterno, ' ', u.apellido_materno) AS nomUsuarioResponsable,
                   u.cve_matricula AS matriculaResponsable,
                   r.descripcion_rol AS rolResponsable,
                   sp.id_usuario_autorizado AS idUsuarioAutorizado,
                   CONCAT(ua.nombre, ' ', ua.apellido_paterno, ' ', ua.apellido_materno) AS nomUsuarioAutorizado,
                   ua.cve_matricula AS matriculaAutorizado,
                   ra.descripcion_rol AS rolAutorizado,

                   sp.id_proveedor AS idProveedor,

			       TO_CHAR(sp.fecha_solicitud, 'DD/MM/YYYY') AS fechaRegistro,
			       TO_CHAR(sp.fecha_entrega, 'DD/MM/YYYY') AS fechaEntrega,
                   sp.stp_solicitud_aprobada AS fecSolicitudAprobada,
                   COALESCE(sp.stp_modifica, sp.stp_alta) AS ultimaActualizacion

            FROM solicitud.solicitud_proveedor sp


            LEFT JOIN seguridad.usuario u ON sp.id_usuario_responsable = u.id_usuario
            LEFT JOIN seguridad.rol r ON u.id_rol = r.id_rol
            LEFT JOIN seguridad.usuario ua ON sp.id_usuario_autorizado = ua.id_usuario
            LEFT JOIN seguridad.rol ra ON ua.id_rol = ra.id_rol
            LEFT JOIN catalogo.umf umf ON sp.id_umf = umf.id_umf
            WHERE sp.id_solicitud_proveedor = #{idSolicitudProveedor}
            
            """)
    SolicitudProveedorDTO buscarSolicitudDetallePorId(@Param("idSolicitudProveedor") Long idSolicitudProveedor);
    
    


    @Select("""
            SELECT si.id_solicitud_ingrediente AS "idSolicitudIngrediente",
                   si.id_ingrediente AS "idIngrediente",
                   i.cve_ingrediente AS "cveIngrediente",
                   UPPER(i.descripcion_ingrediente) AS "desIngrediente",
                   si.id_presentacion AS "idPresentacion",
                   UPPER(p.descripcion_presentacion) AS "desPresentacion",
                   -- UPPER(COALESCE(um.descripcion_unidad, pi.descripcion_unidad)) AS "descUnidad",
                   UPPER(um.descripcion_unidad) AS "descUnidad",
                   UPPER(SUBSTRING(p.descripcion_presentacion FROM 1 FOR 1)) AS "letraPresentacion",
                   si.num_cantidad AS "numCantidad",
                   si.fecha_entrega AS "fecEntrega",
                   gi.id_grupo_ingrediente AS "idGrupoIngrediente",
                   UPPER(gi.descripcion_grupo) AS "desGrupoIngrediente",
                   UPPER(SUBSTRING(gi.descripcion_grupo FROM 1 FOR 1)) AS "letraGrupoIngrediente"
                   
                   
            FROM solicitud.solicitud_ingrediente si
            LEFT JOIN catalogo.ingrediente i ON i.id_ingrediente = si.id_ingrediente
            LEFT JOIN catalogo.presentacion_ingrediente p ON p.id_presentacion = si.id_presentacion
            LEFT JOIN LATERAL (
                SELECT ip.id_grupo_ingrediente,
    			ip.descripcion_unidad
                FROM receta.ingrediente_presentacion ip
                WHERE ip.id_ingrediente = si.id_ingrediente
                  AND ip.ind_activo = TRUE
                ORDER BY (ip.id_presentacion = si.id_presentacion) DESC, ip.id_ingrediente_presentacion
                LIMIT 1
            ) pi ON TRUE
            LEFT JOIN catalogo.grupo_ingrediente gi ON gi.id_grupo_ingrediente = pi.id_grupo_ingrediente
            LEFT JOIN catalogo.unidad_medida um ON um.id_unidad_medida = si.id_unidad_medida
            WHERE si.id_solicitud_proveedor = #{idSolicitudProveedor}

        ORDER BY gi.descripcion_grupo,
    			  i.descripcion_ingrediente
            """)
    List<SolicitudIngredienteDTO> obtenerIngredientesPorSolicitud(@Param("idSolicitudProveedor") Long idSolicitudProveedor);
    

}
