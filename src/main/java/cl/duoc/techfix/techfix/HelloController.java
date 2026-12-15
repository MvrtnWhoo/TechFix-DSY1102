package cl.duoc.techfix.techfix;

import cl.duoc.techfix.techfix.dao.ClienteDAO;
import cl.duoc.techfix.techfix.dao.DispositivoDAO;
import cl.duoc.techfix.techfix.dao.OrdenServicioDAO;
import cl.duoc.techfix.techfix.model.Cliente;
import cl.duoc.techfix.techfix.model.Dispositivo;
import cl.duoc.techfix.techfix.model.OrdenServicio;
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

public class HelloController {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private final OrdenServicioDAO ordenServicioDAO = new OrdenServicioDAO();

    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();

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

    @FXML
    public void initialize() {
        cbTipoEquipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cbTipoEquipo.setValue("Notebook");
        cbAlmacenamiento.setItems(FXCollections.observableArrayList("HDD", "SSD", "NVMe"));
        cbTipoPantalla.setItems(FXCollections.observableArrayList("LCD", "OLED", "AMOLED"));
        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                "Todos", "INGRESADO", "EN_DIAGNOSTICO", "EN_REPARACION", "REPARADO", "ENTREGADO"));

        cbCliente.setItems(clientes);
        tblClientes.setItems(clientes);
        tblEquipos.setItems(ordenes);

        colRut.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRut()));
        colNombre.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombre()));
        colTelefono.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getTelefono()));
        colCantidadEquipos.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(
                contarEquiposDeCliente(cell.getValue().getIdCliente())));

        colCodigoOT.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                "OT-" + String.format("%04d", cell.getValue().getIdOrden())));
        colTipo.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                extraerTipo(cell.getValue().getDetalleDispositivo())));
        colMarcaModelo.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                extraerMarcaModelo(cell.getValue().getDetalleDispositivo())));
        colCliente.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getNombreCliente()));
        colEstado.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getEstado()));
        colCosto.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(
                cell.getValue().getCostoEstimado()));
        colGarantia.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                calcularGarantiaTexto(cell.getValue().getDetalleDispositivo())));

        cargarDatos();
        onTipoEquipoChanged();
    }

    private void cargarDatos() {
        try {
            clientes.setAll(clienteDAO.listarClientes());
            ordenes.setAll(ordenServicioDAO.listarOrdenes());
            actualizarCapacidad();
            tblClientes.refresh();
            tblEquipos.refresh();
        } catch (RuntimeException e) {
            mostrarMensaje("No fue posible cargar los datos.");
        }
    }

    @FXML
    protected void onTipoEquipoChanged() {
        String tipo = cbTipoEquipo.getValue();
        boolean notebook = "Notebook".equals(tipo);
        panelNotebook.setVisible(notebook);
        panelNotebook.setManaged(notebook);
        panelSmartphone.setVisible(!notebook && "Smartphone".equals(tipo));
        panelSmartphone.setManaged(!notebook && "Smartphone".equals(tipo));
        onRecalcularPresupuesto();
    }

    @FXML
    protected void onRecalcularPresupuesto() {
        String tipo = cbTipoEquipo.getValue();
        int costo = 0;
        int garantia = 0;

        if ("Notebook".equals(tipo)) {
            String almacenamiento = cbAlmacenamiento.getValue();
            costo = "NVMe".equals(almacenamiento) ? 95000 : "SSD".equals(almacenamiento) ? 75000 : 55000;
            garantia = 12;
        } else if ("Smartphone".equals(tipo)) {
            String pantalla = cbTipoPantalla.getValue();
            costo = "AMOLED".equals(pantalla) ? 90000 : "OLED".equals(pantalla) ? 75000 : 60000;
            garantia = 6;
        }

        lblCostoEstimado.setText("$" + costo + " CLP");
        lblGarantia.setText(garantia + " meses");
    }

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

    @FXML
    protected void onRegistrarEquipo() {
        Cliente cliente = cbCliente.getValue();
        String tipo = cbTipoEquipo.getValue();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String falla = txtFalla.getText().trim();

        if (cliente == null || tipo == null || marca.isEmpty() || modelo.isEmpty() || falla.isEmpty()) {
            mostrarError("Complete cliente, tipo, marca, modelo y falla reportada.");
            return;
        }
        if (contarEquiposDeCliente(cliente.getIdCliente()) >= 4) {
            mostrarError("El cliente ya tiene asociados el máximo de 4 equipos.");
            return;
        }
        if (!validarEspecificaciones(tipo)) {
            return;
        }

        Dispositivo dispositivo = new Dispositivo();
        dispositivo.setTipo(tipo);
        dispositivo.setMarca(marca);
        dispositivo.setModelo(modelo);
        dispositivo.setNumeroSerie(txtCodigoOT.getText().trim());
        dispositivo.setIdCliente(cliente.getIdCliente());

        if (!dispositivoDAO.agregarDispositivo(dispositivo)) {
            mostrarError("No fue posible registrar el equipo en la base de datos.");
            return;
        }

        Dispositivo creado = dispositivoDAO.listarDispositivos().stream()
                .filter(d -> d.getNumeroSerie() != null
                        && d.getNumeroSerie().equals(txtCodigoOT.getText().trim()))
                .reduce((first, second) -> second)
                .orElse(null);

        if (creado == null) {
            cargarDatos();
            mostrarMensaje("Equipo registrado.");
            return;
        }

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

    private boolean validarEspecificaciones(String tipo) {
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 2010 || anio > 2026) {
                mostrarError("El año debe estar entre 2010 y 2026.");
                return false;
            }
            if ("Notebook".equals(tipo)) {
                double pantalla = Double.parseDouble(txtTamanoPantalla.getText().trim().replace(',', '.'));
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

    private int obtenerCostoEstimado() {
        String texto = lblCostoEstimado.getText().replace("$", "").replace(" CLP", "").trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @FXML
    protected void onFiltrarEquipos() {
        String filtro = cbFiltroEstado.getValue();
        if (filtro == null || "Todos".equals(filtro)) {
            tblEquipos.setItems(ordenes);
        } else {
            tblEquipos.setItems(ordenes.filtered(o -> filtro.equals(o.getEstado())));
        }
    }

    @FXML
    protected void onAvanzarEstado() {
        OrdenServicio orden = tblEquipos.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarError("Seleccione una orden.");
            return;
        }

        String siguiente;
        switch (orden.getEstado()) {
            case "INGRESADO": siguiente = "EN_DIAGNOSTICO"; break;
            case "EN_DIAGNOSTICO": siguiente = "EN_REPARACION"; break;
            case "EN_REPARACION": siguiente = "REPARADO"; break;
            case "REPARADO": siguiente = "ENTREGADO"; break;
            default: siguiente = orden.getEstado();
        }

        if (siguiente.equals(orden.getEstado())) {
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

    @FXML
    protected void onLimpiarCliente() {
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
    }

    @FXML
    protected void onGuardarCliente() {
        String rut = txtRutCliente.getText().trim();
        String nombre = txtNombreCliente.getText().trim();
        String telefono = txtTelefonoCliente.getText().trim();
        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarError("Complete RUT, nombre y teléfono.");
            return;
        }
        if (clientes.stream().anyMatch(c -> c.getRut().equalsIgnoreCase(rut))) {
            mostrarError("Ya existe un cliente con ese RUT.");
            return;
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

    private int contarEquiposDeCliente(int idCliente) {
        int cantidad = 0;
        for (Dispositivo dispositivo : dispositivoDAO.listarDispositivos()) {
            if (dispositivo.getIdCliente() == idCliente) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private void actualizarCapacidad() {
        int notebooks = 0;
        int smartphones = 0;
        for (OrdenServicio orden : ordenes) {
            String detalle = orden.getDetalleDispositivo();
            if (detalle != null) {
                if (detalle.startsWith("Notebook")) notebooks++;
                if (detalle.startsWith("Smartphone")) smartphones++;
            }
        }
        lblCupoNotebooks.setText("Notebooks activos: " + notebooks + " / 10");
        lblCupoSmartphones.setText("Smartphones activos: " + smartphones + " / 15");
    }

    private String extraerTipo(String detalle) {
        if (detalle == null) return "";
        int espacio = detalle.indexOf(' ');
        return espacio >= 0 ? detalle.substring(0, espacio) : detalle;
    }

    private String extraerMarcaModelo(String detalle) {
        if (detalle == null) return "";
        int espacio = detalle.indexOf(' ');
        return espacio >= 0 ? detalle.substring(espacio + 1) : detalle;
    }

    private String calcularGarantiaTexto(String detalle) {
        return detalle != null && detalle.startsWith("Notebook") ? "12 meses" : "6 meses";
    }

    private void mostrarMensaje(String mensaje) {
        lblMensajeEstado.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensajeEstado.setText(mensaje);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TechFix");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
