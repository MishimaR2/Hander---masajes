module com.example.hander {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.hander to javafx.fxml;
    opens com.example.hander.controller to javafx.fxml;
    exports com.example.hander;
}