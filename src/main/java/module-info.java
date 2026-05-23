module com.example.studentmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql; // <-- CRITICAL: Gives your project access to JDBC/PostgreSQL

    requires org.controlsfx.controls;
    requires com.almasb.fxgl.all;

    opens com.example.studentmanagementsystem to javafx.fxml;
    exports com.example.studentmanagementsystem;
}