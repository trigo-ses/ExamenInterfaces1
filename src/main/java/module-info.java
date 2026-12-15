module org.example.exameninterfaces {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.exameninterfaces to javafx.fxml;
    opens org.example.exameninterfaces.controller to javafx.fxml;
    opens org.example.exameninterfaces.Modelo to javafx.fxml;

    exports org.example.exameninterfaces;
    exports org.example.exameninterfaces.controller;
}