
package ferreteria_backend.Service.impl;

import ferreteria_backend.Entity.Categoria;
import ferreteria_backend.Exception.ResourceNotFoundException;
import ferreteria_backend.Repository.CategoriaRepository;
import ferreteria_backend.Repository.ProductoRepository;
import ferreteria_backend.Service.CategoriaService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaServiceImpl(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository
    ) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    // ==========================================
    // CREAR CATEGORÍA
    // ==========================================

    @Override
    public Categoria crear(Categoria categoria) {

        if (categoriaRepository.existsByNombreIgnoreCase(
                categoria.getNombre()
        )) {
            throw new RuntimeException(
                    "Ya existe una categoría con el nombre: "
                            + categoria.getNombre()
            );
        }

        categoria.setActivo(true);

        return categoriaRepository.save(categoria);
    }

    // ==========================================
    // OBTENER POR ID
    // ==========================================

    @Override
    public Categoria obtenerPorId(Long id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró la categoría con ID: " + id
                        )
                );
    }

    // ==========================================
    // OBTENER TODAS
    // ==========================================

    @Override
    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    // ==========================================
    // OBTENER ACTIVAS
    // ==========================================

    @Override
    public List<Categoria> obtenerActivas() {
        return categoriaRepository.findByActivoTrue();
    }

    // ==========================================
    // ACTUALIZAR
    // ==========================================

    @Override
    public Categoria actualizar(Long id, Categoria categoria) {

        Categoria existente = obtenerPorId(id);

        if (!existente.getNombre().equalsIgnoreCase(categoria.getNombre())
                && categoriaRepository.existsByNombreIgnoreCase(
                categoria.getNombre()
        )) {

            throw new RuntimeException(
                    "Ya existe una categoría con el nombre: "
                            + categoria.getNombre()
            );
        }

        existente.setNombre(categoria.getNombre());
        existente.setDescripcion(categoria.getDescripcion());

        if (categoria.getActivo() != null) {
            existente.setActivo(categoria.getActivo());
        }

        return categoriaRepository.save(existente);
    }

    // ==========================================
    // ELIMINAR DEFINITIVAMENTE
    // ==========================================

    @Override
    @Transactional
    public void eliminar(Long id) {

        Categoria categoria = obtenerPorId(id);

        // Comprobar si existen productos asociados.
        boolean tieneProductos =
                productoRepository.existeProductoPorCategoria(id);

        if (tieneProductos) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar la categoría \""
                            + categoria.getNombre()
                            + "\" porque tiene productos asociados. "
                            + "Reasigna esos productos a otra categoría "
                            + "antes de eliminarla."
            );
        }

        // Eliminar definitivamente si no tiene productos.
        categoriaRepository.delete(categoria);
    }
}
