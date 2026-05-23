package com.example.studentmanagementsystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class HelloController {
    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private TextField txtYear; // Updated to TextField
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, String> colYear;

    private ObservableList<Student> list = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    @FXML
    public void initialize() {
        conn = DBConnection.connect();

        if (conn == null) {
            System.err.println("ALERT: Database connection failed!");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Connection Error");
            alert.setHeaderText("PostgreSQL Connection Failed");
            alert.setContentText("Could not connect to your database. Please verify your settings.");
            alert.showAndWait();
            return;
        }

        // Map TableColumns to Student class properties
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        loadData();

        // Listen for row selections to fill text input forms directly
        table.setOnMouseClicked(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                selectedId = s.getId();
                txtName.setText(s.getName());
                txtCourse.setText(s.getCourse());
                txtYear.setText(s.getYearLevel()); // Injects string text straight into form
            }
        });
    }

    // READ operation
    private void loadData() {
        list.clear();
        try {
            String query = "SELECT * FROM students";
            ResultSet rs = conn.createStatement().executeQuery(query);
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year_level")
                ));
            }
            table.setItems(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // INSERT operation
    @FXML
    private void addStudent() {
        if (txtName.getText().isEmpty() || txtCourse.getText().isEmpty() || txtYear.getText().isEmpty()) {
            return;
        }
        try {
            String query = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, txtName.getText());
            pst.setString(2, txtCourse.getText());
            pst.setString(3, txtYear.getText()); // Extracted text string
            pst.executeUpdate();

            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // UPDATE operation
    @FXML
    private void updateStudent() {
        if (selectedId == -1) return;
        try {
            String query = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, txtName.getText());
            pst.setString(2, txtCourse.getText());
            pst.setString(3, txtYear.getText()); // Extracted updated text string
            pst.setInt(4, selectedId);
            pst.executeUpdate();

            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE operation
    @FXML
    private void deleteStudent() {
        if (selectedId == -1) return;
        try {
            String query = "DELETE FROM students WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, selectedId);
            pst.executeUpdate();

            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CLEAR fields operation
    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        txtYear.clear(); // Clears text field
        selectedId = -1;
    }
}