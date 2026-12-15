package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña
// Subclase que hereda de Dispositivo y define las reglas específicas de un Smartphone
public class Smartphone extends Dispositivo {

    // ==================== 1. ATRIBUTOS PROPIOS DE SMARTPHONE ====================
    private int capacidadBateria;
    private String tipoPantalla;

    // ==================== 2. CONSTRUCTORES ====================
    // Constructor vacío que fija automáticamente el tipo como "Smartphone"
    public Smartphone() {
        super();
        setTipo("Smartphone");
    }

    // Constructor completo que envía los datos comunes a la superclase Dispositivo
    public Smartphone(String marca, String modelo, String numeroSerie, int anio, int idCliente,
                      int capacidadBateria, String tipoPantalla) {
        super("Smartphone", marca, modelo, numeroSerie, anio, idCliente);
        this.capacidadBateria = capacidadBateria;
        this.tipoPantalla = tipoPantalla;
    }

    // ==================== 3. MÉTODOS SOBRESCRITOS (POLIMORFISMO) ====================
    // Calcula el presupuesto según la tecnología de pantalla del Smartphone
    @Override
    public int calcularCostoEstimado() {
        if ("AMOLED".equals(tipoPantalla)) {
            return 90000;
        } else if ("OLED".equals(tipoPantalla)) {
            return 75000;
        } else {
            return 60000; // Valor base para pantallas LCD
        }
    }

    // Los Smartphones reparados en TechFix tienen 6 meses de garantía
    @Override
    public int calcularGarantiaMeses() {
        return 6;
    }

    // Agrega los mAh de batería y el tipo de pantalla al detalle técnico
    @Override
    public String obtenerDetalleTecnico() {
        return super.obtenerDetalleTecnico() + " (" + capacidadBateria + " mAh, " + tipoPantalla + ")";
    }

    // ==================== 4. GETTERS Y SETTERS ====================
    public int getCapacidadBateria() {
        return capacidadBateria;
    }

    public void setCapacidadBateria(int capacidadBateria) {
        this.capacidadBateria = capacidadBateria;
    }

    public String getTipoPantalla() {
        return tipoPantalla;
    }

    public void setTipoPantalla(String tipoPantalla) {
        this.tipoPantalla = tipoPantalla;
    }
}