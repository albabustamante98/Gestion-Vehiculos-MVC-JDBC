package model.domain;

/**
 * Esta clase es el "Modelo". Representa un vehículo en nuestro programa
 * y coincide con las columnas de nuestra tabla en MySQL.
 */
public class Vehiculo {

    // 1. Atributos: Los datos que el ejercicio nos pide guardar 
    private int id;
    private String marca;
    private String modelo;
    private String matricula;
    private double consumoHomologado;

    // 2. Constructor Vacío:
    // Sirve para crear un objeto "vacío" y luego ir llenándolo poco a poco.
    public Vehiculo() {
    }

    // 3. Constructor con todo:
    // Sirve para crear el objeto con todos los datos de golpe (muy útil al leer de la DB).
    public Vehiculo(int id, String marca, String modelo, String matricula, double consumoHomologado) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.matricula = matricula;
        this.consumoHomologado = consumoHomologado;
    }

    // 4. Getters y Setters:
    // Los necesitamos porque las variables son 'private' (están protegidas).
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public double getConsumoHomologado() {
        return consumoHomologado;
    }

    public void setConsumoHomologado(double consumoHomologado) {
        this.consumoHomologado = consumoHomologado;
    }
    
    // Método toString (Opcional pero recomendado para ver los datos en consola)
    @Override
    public String toString() {
        return "Vehiculo [id=" + id + ", marca=" + marca + ", modelo=" + modelo + 
               ", matricula=" + matricula + ", consumo=" + consumoHomologado + "]";
    }
}