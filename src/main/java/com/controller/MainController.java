package com.controller;

import com.dao.IClienteDAO;
import com.dao.PersistenciaException;
import com.model.Cliente;
import com.service.ImpDAOClienteMySQL;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private final IClienteDAO clienteDAO = new ImpDAOClienteMySQL();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        cargarClientes();
    }

    private void cargarClientes() {
        try {
            tablaClientes.setItems(FXCollections.observableArrayList(clienteDAO.listarTodos()));
        } catch (PersistenciaException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }
}