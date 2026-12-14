
package ferreteria_backend.Service.impl;

import ferreteria_backend.Entity.Rol;
import ferreteria_backend.Exception.ResourceNotFoundException;
import ferreteria_backend.Repository.RolRepository;
import ferreteria_backend.Service.RolService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;

    private static final String ROL_ADMIN = "ADMIN";

    public RolServiceImpl(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    // ==========================================
    // CREAR ROL
    // ==========================================

    @Override
    public Rol crear(Rol rol) {

        if (rol.getNombre() == null
                || rol.getNombre().isBlank()) {

            throw new RuntimeException(
                    "El nombre del rol es obligatorio"
            );
        }

        String nombre = rol.getNombre().trim();

        // Impedir crear otro rol ADMIN
        if (nombre.equalsIgnoreCase(ROL_ADMIN)) {

            throw new RuntimeException(
                    "El rol ADMIN está protegido y ya existe en el sistema."
            );
        }

        if (rolRepository.existsByNombre(nombre)) {

            throw new RuntimeException(
                    "Ya existe un rol con el nombre: " + nombre
            );
        }

        rol.setNombre(nombre);

        return rolRepository.save(rol);
    }

    // ==========================================
    // OBTENER POR ID
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public Rol obtenerPorId(Long id) {

        return rolRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el rol con ID: " + id
                        )
                );
    }

    // ==========================================
    // OBTENER POR NOMBRE
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public Rol obtenerPorNombre(String nombre) {

        return rolRepository.findByNombre(nombre)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el rol: " + nombre
                        )
                );
    }

    // ==========================================
    // OBTENER TODOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<Rol> obtenerTodos() {

        return rolRepository.findAll();
    }

    // ==========================================
    // ACTUALIZAR
    // ==========================================

    @Override
    public Rol actualizar(Long id, Rol rol) {

        Rol rolExistente = obtenerPorId(id);

        // Proteger el rol ADMIN
        if (rolExistente.getNombre()
                .equalsIgnoreCase(ROL_ADMIN)) {

            throw new RuntimeException(
                    "No se puede modificar el rol ADMIN porque está protegido."
            );
        }

        if (rol.getNombre() == null
                || rol.getNombre().isBlank()) {

            throw new RuntimeException(
                    "El nombre del rol es obligatorio"
            );
        }

        String nuevoNombre = rol.getNombre().trim();

        // Impedir convertir otro rol en ADMIN
        if (nuevoNombre.equalsIgnoreCase(ROL_ADMIN)) {

            throw new RuntimeException(
                    "No se puede asignar el nombre ADMIN a otro rol."
            );
        }

        if (!rolExistente.getNombre()
                .equalsIgnoreCase(nuevoNombre)
                && rolRepository.existsByNombre(nuevoNombre)) {

            throw new RuntimeException(
                    "Ya existe un rol con el nombre: " + nuevoNombre
            );
        }

        rolExistente.setNombre(nuevoNombre);

        return rolRepository.save(rolExistente);
    }

    // ==========================================
    // ELIMINAR
    // ==========================================

    @Override
    public void eliminar(Long id) {

        Rol rol = obtenerPorId(id);

        // Proteger el rol ADMIN
        if (rol.getNombre()
                .equalsIgnoreCase(ROL_ADMIN)) {

            throw new RuntimeException(
                    "No se puede eliminar el rol ADMIN porque es necesario para administrar el sistema."
            );
        }

        // Comprobar usuarios asociados
        if (rol.getUsuarios() != null
                && !rol.getUsuarios().isEmpty()) {

            throw new RuntimeException(
                    "No se puede eliminar el rol porque tiene usuarios asociados."
            );
        }

        rolRepository.delete(rol);
    }
}
