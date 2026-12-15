package cl.duoc.techfix.techfix;

import cl.duoc.techfix.techfix.dao.ClienteDAO;
import cl.duoc.techfix.techfix.dao.DispositivoDAO;
import cl.duoc.techfix.techfix.dao.OrdenServicioDAO;
import cl.duoc.techfix.techfix.model.Cliente;
import cl.duoc.techfix.techfix.model.Dispositivo;
import cl.duoc.techfix.techfix.model.Notebook;
import cl.duoc.techfix.techfix.model.OrdenServicio;
import cl.duoc.techfix.techfix.model.Smartphone;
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

// Controlador principal que conecta la vista JavaFX con el modelo orientado a objetos y los DAO
public class HelloController {

    // ==================== 1. ATRIBUTOS Y ACCESO A DATOS (DAO) ====================
    // Objetos DAO para interactuar con la base de datos MySQL
    private ClienteDAO clienteDAO = new ClienteDAO();
    private DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private OrdenServicioDAO ordenServicioDAO = new OrdenServicioDAO();

    // Colecciones observables que mantienen sincronizadas las tablas y selectores en memoria
    private ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();

    // ==================== 2. COMPONENTES DE LA INTERFAZ (@FXML) ====================
    // Indicadores superiores de capacidad del taller
    @FXML private Label lblCupoNotebooks;
    @FXML private Label lblCupoSmartphones;

    // Formulario de registro de equipos y órdenes de servicio
    @FXML private TextField txtCodigoOT;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipoEquipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextArea txtFalla;

    // Paneles dinámicos según la subclase de equipo seleccionada
    @FXML private VBox panelNotebook;
    @FXML private TextField txtTamanoPantalla;
    @FXML private ComboBox<String> cbAlmacenamiento;
    @FXML private VBox panelSmartphone;
    @FXML private TextField txtCapacidadBateria;
    @FXML private ComboBox<String> cbTipoPantalla;

    // Etiquetas de presupuesto y garantía calculados polimórficamente
    @FXML private Label lblCostoEstimado;
    @FXML private Label lblGarantia;

    // Tabla y filtro de órdenes de trabajo
    @FXML private ComboBox<String> cbFiltroEstado;
    @FXML private TableView<OrdenServicio> tblEquipos;
    @FXML private TableColumn<OrdenServicio, String> colCodigoOT;
    @FXML private TableColumn<OrdenServicio, String> colTipo;
    @FXML private TableColumn<OrdenServicio, String> colMarcaModelo;
    @FXML private TableColumn<OrdenServicio, String> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, Number> colCosto;
    @FXML private TableColumn<OrdenServicio, String> colGarantia;

    // Formulario y tabla de clientes
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, Number> colCantidadEquipos;

    // Barra inferior de estado
    @FXML private Label lblMensajeEstado;

