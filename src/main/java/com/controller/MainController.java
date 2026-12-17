package com.controller;

import com.dao.IClienteDAO;
import com.dao.IProductoPedidoDAO;
import com.dao.PersistenciaException;
import com.model.*;
import com.service.ImpDAOClienteMySQL;
import com.service.ImpDAOProductoPedidoMySQL;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
public class MainController {

    private final IClienteDAO clienteDAO = new ImpDAOClienteMySQL();
    private final IProductoPedidoDAO productoDAO = new ImpDAOProductoPedidoMySQL();

    // Clientes
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut, colNombre, colTelefono, colCorreo;
    @FXML private TextField txtRut, txtNombre, txtTelefono, txtCorreo;
    @FXML private Label lblTotalCliente;
    //Productos
    @FXML private TableView<ProductoPedido> tablaProductos;
    @FXML private TableColumn<ProductoPedido, String> colIdProd, colTipoProd, colNombreProd,
            colPlataformaProd, colClienteProd;
    @FXML private TableColumn<ProductoPedido, Integer> colPrecioProd;
    @FXML private TableColumn<ProductoPedido, Double> colCostoProd;
    @FXML private TableColumn<ProductoPedido, Estado> colEstadoProd;

    @FXML private TextField txtBuscar, txtIdProducto, txtNombreProducto, txtPrecio, txtCapacidad, txtGarantia;
    @FXML private ComboBox<String> cmbFiltroTipo, cmbPlataforma, cmbTipo, cmbFormato, cmbClasificacion, cmbConexion;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkControl;
    @FXML private HBox boxVideojuego, boxConsola, boxPeriferico;

    @FXML
    public void initialize() {
        configurarClientes();
        configurarProductos();
        cargarClientes();
        cargarProductos();
    }

