package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña

// Clase modelo para los equipos electrónicos que ingresan a reparación
public class Dispositivo {

    private int idDispositivo;
    private String tipo;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private int idCliente;

    // Constructor vacío
    public Dispositivo() {
    }

    // Constructor con todos los datos
    public Dispositivo(int idDispositivo, String tipo, String marca, String modelo, String numeroSerie, int idCliente) {
        this.idDispositivo = idDispositivo;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.idCliente = idCliente;
    }

    // Getters y Setters
    public int getIdDispositivo() {
        return idDispositivo;
    }

    public void setIdDispositivo(int idDispositivo) {
        this.idDispositivo = idDispositivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    // Muestro el tipo, marca y modelo del equipo
    @Override
    public String toString() {
        return tipo + " " + marca + " " + modelo;
    }
}