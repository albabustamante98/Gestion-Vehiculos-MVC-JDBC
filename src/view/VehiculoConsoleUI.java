package view;

import java.util.List;
import java.util.Scanner;
import model.domain.Vehiculo;
import model.service.VehiculoService;

/**
 * VISTA DE CONSOLA
 * ----------------
 * Gestiona la interacción con el usuario a través de la terminal.
 * Delega todas las operaciones de datos al VehiculoService (MVC).
 */
public class VehiculoConsoleUI {
    
    // Conexión con la capa de negocio (Service)
    private VehiculoService service = new VehiculoService();
    // Escáner para leer lo que escribe el usuario por teclado
    private Scanner sc = new Scanner(System.in);

    // Método auxiliar para imprimir cabeceras limpias y no repetir código
    private void pintarTitulo(String texto) {
        System.out.println("\n========================================");
        System.out.println("   " + texto.toUpperCase());
        System.out.println("========================================");
    }

    public void iniciar() {
        int opcion = -1;
        // Bucle do-while para mantener el menú abierto hasta pulsar 0
        do {
            pintarTitulo("Menú Principal");
            System.out.println(" 1. Añadir vehículo");
            System.out.println(" 2. Ver todos los vehículos");
            System.out.println(" 3. Modificar vehículo");
            System.out.println(" 4. Eliminar vehículo");
            System.out.println(" 0. Salir");
            System.out.print("\n> Elige una opción: ");
            
            // Try-catch para evitar que el programa reviente si el usuario mete una letra
            try {
                opcion = sc.nextInt();
                sc.nextLine(); // Importante: limpiar el intro (buffer) del Scanner
            } catch (Exception e) {
                System.out.println("\n [!] Error: Introduce un número válido.");
                sc.nextLine(); // Limpiamos la letra errónea para que no haga bucle infinito
                continue; // Vuelve a mostrar el menú
            }

            // Llamamos al método correspondiente según la opción
            switch (opcion) {
                case 1: añadir(); break;
                case 2: listar(); break;
                case 3: modificar(); break;
                case 4: eliminar(); break;
                case 0: System.out.println("\nCerrando la consola... ¡Hasta pronto!"); break;
                default: System.out.println("\n [!] Opción no válida.");
            }
        } while (opcion != 0);
    }

    private void añadir() {
        pintarTitulo("Nuevo Vehículo");
        
        System.out.print(" Marca: "); String marca = sc.nextLine();
        System.out.print(" Modelo: "); String modelo = sc.nextLine();
        System.out.print(" Matrícula: "); String matri = sc.nextLine();
        System.out.print(" Consumo (ej. 5,4): "); double consu = sc.nextDouble();
        sc.nextLine(); // Limpiar buffer tras leer el double

        // Creamos el objeto (ID 0 porque lo auto-asigna la Base de Datos) y lo guardamos
        Vehiculo v = new Vehiculo(0, marca, modelo, matri, consu);
        service.guardarVehiculo(v);
    }

    private void listar() {
        pintarTitulo("Listado de Vehículos");
        List<Vehiculo> lista = service.obtenerTodos();

        if (lista.isEmpty()) {
            System.out.println("\n [!] La base de datos está vacía.");
        } else {
            // Cabecera de la tabla usando printf para alinear columnas 
            System.out.printf("\n %-4s | %-12s | %-12s | %-10s | %-8s\n", "ID", "MARCA", "MODELO", "MATRICULA", "CONSUMO");
            System.out.println(" -----------------------------------------------------------------");
            
            for (Vehiculo v : lista) {
                // %-12s reserva 12 espacios para el texto. %-8.2f formatea el double a 2 decimales.
                System.out.printf(" %-4d | %-12s | %-12s | %-10s | %-8.2f L/100\n", 
                    v.getId(), v.getMarca(), v.getModelo(), v.getMatricula(), v.getConsumoHomologado());
            }
        }
        System.out.println(" -----------------------------------------------------------------");
    }

    private void modificar() {
        pintarTitulo("Modificar Vehículo");
        
        System.out.print("\n> Introduce el ID del vehículo a modificar: ");
        int id = sc.nextInt();
        sc.nextLine(); 
        
        System.out.println("--- Introduce los nuevos datos ---");
        System.out.print(" Nueva Marca: "); String marca = sc.nextLine();
        System.out.print(" Nuevo Modelo: "); String modelo = sc.nextLine();
        System.out.print(" Nueva Matrícula: "); String matri = sc.nextLine();
        System.out.print(" Nuevo Consumo (ej. 5,4): "); double consu = sc.nextDouble();
        sc.nextLine(); 

        // Creamos el vehículo manteniendo el ID original pero con los datos nuevos
        Vehiculo v = new Vehiculo(id, marca, modelo, matri, consu);
        service.actualizarVehiculo(v);
        
        System.out.println("\n [v] Orden de actualización enviada.");
    }

    private void eliminar() {
        pintarTitulo("Borrar Vehículo");
        
        System.out.print("\n> Introduce el ID del vehículo a eliminar: ");
        int id = sc.nextInt();
        sc.nextLine();
        
        service.borrarVehiculo(id);
    }
}