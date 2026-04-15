package model.service;

import java.util.List;
import model.domain.Vehiculo;
import model.repository.VehiculoRepository;

/**
 * CAPA SERVICE (Lógica de Negocio)
 * Actúa como intermediario entre la Vista y el Repositorio (Patrón MVC).
 * Aquí se aplican las validaciones antes de tocar la base de datos.
 */
public class VehiculoService {

    // Instancia del repositorio para ejecutar las operaciones SQL
    private VehiculoRepository repository = new VehiculoRepository();

    // Devuelve la lista completa de vehículos
    public List<Vehiculo> obtenerTodos() {
        return repository.listarTodo();
    }

    // Filtra los vehículos por coincidencia en la marca o el modelo
    public List<Vehiculo> buscarPorMarcaOModelo(String texto) {
        return repository.buscarPorMarcaOModelo(texto);
    }

    // Recupera un único vehículo mediante su ID
    public Vehiculo buscarPorId(int id) {
        return repository.buscarPorId(id);
    }

    /**
     * Guarda un vehículo nuevo.
     * Regla de negocio: La matrícula no puede estar vacía.
     */
    public void guardarVehiculo(Vehiculo v) {
        if (v.getMatricula() == null || v.getMatricula().trim().isEmpty()) {
            System.out.println("Error: La matrícula es obligatoria.");
            return; // Cortamos la ejecución para no guardar datos sucios
        }
        repository.insertar(v);
    }

    /**
     * Actualiza un vehículo existente.
     * Reglas de negocio: ID válido (>0) y matrícula obligatoria.
     */
    public void actualizarVehiculo(Vehiculo v) {
        if (v.getId() <= 0) {
            System.out.println("Error: El ID del vehículo no es válido.");
            return;
        }
        if (v.getMatricula() == null || v.getMatricula().trim().isEmpty()) {
            System.out.println("Error: La matrícula es obligatoria.");
            return;
        }
        repository.actualizar(v);
    }

    // Elimina un vehículo por su ID
    public void borrarVehiculo(int id) {
        repository.eliminar(id);
    }
}