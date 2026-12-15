package cl.duoc.techfix.techfix;

import cl.duoc.techfix.techfix.dao.ClienteDAO;
import cl.duoc.techfix.techfix.dao.DispositivoDAO;
import cl.duoc.techfix.techfix.dao.OrdenServicioDAO;
import cl.duoc.techfix.techfix.model.Cliente;
import cl.duoc.techfix.techfix.model.Dispositivo;
import cl.duoc.techfix.techfix.model.OrdenServicio;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

public class HelloController {

    // Objetos DAO para conectarnos con la base de datos
    private ClienteDAO clienteDAO = new ClienteDAO();
    private DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private OrdenServicioDAO ordenServicioDAO = new OrdenServicioDAO();

    // Listas para mostrar los datos en las tablas y combobox
    private ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();

    // Elementos de la interfaz conectados desde el FXML
    @FXML private Label lblCupoNotebooks;
    @FXML private Label lblCupoSmartphones;
    @FXML private TextField txtCodigoOT;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipoEquipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextArea txtFalla;
    @FXML private VBox panelNotebook;
    @FXML private TextField txtTamanoPantalla;
    @FXML private ComboBox<String> cbAlmacenamiento;
    @FXML private VBox panelSmartphone;
    @FXML private TextField txtCapacidadBateria;
    @FXML private ComboBox<String> cbTipoPantalla;
    @FXML private Label lblCostoEstimado;
    @FXML private Label lblGarantia;
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private TableView<OrdenServicio> tblEquipos;
    @FXML private TableColumn<OrdenServicio, String> colCodigoOT;
    @FXML private TableColumn<OrdenServicio, String> colTipo;
    @FXML private TableColumn<OrdenServicio, String> colMarcaModelo;
    @FXML private TableColumn<OrdenServicio, String> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, Number> colCosto;
    @FXML private TableColumn<OrdenServicio, String> colGarantia;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, Number> colCantidadEquipos;
    @FXML private Label lblMensajeEstado;

