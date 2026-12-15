package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña
// Superclase base que representa cualquier equipo recibido en el taller TechFix
public class Dispositivo {

    // ==================== 1. ATRIBUTOS ENCAPSULADOS ====================
    private int idDispositivo;
    private String tipo;
    private String marca;
    private String modelo;
    private String numeroSerie;
    private int anio;
    private int idCliente;

    // ==================== 2. CONSTRUCTORES ====================
    // Constructor vacío requerido por DispositivoDAO al leer desde MySQL
    public Dispositivo() {
    }

    // Constructor con parámetros comunes para ser reutilizado por las subclases (super)
    public Dispositivo(String tipo, String marca, String modelo, String numeroSerie, int anio, int idCliente) {
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.numeroSerie = numeroSerie;
        this.anio = anio;
        this.idCliente = idCliente;
    }

    // ==================== 3. MÉTODOS POLIMÓRFICOS (SOBRESCRIBIBLES) ====================
    // Calcula el costo base de reparación; cada subclase lo redefine según su hardware
    public int calcularCostoEstimado() {
        return 50000;
    }

    // Devuelve los meses de garantía base; cada subclase define su propio plazo
    public int calcularGarantiaMeses() {
        return 3;
    }

    // Devuelve una descripción resumida del equipo
    public String obtenerDetalleTecnico() {
        return tipo + " " + marca + " " + modelo;
    }

    // ==================== 4. GETTERS Y SETTERS ====================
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

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }
}