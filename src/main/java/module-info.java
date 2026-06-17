module com.emely.tienda {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.emely.tienda to javafx.fxml;
    exports com.emely.tienda;
}