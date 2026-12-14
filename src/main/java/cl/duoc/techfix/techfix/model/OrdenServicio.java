package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña

// Clase modelo para las órdenes de reparación de TechFix

public class OrdenServicio {

    private int idOrden;

    private String fechaIngreso;

    private String problemaReportado;

    private String diagnostico;

    private String estado;

    private int costoEstimado;

    private int idDispositivo;


    // Atributos extra para mostrar el nombre del cliente y equipo en la tabla

    private String nombreCliente;

    private String detalleDispositivo;


    // Constructor vacío

    public OrdenServicio() {
    }

    // Constructor con datos principales

    public OrdenServicio(int idOrden, String fechaIngreso, String problemaReportado, String diagnostico, String estado, int costoEstimado, int idDispositivo) {
        this.idOrden = idOrden;

        this.fechaIngreso = fechaIngreso;

        this.problemaReportado = problemaReportado;

        this.diagnostico = diagnostico;

        this.estado = estado;

        this.costoEstimado = costoEstimado;

        this.idDispositivo = idDispositivo;
    }

    // Getters y Setters

    public int getIdOrden() {

        return idOrden;
    }

    public void setIdOrden(int idOrden) {

        this.idOrden = idOrden;

    }

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(String fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getProblemaReportado() {
        return problemaReportado;
    }

    public void setProblemaReportado(String problemaReportado) {
        this.problemaReportado = problemaReportado;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getCostoEstimado() {
        return costoEstimado;
    }

    public void setCostoEstimado(int costoEstimado) {
        this.costoEstimado = costoEstimado;
    }

    public int getIdDispositivo() {
        return idDispositivo;
    }

    public void setIdDispositivo(int idDispositivo) {
        this.idDispositivo = idDispositivo;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getDetalleDispositivo() {
        return detalleDispositivo;
    }

    public void setDetalleDispositivo(String detalleDispositivo) {
        this.detalleDispositivo = detalleDispositivo;
    }
}