    // ==================== 3. INICIALIZACIÓN Y CARGA DE TABLAS ====================
    // Se ejecuta automáticamente al iniciar la ventana JavaFX
    @FXML
    public void initialize() {
        // Cargamos las opciones fijas en los ComboBox
        cbTipoEquipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cbTipoEquipo.setValue("Notebook");
        cbAlmacenamiento.setItems(FXCollections.observableArrayList("HDD", "SSD", "NVMe"));
        cbTipoPantalla.setItems(FXCollections.observableArrayList("LCD", "OLED", "AMOLED"));
        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                "Todos", "INGRESADO", "EN_DIAGNOSTICO", "EN_REPARACION", "REPARADO", "ENTREGADO"));

        // Enlazamos las colecciones observables con las tablas y el selector de clientes
        cbCliente.setItems(clientes);
        tblClientes.setItems(clientes);
        tblEquipos.setItems(ordenes);

        // Configuramos las columnas de la tabla de clientes
        colRut.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));
        colNombre.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombre()));
        colTelefono.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTelefono()));
        colCantidadEquipos.setCellValueFactory(dato -> {
            int total = contarEquiposDeCliente(dato.getValue().getIdCliente());
            return new SimpleIntegerProperty(total);
        });

        // Configuramos las columnas de la tabla de órdenes y equipos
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

        // Cargamos los datos iniciales desde MySQL y ajustamos la vista
        cargarDatos();
        onTipoEquipoChanged();
    }

    // Recarga las colecciones desde MySQL y actualiza ambas tablas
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

    // ==================== 4. GESTIÓN DE EQUIPOS Y POLIMORFISMO ====================
    // Muestra u oculta los paneles específicos según si el equipo es Notebook o Smartphone
    @FXML
    protected void onTipoEquipoChanged() {
        String tipo = cbTipoEquipo.getValue();

        if ("Notebook".equals(tipo)) {
            panelNotebook.setVisible(true);
            panelNotebook.setManaged(true);
            panelSmartphone.setVisible(false);
            panelSmartphone.setManaged(false);
        } else if ("Smartphone".equals(tipo)) {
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

    // Usa polimorfismo sobre Dispositivo para calcular costo y garantía según la subclase elegida
    @FXML
    protected void onRecalcularPresupuesto() {
        String tipo = cbTipoEquipo.getValue();
        Dispositivo equipoReferencia = null;

        if ("Notebook".equals(tipo)) {
            Notebook nb = new Notebook();
            nb.setTipoAlmacenamiento(cbAlmacenamiento.getValue());
            equipoReferencia = nb;
        } else if ("Smartphone".equals(tipo)) {
            Smartphone sp = new Smartphone();
            sp.setTipoPantalla(cbTipoPantalla.getValue());
            equipoReferencia = sp;
        }

        if (equipoReferencia != null) {
            lblCostoEstimado.setText("$" + equipoReferencia.calcularCostoEstimado() + " CLP");
            lblGarantia.setText(equipoReferencia.calcularGarantiaMeses() + " meses");
        } else {
            lblCostoEstimado.setText("$0 CLP");
            lblGarantia.setText("0 meses");
        }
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

    // Instancia Notebook o Smartphone, persiste el equipo en MySQL y crea su orden de servicio
    @FXML
    protected void onRegistrarEquipo() {
        Cliente cliente = cbCliente.getValue();
        String tipo = cbTipoEquipo.getValue();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String falla = txtFalla.getText().trim();
        String codigoOT = txtCodigoOT.getText().trim();

        // Validamos campos obligatorios
        if (cliente == null || tipo == null || marca.isEmpty() || modelo.isEmpty() || falla.isEmpty()) {
            mostrarError("Complete cliente, tipo, marca, modelo y falla reportada.");
            return;
        }

        // Validamos la regla de negocio: máximo 4 equipos por cliente
        if (contarEquiposDeCliente(cliente.getIdCliente()) >= 4) {
            mostrarError("El cliente ya tiene asociados el máximo de 4 equipos.");
            return;
        }

        // Validamos rangos numéricos de año y especificaciones técnicas
        if (!validarEspecificaciones(tipo)) {
            return;
        }

        int anio = Integer.parseInt(txtAnio.getText().trim());

        // Aplicamos herencia y polimorfismo instanciando la subclase correspondiente
        Dispositivo dispositivo;
        if ("Notebook".equals(tipo)) {
            double pantalla = Double.parseDouble(txtTamanoPantalla.getText().trim().replace(',', '.'));
            String almacenamiento = cbAlmacenamiento.getValue();
            dispositivo = new Notebook(marca, modelo, codigoOT, anio, cliente.getIdCliente(), pantalla, almacenamiento);
        } else {
            int bateria = Integer.parseInt(txtCapacidadBateria.getText().trim());
            String tipoPantalla = cbTipoPantalla.getValue();
            dispositivo = new Smartphone(marca, modelo, codigoOT, anio, cliente.getIdCliente(), bateria, tipoPantalla);
        }

        // Guardamos el dispositivo en MySQL a través de DispositivoDAO
        boolean guardado = dispositivoDAO.agregarDispositivo(dispositivo);
        if (!guardado) {
            mostrarError("No fue posible registrar el equipo en la base de datos.");
            return;
        }

        // Recuperamos el dispositivo recién creado para obtener su id_dispositivo generado
        Dispositivo creado = null;
        List<Dispositivo> listaDispositivos = dispositivoDAO.listarDispositivos();
        for (Dispositivo d : listaDispositivos) {
            if (!codigoOT.isEmpty() && d.getNumeroSerie() != null && d.getNumeroSerie().equals(codigoOT)) {
                creado = d;
            }
        }
        // Si no se ingresó código OT, tomamos el último dispositivo insertado
        if (creado == null && !listaDispositivos.isEmpty()) {
            creado = listaDispositivos.get(listaDispositivos.size() - 1);
        }

        if (creado == null) {
            cargarDatos();
            mostrarMensaje("Equipo registrado.");
            return;
        }

        // Creamos la orden de servicio usando el cálculo polimórfico del dispositivo
        OrdenServicio orden = new OrdenServicio();
        orden.setProblemaReportado(falla);
        orden.setDiagnostico("");
        orden.setEstado("INGRESADO");
        orden.setCostoEstimado(dispositivo.calcularCostoEstimado());
        orden.setIdDispositivo(creado.getIdDispositivo());

        if (ordenServicioDAO.agregarOrden(orden)) {
            cargarDatos();
            onLimpiarEquipo();
            mostrarMensaje("Equipo (" + dispositivo.getTipo() + ") y orden registrados correctamente.");
        } else {
            mostrarError("El equipo fue creado, pero no fue posible registrar su orden.");
        }
    }

    // Valida que año, pulgadas de pantalla o capacidad de batería sean números dentro de rango
    private boolean validarEspecificaciones(String tipo) {
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 2010 || anio > 2026) {
                mostrarError("El año debe estar entre 2010 y 2026.");
                return false;
            }

            if ("Notebook".equals(tipo)) {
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

    // ==================== 5. FILTRO, FLUJO DE ESTADOS Y BORRADO LÓGICO ====================
    // Filtra la tabla de órdenes según el estado seleccionado en el ComboBox
    @FXML
    protected void onFiltrarEquipos() {
        String filtro = cbFiltroEstado.getValue();

        if (filtro == null || "Todos".equals(filtro)) {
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

    // Avanza la orden seleccionada al siguiente estado del ciclo de reparación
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

    // Aplica borrado lógico cambiando el estado de la orden a 'No Vigente'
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

    // ==================== 6. GESTIÓN DE CLIENTES ====================
    // Limpia los campos del formulario de registro de clientes
    @FXML
    protected void onLimpiarCliente() {
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
    }

    // Valida campos obligatorios y RUT duplicado antes de registrar un nuevo cliente
    @FXML
    protected void onGuardarCliente() {
        String rut = txtRutCliente.getText().trim();
        String nombre = txtNombreCliente.getText().trim();
        String telefono = txtTelefonoCliente.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarError("Complete RUT, nombre y teléfono.");
            return;
        }

        // Revisamos si ya existe un cliente registrado con el mismo RUT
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

    // ==================== 7. MÉTODOS AUXILIARES Y ALERTAS ====================
    // Cuenta cuántos dispositivos asociados tiene un cliente por su ID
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

    // Actualiza los contadores superiores de cupos activos para Notebooks y Smartphones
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

    // Extrae el tipo de equipo desde el texto concatenado (ej: "Notebook Lenovo IdeaPad" -> "Notebook")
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

    // Extrae marca y modelo desde el texto concatenado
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

    // Obtiene los meses de garantía usando las subclases Notebook y Smartphone
    private String calcularGarantiaTexto(String detalle) {
        Dispositivo equipo;
        if (detalle != null && detalle.startsWith("Notebook")) {
            equipo = new Notebook();
        } else {
            equipo = new Smartphone();
        }
        return equipo.calcularGarantiaMeses() + " meses";
    }

    // Muestra un mensaje informativo en la barra inferior
    private void mostrarMensaje(String mensaje) {
        lblMensajeEstado.setText(mensaje);
    }

    // Muestra una ventana emergente de error y actualiza el estado inferior
    private void mostrarError(String mensaje) {
        lblMensajeEstado.setText(mensaje);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TechFix");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}