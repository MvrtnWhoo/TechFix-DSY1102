package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña
// Subclase que hereda de Dispositivo y define las reglas específicas de un Notebook
public class Notebook extends Dispositivo {

    // ==================== 1. ATRIBUTOS PROPIOS DE NOTEBOOK ====================
    private double tamanoPantalla;
    private String tipoAlmacenamiento;

    // ==================== 2. CONSTRUCTORES ====================
    // Constructor vacío que fija automáticamente el tipo como "Notebook"
    public Notebook() {
        super();
        setTipo("Notebook");
    }

    // Constructor completo que envía los datos comunes a la superclase Dispositivo
    public Notebook(String marca, String modelo, String numeroSerie, int anio, int idCliente,
                    double tamanoPantalla, String tipoAlmacenamiento) {
        super("Notebook", marca, modelo, numeroSerie, anio, idCliente);
        this.tamanoPantalla = tamanoPantalla;
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }

    // ==================== 3. MÉTODOS SOBRESCRITOS (POLIMORFISMO) ====================
    // Calcula el presupuesto según el tipo de disco del Notebook
    @Override
    public int calcularCostoEstimado() {
        if ("NVMe".equals(tipoAlmacenamiento)) {
            return 95000;
        } else if ("SSD".equals(tipoAlmacenamiento)) {
            return 75000;
        } else {
            return 55000; // Valor base para HDD o almacenamiento estándar
        }
    }

    // Los Notebooks reparados en TechFix tienen 12 meses de garantía
    @Override
    public int calcularGarantiaMeses() {
        return 12;
    }

    // Agrega las pulgadas y almacenamiento al detalle técnico del equipo
    @Override
    public String obtenerDetalleTecnico() {
        return super.obtenerDetalleTecnico() + " (" + tamanoPantalla + "\", " + tipoAlmacenamiento + ")";
    }

    // ==================== 4. GETTERS Y SETTERS ====================
    public double getTamanoPantalla() {
        return tamanoPantalla;
    }

    public void setTamanoPantalla(double tamanoPantalla) {
        this.tamanoPantalla = tamanoPantalla;
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(String tipoAlmacenamiento) {
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }
}