    // Este metodo se ejecuta apenas se abre la ventana
    @FXML
    public void initialize() {
        // Cargamos las opciones fijas en los ComboBox
        cbTipoEquipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cbTipoEquipo.setValue("Notebook");
        cbAlmacenamiento.setItems(FXCollections.observableArrayList("HDD", "SSD", "NVMe"));
        cbTipoPantalla.setItems(FXCollections.observableArrayList("LCD", "OLED", "AMOLED"));
        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                "Todos", "INGRESADO", "EN_DIAGNOSTICO", "EN_REPARACION", "REPARADO", "ENTREGADO"));

        // Enlazamos las listas con las tablas y el combo de clientes
        cbCliente.setItems(clientes);
        tblClientes.setItems(clientes);
        tblEquipos.setItems(ordenes);

        // Configuramos que dato va en cada columna de la tabla de clientes
        colRut.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));
        colNombre.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombre()));
        colTelefono.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTelefono()));
        colCantidadEquipos.setCellValueFactory(dato -> {
            int total = contarEquiposDeCliente(dato.getValue().getIdCliente());
            return new SimpleIntegerProperty(total);
        });

        // Configuramos que dato va en cada columna de la tabla de ordenes/equipos
        colCodigoOT.setCellValueFactory(dato -> {
            String codigo = "OT-" + String.format("%04d", dato.getValue().getIdOrden());
            return new SimpleStringProperty(codigo);
        });
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(extraerTipo(dato.getValue().getDetalleDispositivo())));
        colMarcaModelo.setCellValueFactory(dato -> new SimpleStringProperty(extraerMarcaModelo(dato.getValue().getDetalleDispositivo())));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreCliente()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado()));
        colCosto.setCellValueFactory(dato -> new SimpleIntegerProperty(dato.getValue().getCostoEstimado()));
        colGarantia.setCellValueFactory(dato -> new SimpleStringProperty(calcularGarantiaTexto(dato.getValue().getDetalleDispositivo())));

        // Traemos los datos iniciales desde MySQL y ajustamos los paneles
        cargarDatos();
        onTipoEquipoChanged();
    }

    // Recarga las tablas con los datos actualizados de la base de datos
    private void cargarDatos() {
        try {
            clientes.setAll(clienteDAO.listarClientes());
            ordenes.setAll(ordenServicioDAO.listarOrdenes());
            actualizarCapacidad();
            tblClientes.refresh();
            tblEquipos.refresh();
        } catch (Exception e) {
            mostrarMensaje("No fue posible cargar los datos.");
        }
    }

    // Muestra u oculta los campos extras segun si el usuario eligio Notebook o Smartphone
    @FXML
    protected void onTipoEquipoChanged() {
        String tipo = cbTipoEquipo.getValue();

        if (tipo != null && tipo.equals("Notebook")) {
            panelNotebook.setVisible(true);
            panelNotebook.setManaged(true);
            panelSmartphone.setVisible(false);
            panelSmartphone.setManaged(false);
        } else if (tipo != null && tipo.equals("Smartphone")) {
            panelNotebook.setVisible(false);
            panelNotebook.setManaged(false);
            panelSmartphone.setVisible(true);
            panelSmartphone.setManaged(true);
        } else {
            panelNotebook.setVisible(false);
            panelNotebook.setManaged(false);
            panelSmartphone.setVisible(false);
            panelSmartphone.setManaged(false);
        }

        onRecalcularPresupuesto();
    }

    // Calcula el costo estimado y los meses de garantia segun el equipo
    @FXML
    protected void onRecalcularPresupuesto() {
        String tipo = cbTipoEquipo.getValue();
        int costo = 0;
        int garantia = 0;

        if (tipo != null && tipo.equals("Notebook")) {
            String almacenamiento = cbAlmacenamiento.getValue();
            if (almacenamiento != null && almacenamiento.equals("NVMe")) {
                costo = 95000;
            } else if (almacenamiento != null && almacenamiento.equals("SSD")) {
                costo = 75000;
            } else {
                costo = 55000;
            }
            garantia = 12;
        } else if (tipo != null && tipo.equals("Smartphone")) {
            String pantalla = cbTipoPantalla.getValue();
            if (pantalla != null && pantalla.equals("AMOLED")) {
                costo = 90000;
            } else if (pantalla != null && pantalla.equals("OLED")) {
                costo = 75000;
            } else {
                costo = 60000;
            }
            garantia = 6;
        }

        lblCostoEstimado.setText("$" + costo + " CLP");
        lblGarantia.setText(garantia + " meses");
    }

    // Limpia todos los campos del formulario de equipos
    @FXML
    protected void onLimpiarEquipo() {
        txtCodigoOT.clear();
        cbCliente.setValue(null);
        cbTipoEquipo.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        txtFalla.clear();
        txtTamanoPantalla.clear();
        cbAlmacenamiento.setValue(null);
        txtCapacidadBateria.clear();
        cbTipoPantalla.setValue(null);
        lblCostoEstimado.setText("$0 CLP");
        lblGarantia.setText("0 meses");
        onTipoEquipoChanged();
    }

    // Guarda el dispositivo y crea su orden de servicio en la base de datos
    @FXML
    protected void onRegistrarEquipo() {
        Cliente cliente = cbCliente.getValue();
        String tipo = cbTipoEquipo.getValue();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String falla = txtFalla.getText().trim();
        String codigoOT = txtCodigoOT.getText().trim();

        // Validamos que no falten campos obligatorios
        if (cliente == null || tipo == null || marca.isEmpty() || modelo.isEmpty() || falla.isEmpty()) {
            mostrarError("Complete cliente, tipo, marca, modelo y falla reportada.");
            return;
        }

        // Validamos el limite maximo de equipos por cliente
        if (contarEquiposDeCliente(cliente.getIdCliente()) >= 4) {
            mostrarError("El cliente ya tiene asociados el máximo de 4 equipos.");
            return;
        }

        // Validamos año, pantalla o bateria
        if (!validarEspecificaciones(tipo)) {
            return;
        }

        // Creamos el objeto Dispositivo con los datos del formulario
        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setTipo(tipo);
        dispositivo.setMarca(marca);
        dispositivo.setModelo(modelo);
        dispositivo.setNumeroSerie(codigoOT);
        dispositivo.setIdCliente(cliente.getIdCliente());

        boolean guardado = dispositivoDAO.agregarDispositivo(dispositivo);
        if (!guardado) {
            mostrarError("No fue posible registrar el equipo en la base de datos.");
            return;
        }

        // Buscamos el dispositivo recien guardado para obtener su ID generado
        Dispositivo creado = null;
        List<Dispositivo> listaDispositivos = dispositivoDAO.listarDispositivos();
        for (Dispositivo d : listaDispositivos) {
            if (d.getNumeroSerie() != null && d.getNumeroSerie().equals(codigoOT)) {
                creado = d; // Si coincide mas de uno, nos quedamos con el ultimo
            }
        }

        if (creado == null) {
            cargarDatos();
            mostrarMensaje("Equipo registrado.");
            return;
        }

        // Ahora creamos la orden de servicio asociada al dispositivo
        OrdenServicio orden = new OrdenServicio();
        orden.setProblemaReportado(falla);
        orden.setDiagnostico("");
        orden.setEstado("INGRESADO");
        orden.setCostoEstimado(obtenerCostoEstimado());
        orden.setIdDispositivo(creado.getIdDispositivo());

        if (ordenServicioDAO.agregarOrden(orden)) {
            cargarDatos();
            onLimpiarEquipo();
            mostrarMensaje("Equipo y orden registrados correctamente.");
        } else {
            mostrarError("El equipo fue creado, pero no fue posible registrar su orden.");
        }
    }

    // Revisa que el año, las pulgadas o la bateria sean numeros validos y esten en rango
    private boolean validarEspecificaciones(String tipo) {
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 2010 || anio > 2026) {
                mostrarError("El año debe estar entre 2010 y 2026.");
                return false;
            }

            if (tipo.equals("Notebook")) {
                String textoPantalla = txtTamanoPantalla.getText().trim().replace(',', '.');
                double pantalla = Double.parseDouble(textoPantalla);
                if (pantalla < 11.0 || pantalla > 18.0) {
                    mostrarError("La pantalla debe medir entre 11.0 y 18.0 pulgadas.");
                    return false;
                }
            } else {
                int bateria = Integer.parseInt(txtCapacidadBateria.getText().trim());
                if (bateria < 2000 || bateria > 7000) {
                    mostrarError("La batería debe tener entre 2000 y 7000 mAh.");
                    return false;
                }
            }

            return true;
        } catch (NumberFormatException e) {
            mostrarError("Ingrese valores numéricos válidos para año y especificaciones.");
            return false;
        }
    }

    // Saca el numero limpio desde el texto del label de costo (ej: "$75000 CLP" -> 75000)
    private int obtenerCostoEstimado() {
        String texto = lblCostoEstimado.getText().replace("$", "").replace(" CLP", "").trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Filtra la tabla de ordenes segun el estado elegido en el ComboBox
    @FXML
    protected void onFiltrarEquipos() {
        String filtro = cbFiltroEstado.getValue();

        if (filtro == null || filtro.equals("Todos")) {
            tblEquipos.setItems(ordenes);
        } else {
            ObservableList<OrdenServicio> listaFiltrada = FXCollections.observableArrayList();
            for (OrdenServicio orden : ordenes) {
                if (orden.getEstado().equals(filtro)) {
                    listaFiltrada.add(orden);
                }
            }
            tblEquipos.setItems(listaFiltrada);
        }
    }

    // Cambia la orden seleccionada al siguiente estado del flujo de trabajo
    @FXML
    protected void onAvanzarEstado() {
        OrdenServicio orden = tblEquipos.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarError("Seleccione una orden.");
            return;
        }

        String estadoActual = orden.getEstado();
        String siguiente = estadoActual;

        switch (estadoActual) {
            case "INGRESADO":
                siguiente = "EN_DIAGNOSTICO";
                break;
            case "EN_DIAGNOSTICO":
                siguiente = "EN_REPARACION";
                break;
            case "EN_REPARACION":
                siguiente = "REPARADO";
                break;
            case "REPARADO":
                siguiente = "ENTREGADO";
                break;
            default:
                siguiente = estadoActual;
                break;
        }

        if (siguiente.equals(estadoActual)) {
            mostrarMensaje("La orden ya se encuentra en su estado final.");
            return;
        }

        orden.setEstado(siguiente);
        if (ordenServicioDAO.actualizarOrden(orden)) {
            cargarDatos();
            mostrarMensaje("Estado actualizado a " + siguiente + ".");
        } else {
            mostrarError("No fue posible actualizar el estado.");
        }
    }

    // Aplica borrado logico (cambia a No Vigente) a la orden seleccionada
    @FXML
    protected void onEliminarEquipo() {
        OrdenServicio orden = tblEquipos.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarError("Seleccione una orden.");
            return;
        }

        if (ordenServicioDAO.eliminarOrden(orden.getIdOrden())) {
            cargarDatos();
            mostrarMensaje("Orden eliminada (borrado lógico).");
        } else {
            mostrarError("No fue posible eliminar la orden.");
        }
    }

    // Limpia los campos del formulario de cliente
    @FXML
    protected void onLimpiarCliente() {
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
    }

    // Registra un nuevo cliente si los datos son validos y el RUT no esta repetido
    @FXML
    protected void onGuardarCliente() {
        String rut = txtRutCliente.getText().trim();
        String nombre = txtNombreCliente.getText().trim();
        String telefono = txtTelefonoCliente.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarError("Complete RUT, nombre y teléfono.");
            return;
        }

        // Revisamos uno por uno si ya existe un cliente con ese RUT
        for (Cliente c : clientes) {
            if (c.getRut().equalsIgnoreCase(rut)) {
                mostrarError("Ya existe un cliente con ese RUT.");
                return;
            }
        }

        Cliente cliente = new Cliente();
        cliente.setRut(rut);
        cliente.setNombre(nombre);
        cliente.setTelefono(telefono);
        cliente.setCorreo("");

        if (clienteDAO.agregarCliente(cliente)) {
            cargarDatos();
            onLimpiarCliente();
            mostrarMensaje("Cliente guardado correctamente.");
        } else {
            mostrarError("No fue posible guardar el cliente.");
        }
    }

    // Cuenta cuantos dispositivos tiene registrados un cliente
    private int contarEquiposDeCliente(int idCliente) {
        int cantidad = 0;
        List<Dispositivo> lista = dispositivoDAO.listarDispositivos();

        for (Dispositivo dispositivo : lista) {
            if (dispositivo.getIdCliente() == idCliente) {
                cantidad++;
            }
        }
        return cantidad;
    }

    // Actualiza los contadores de cupos de Notebooks y Smartphones activos
    private void actualizarCapacidad() {
        int notebooks = 0;
        int smartphones = 0;

        for (OrdenServicio orden : ordenes) {
            String detalle = orden.getDetalleDispositivo();
            if (detalle != null) {
                if (detalle.startsWith("Notebook")) {
                    notebooks++;
                }
                if (detalle.startsWith("Smartphone")) {
                    smartphones++;
                }
            }
        }

        lblCupoNotebooks.setText("Notebooks activos: " + notebooks + " / 10");
        lblCupoSmartphones.setText("Smartphones activos: " + smartphones + " / 15");
    }

    // Saca la primera palabra del detalle (ej: "Notebook HP" -> "Notebook")
    private String extraerTipo(String detalle) {
        if (detalle == null) {
            return "";
        }
        int espacio = detalle.indexOf(' ');
        if (espacio >= 0) {
            return detalle.substring(0, espacio);
        } else {
            return detalle;
        }
    }

    // Saca el resto del texto despues del primer espacio (marca y modelo)
    private String extraerMarcaModelo(String detalle) {
        if (detalle == null) {
            return "";
        }
        int espacio = detalle.indexOf(' ');
        if (espacio >= 0) {
            return detalle.substring(espacio + 1);
        } else {
            return detalle;
        }
    }

    // Devuelve el texto de garantia segun si el equipo es Notebook o Smartphone
    private String calcularGarantiaTexto(String detalle) {
        if (detalle != null && detalle.startsWith("Notebook")) {
            return "12 meses";
        } else {
            return "6 meses";
        }
    }

    // Muestra un mensaje informativo en la barra inferior
    private void mostrarMensaje(String mensaje) {
        lblMensajeEstado.setText(mensaje);
    }

    // Muestra una ventana emergente de error y actualiza el texto de estado
    private void mostrarError(String mensaje) {
        lblMensajeEstado.setText(mensaje);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TechFix");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}