    //  CLIENTES
    private void configurarClientes() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, c) -> {
            if (c != null) {
                txtRut.setText(c.getRut());
                txtNombre.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getTelefono());
                txtCorreo.setText(c.getCorreo());
                txtRut.setDisable(true);
            }
            actualizarTotalCliente(c);
        });
        actualizarTotalCliente(null);
    }
    private void actualizarTotalCliente(Cliente cliente) {
        if (cliente == null) {
            lblTotalCliente.setText("Selecciona un cliente para ver el total de sus productos.");
            return;
        }
        try {
            List<ProductoPedido> delCliente = productoDAO.listarTodos().stream()
                    .filter(p -> p.getCliente().getRut().equals(cliente.getRut()))
                    .toList();

            double total = delCliente.stream()
                    .mapToDouble(ProductoPedido::calcularCostoProducto)
                    .sum();

            NumberFormat clp = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));
            lblTotalCliente.setText(delCliente.size() + " producto(s) — Total a pagar: $"
                    + clp.format(Math.round(total)));
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }
    private void cargarClientes() {
        try {
            var clientes = FXCollections.observableArrayList(clienteDAO.listarTodos());
            tablaClientes.setItems(clientes);
            cmbCliente.setItems(clientes);         // el mismo listado alimenta el combo de productos
        }
        catch (PersistenciaException ex)
        {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onAgregarCliente() {
        if (tablaClientes.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un cliente seleccionado. Pulsa Limpiar para ingresar uno nuevo.");
            return;
        }
        try {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombre.getText(),
                    txtTelefono.getText(), txtCorreo.getText());
            if (clienteDAO.existe(nuevo.getRut())) {
                mostrarError("Ya existe un cliente con ese RUT.");
                return;
            }
            clienteDAO.insertar(nuevo);
            cargarClientes();
            onLimpiarCliente();
        } catch (IllegalArgumentException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onActualizarCliente() {
        Cliente sel = tablaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un cliente de la tabla."); return; }
        try {
            Cliente modificado = new Cliente(sel.getRut(), txtNombre.getText(),
                    txtTelefono.getText(), txtCorreo.getText());
            clienteDAO.actualizar(modificado);
            cargarClientes();
            onLimpiarCliente();
        } catch (IllegalArgumentException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onEliminarCliente() {
        Cliente sel = tablaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un cliente de la tabla."); return; }
        if (!confirmar("¿Eliminar a " + sel.getNombreCompleto() + "?")) return;
        try {
            clienteDAO.eliminar(sel.getRut());
            cargarClientes();
            onLimpiarCliente();
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onLimpiarCliente() {
        tablaClientes.getSelectionModel().clearSelection();
        txtRut.clear(); txtNombre.clear(); txtTelefono.clear(); txtCorreo.clear();
        txtRut.setDisable(false);
    }

    //  PRODUCTOS

    private void configurarProductos() {
        colIdProd.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipoProd.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colNombreProd.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecioProd.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colPlataformaProd.setCellValueFactory(new PropertyValueFactory<>("plataforma"));
        colEstadoProd.setCellValueFactory(new PropertyValueFactory<>("estadoActual"));
        colCostoProd.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularCostoProducto()));
        colClienteProd.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Videojuego", "Consola", "Periferico"));
        cmbFiltroTipo.setValue("Todos");
        cmbTipo.setItems(FXCollections.observableArrayList("Videojuego", "Consola", "Periferico"));
        cmbPlataforma.setItems(FXCollections.observableArrayList("PlayStation", "Xbox", "Nintendo", "PC"));
        cmbFormato.setItems(FXCollections.observableArrayList("Físico", "Digital"));
        cmbClasificacion.setItems(FXCollections.observableArrayList("E", "T", "M"));
        cmbConexion.setItems(FXCollections.observableArrayList("Cableado", "Inalámbrico", "Bluetooth"));

        cmbCliente.setConverter(new StringConverter<>() {
            @Override public String toString(Cliente c) {
                return c == null ? "" : c.getNombreCompleto() + " (" + c.getRut() + ")";
            }
            @Override public Cliente fromString(String s) { return null; }
        });

        cmbTipo.valueProperty().addListener((obs, ant, tipo) -> mostrarCamposPorTipo(tipo));
        mostrarCamposPorTipo(null);

        // Al seleccionar un producto, se llena el formulario
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, ant, p) -> {
            if (p != null) llenarFormulario(p);
        });

        cmbFiltroTipo.valueProperty().addListener((obs, ant, nuevoFiltro) -> {
            if (nuevoFiltro != null) {
                cargarProductos();
            }
        });
    }

    private void mostrarCamposPorTipo(String tipo) {
        mostrar(boxVideojuego, "Videojuego".equals(tipo));
        mostrar(boxConsola, "Consola".equals(tipo));
        mostrar(boxPeriferico, "Periferico".equals(tipo));
    }

    private void mostrar(HBox caja, boolean visible) {
        caja.setVisible(visible);
        caja.setManaged(visible);
    }

    private void llenarFormulario(ProductoPedido p) {
        txtIdProducto.setText(p.getId());
        txtNombreProducto.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecioBase()));
        cmbPlataforma.setValue(p.getPlataforma());
        cmbCliente.setValue(p.getCliente());
        cmbTipo.setValue(p.getTipo());

        if (p instanceof Videojuego v) {
            cmbFormato.setValue(v.getFormato());
            cmbClasificacion.setValue(String.valueOf(v.getClasificacionEdad()));
        } else if (p instanceof Consola c) {
            txtCapacidad.setText(String.valueOf(c.getCapacidad()));
            chkControl.setSelected(c.isControlAdicional());
        } else if (p instanceof Periferico per) {
            cmbConexion.setValue(per.getTipoConexion());
            txtGarantia.setText(String.valueOf(per.getMesesGarantiaExtendida()));
        }

        //no se pueden modificar estos datos
        txtIdProducto.setDisable(true);
        cmbTipo.setDisable(true);
        cmbCliente.setDisable(true);
    }

    private void cargarProductos() {
        try {
            String texto = txtBuscar.getText();
            String tipo = cmbFiltroTipo.getValue();
            tablaProductos.setItems(FXCollections.observableArrayList(
                    productoDAO.buscarYFiltrar(texto, tipo)));
            actualizarTotalCliente(tablaClientes.getSelectionModel().getSelectedItem());
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onSeleccionTipo()
    {
        String tipo = cmbTipo.getValue();

        switch (tipo)
        {
            case "Videojuego":
                txtIdProducto.setPromptText("JUE-XXXX");
                break;
            case "Consola":
                txtIdProducto.setPromptText("CON-XXXX");
                break;
            case "Periferico":
                txtIdProducto.setPromptText("PER-XXXX");
                break;
            default:
                txtIdProducto.setPromptText("Seleccione Tipo");
                break;
        }
    }

    @FXML
    private void onEtiquetaDespacho() {
        ProductoPedido sel = tablaProductos.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un producto de la tabla."); return; }

        if (sel instanceof Embalable e) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION);
            alerta.setTitle("Etiqueta de despacho");
            alerta.setHeaderText("Producto " + sel.getId() + " - " + sel.getNombre());
            alerta.setContentText(e.generarEtiquetaDespacho());
            alerta.showAndWait();
        }
    }
    @FXML
    private void onBuscarProducto() {
        cargarProductos();
    }

    @FXML
    private void onLimpiarFiltro() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue("Todos");
        cargarProductos();
    }

    @FXML
    private void onAgregarProducto() {
        if (tablaProductos.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un producto seleccionado. Pulsa Limpiar para ingresar uno nuevo.");
            return;
        }
        Cliente cliente = cmbCliente.getValue();
        String tipo = cmbTipo.getValue();
        if (cliente == null || tipo == null) {
            mostrarError("Selecciona el cliente y el tipo de producto.");
            return;
        }
        try {
            String nombre = txtNombreProducto.getText();
            int precio = Integer.parseInt(txtPrecio.getText().trim());
            String plataforma = cmbPlataforma.getValue();

            ProductoPedido p;
            switch (tipo) {
                case "Videojuego" -> {
                    if (cmbFormato.getValue() == null || cmbClasificacion.getValue() == null) {
                        mostrarError("Completa formato y clasificación.");
                        return;
                    }
                    p = new Videojuego(nombre, precio, plataforma, cliente,
                            cmbFormato.getValue(), cmbClasificacion.getValue().charAt(0));
                }
                case "Consola" -> p = new Consola(nombre, precio, plataforma, cliente,
                        Integer.parseInt(txtCapacidad.getText().trim()), chkControl.isSelected());
                default -> {
                    if (cmbConexion.getValue() == null) {
                        mostrarError("Selecciona el tipo de conexión.");
                        return;
                    }
                    p = new Periferico(nombre, precio, plataforma, cliente,
                            cmbConexion.getValue(), Integer.parseInt(txtGarantia.getText().trim()));
                }
            }

            p.setId(txtIdProducto.getText());
            if (productoDAO.existe(p.getId())) {
                mostrarError("Ya existe un producto con ese código.");
                return;
            }
            productoDAO.insertar(p);
            cargarProductos();
            onLimpiarProducto();
        } catch (IllegalArgumentException | PersistenciaException ex) {   // incluye NumberFormatException
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onActualizarProducto() {
        ProductoPedido sel = tablaProductos.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un producto de la tabla."); return; }
        try {
            // Los setters del modelo validan cada dato
            sel.setNombre(txtNombreProducto.getText());
            sel.setPrecioBase(Integer.parseInt(txtPrecio.getText().trim()));
            sel.setPlataforma(cmbPlataforma.getValue());

            if (sel instanceof Videojuego v) {
                v.setFormato(cmbFormato.getValue());
                v.setClasificacionEdad(cmbClasificacion.getValue().charAt(0));
            } else if (sel instanceof Consola c) {
                c.setCapacidad(Integer.parseInt(txtCapacidad.getText().trim()));
                c.setControlAdicional(chkControl.isSelected());
            } else if (sel instanceof Periferico per) {
                per.setTipoConexion(cmbConexion.getValue());
                per.setMesesGarantiaExtendida(Integer.parseInt(txtGarantia.getText().trim()));
            }

            productoDAO.actualizar(sel);
            cargarProductos();
            onLimpiarProducto();
        } catch (IllegalArgumentException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
            cargarProductos();   // si falló a la mitad, se vuelve a leer lo que hay en MySQL
        }
    }

    @FXML
    private void onSiguienteEstado() {
        ProductoPedido sel = tablaProductos.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un producto de la tabla."); return; }
        try {
            sel.siguienteEstado();   // avanza el objeto (lanza error si ya está ENTREGADO)
            productoDAO.actualizarEstado(sel.getId(), sel.getEstadoActual());
            cargarProductos();
        } catch (IllegalStateException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
            cargarProductos();
        }
    }

    @FXML
    private void onEliminarProducto() {
        ProductoPedido sel = tablaProductos.getSelectionModel().getSelectedItem();
        if (sel == null) { mostrarError("Selecciona un producto de la tabla."); return; }
        if (!confirmar("¿Eliminar el producto " + sel.getId() + "?")) return;
        try {
            productoDAO.eliminar(sel.getId());
            cargarProductos();
            onLimpiarProducto();
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onLimpiarProducto() {
        tablaProductos.getSelectionModel().clearSelection();
        txtIdProducto.clear(); txtNombreProducto.clear(); txtPrecio.clear();
        txtCapacidad.clear(); txtGarantia.clear();
        cmbPlataforma.setValue(null); cmbCliente.setValue(null); cmbTipo.setValue(null);
        cmbFormato.setValue(null); cmbClasificacion.setValue(null); cmbConexion.setValue(null);
        chkControl.setSelected(false);
        txtIdProducto.setDisable(false);
        cmbTipo.setDisable(false);
        cmbCliente.setDisable(false);
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private boolean confirmar(String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}