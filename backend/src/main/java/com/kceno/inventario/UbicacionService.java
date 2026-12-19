package com.kceno.inventario;

import com.kceno.common.ConflictoException;
import com.kceno.common.RecursoNoEncontradoException;
import com.kceno.usuario.Usuario;
import com.kceno.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UbicacionService {

    private final UbicacionRepository ubicaciones;
    private final UsuarioRepository usuarios;

    public UbicacionService(UbicacionRepository ubicaciones, UsuarioRepository usuarios) {
        this.ubicaciones = ubicaciones;
        this.usuarios = usuarios;
    }

    /** Despensa, nevera y congelador, para que un usuario nuevo pueda empezar a guardar alimentos. */
    @Transactional
    public void crearPorDefecto(Usuario usuario) {
        guardar(usuario, "Despensa", TipoUbicacion.DESPENSA);
        guardar(usuario, "Nevera", TipoUbicacion.NEVERA);
        guardar(usuario, "Congelador", TipoUbicacion.CONGELADOR);
    }

    @Transactional(readOnly = true)
    public List<UbicacionResponse> listar(Long usuarioId) {
        return ubicaciones.findByUsuarioIdOrderByIdAsc(usuarioId).stream().map(UbicacionResponse::de).toList();
    }

    @Transactional
    public UbicacionResponse crear(Long usuarioId, UbicacionRequest request) {
        String nombre = request.nombre().trim();
        if (ubicaciones.existsByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre)) {
            throw nombreRepetido(nombre);
        }
        return UbicacionResponse.de(guardar(usuarios.getReferenceById(usuarioId), nombre, request.tipo()));
    }

    @Transactional
    public UbicacionResponse actualizar(Long usuarioId, Long id, UbicacionRequest request) {
        Ubicacion ubicacion = buscar(usuarioId, id);
        String nombre = request.nombre().trim();
        if (ubicaciones.existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(usuarioId, nombre, id)) {
            throw nombreRepetido(nombre);
        }
        ubicacion.setNombre(nombre);
        ubicacion.setTipo(request.tipo());
        return UbicacionResponse.de(ubicacion);
    }

    /** Las existencias que estaban en ella se quedan sin ubicación (la clave foránea es ON DELETE SET NULL). */
    @Transactional
    public void borrar(Long usuarioId, Long id) {
        ubicaciones.delete(buscar(usuarioId, id));
    }

    Ubicacion buscar(Long usuarioId, Long id) {
        return ubicaciones.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("ninguna ubicación", id));
    }

    private Ubicacion guardar(Usuario usuario, String nombre, TipoUbicacion tipo) {
        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setUsuario(usuario);
        ubicacion.setNombre(nombre);
        ubicacion.setTipo(tipo);
        return ubicaciones.save(ubicacion);
    }

    private static ConflictoException nombreRepetido(String nombre) {
        return new ConflictoException("Ya tienes una ubicación llamada " + nombre);
    }
}
