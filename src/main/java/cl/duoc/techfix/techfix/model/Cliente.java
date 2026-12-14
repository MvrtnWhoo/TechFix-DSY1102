package cl.duoc.techfix.techfix.model;

// Autor: Martín Jaña

// Clase modelo para representar a un cliente del taller

public class Cliente {

    private int idCliente;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;

    // Constructor vacío

    public Cliente() {

    }

    // Constructor con todos los datos

    public Cliente(int idCliente, String rut, String nombre, String telefono, String correo) {
        this.idCliente = idCliente;
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }



    // Getter y Setter

    public int getIdCliente() {

        return idCliente;
    }

    public void setIdCliente(int idCliente) {

        this.idCliente = idCliente;
    }


    public String getRut() {

        return rut;
    }

    public void setRut(String rut) {

        this.rut = rut;
    }

    public String getNombre() {

        return nombre;
    }

    public void setNombre(String nombre) {

        this.nombre = nombre;
    }

    public String getTelefono() {

        return telefono;
    }

    public void setTelefono(String telefono) {

        this.telefono = telefono;
    }

    public String getCorreo() {

        return correo;
    }

    public void setCorreo(String correo) {

        this.correo = correo;
    }

    // Muestro el nombre y el rut cuando se cargue en una lista o ComboBox

    @Override
    public String toString() {

        return nombre + " - " + rut;
    }
}