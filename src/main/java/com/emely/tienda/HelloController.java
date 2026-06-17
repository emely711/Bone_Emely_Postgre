package com.emely.tienda;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HelloController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;
    @FXML private Label lblMsg;

    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    private ObservableList<Producto> listaProductos;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        listaProductos = FXCollections.observableArrayList();
        tblProductos.setItems(listaProductos);

        mostrar();
    }

    @FXML
    private void guardar() {
        if (txtNombre.getText().isEmpty() || txtPrecio.getText().isEmpty() || txtStock.getText().isEmpty()) {
            lblMsg.setText("Complete todos los campos.");
            lblMsg.setStyle("-fx-text-fill: red;");
            return;
        }

        String sql = "INSERT INTO productos(nombre, precio, stock) VALUES(?, ?, ?)";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, txtNombre.getText());
            ps.setDouble(2, Double.parseDouble(txtPrecio.getText()));
            ps.setInt(3, Integer.parseInt(txtStock.getText()));

            ps.executeUpdate();

            lblMsg.setText("Producto guardado con éxito.");
            lblMsg.setStyle("-fx-text-fill: green;");

            limpiar();
            mostrar();

        } catch (NumberFormatException e) {
            lblMsg.setText("Error: Precio o Stock deben ser números válidos.");
            lblMsg.setStyle("-fx-text-fill: red;");
        } catch (SQLException e) {
            lblMsg.setText("Error al conectar o registrar en la Base de Datos.");
            lblMsg.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    @FXML
    private void mostrar() {
        listaProductos.clear();
        String sql = "SELECT id, nombre, precio, stock FROM productos";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("stock")
                );
                listaProductos.add(p);
            }

        } catch (SQLException e) {
            lblMsg.setText("Error al cargar los registros de la base de datos.");
            lblMsg.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    @FXML
    private void limpiar() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        txtNombre.requestFocus();
    }

    @FXML
    private void salir(ActionEvent event) {
        Button btn = (Button) event.getSource();
        Stage stage = (Stage) btn.getScene().getWindow();
        stage.close();
    }
}