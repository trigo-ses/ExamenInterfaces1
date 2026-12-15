module org.example.exameninterfaces {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.exameninterfaces to javafx.fxml;
    exports org.example.exameninterfaces;
}