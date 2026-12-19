module com.example.ucakrezervasyon {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.ucakrezervasyon to javafx.fxml;
    exports com.example.ucakrezervasyon;
}