package com.example.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.example.dao.ReportDAO;
import com.example.models.Product;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ReportController {

    @FXML private Label totalProductsLabel;
    @FXML private Label totalQuantityLabel;
    @FXML private Label totalValueLabel;

    @FXML private Label expiringCountLabel;
    @FXML private TableView<Product> expiringTable;
    @FXML private TableColumn<Product, String> expName;
    @FXML private TableColumn<Product, String> expCategory;
    @FXML private TableColumn<Product, Integer> expQuantity;
    @FXML private TableColumn<Product, LocalDate> expDate;
    @FXML private TableColumn<Product, String> expDays;

    @FXML private Label lowStockCountLabel;
    @FXML private TableView<Product> lowStockTable;
    @FXML private TableColumn<Product, String> lowName;
    @FXML private TableColumn<Product, String> lowCategory;
    @FXML private TableColumn<Product, Integer> lowQuantity;
    @FXML private TableColumn<Product, Integer> lowThreshold;
    @FXML private TableColumn<Product, String> lowSupplier;

    private final ReportDAO reportDAO = new ReportDAO();

    @FXML
    public void initialize() {
        // ----- Нийт тооллого -----
        ReportDAO.Summary s = reportDAO.getSummary();
        totalProductsLabel.setText(String.valueOf(s.totalProducts));
        totalQuantityLabel.setText(String.valueOf(s.totalQuantity));
        totalValueLabel.setText(String.format("%,.0f", s.totalValue));

        // ----- Хугацаа дуусах -----
        expName.setCellValueFactory(new PropertyValueFactory<>("name"));
        expCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        expQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        expDate.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        expDays.setCellValueFactory(c -> {
            LocalDate exp = c.getValue().getExpiryDate();
            if (exp == null) return new ReadOnlyStringWrapper("");
            long d = ChronoUnit.DAYS.between(LocalDate.now(), exp);
            return new ReadOnlyStringWrapper(d < 0 ? "дууссан" : String.valueOf(d));
        });
        expiringTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null || p.getExpiryDate() == null) { setStyle(""); return; }
                long d = ChronoUnit.DAYS.between(LocalDate.now(), p.getExpiryDate());
                if (d < 0) setStyle("-fx-background-color: #ffcccc;");
                else if (d <= 7) setStyle("-fx-background-color: #fff0b3;");
                else setStyle("");
            }
        });
        List<Product> expiring = reportDAO.getExpiringSoon(30);
        expiringTable.setItems(FXCollections.observableArrayList(expiring));
        expiringCountLabel.setText(expiring.size() + " бараа хугацаа дуусах гэж байна.");

        // ----- Дутагдалтай -----
        lowName.setCellValueFactory(new PropertyValueFactory<>("name"));
        lowCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        lowQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        lowThreshold.setCellValueFactory(new PropertyValueFactory<>("lowStockThreshold"));
        lowSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        List<Product> low = reportDAO.getLowStock();
        lowStockTable.setItems(FXCollections.observableArrayList(low));
        lowStockCountLabel.setText(low.size() + " бараа дутагдалтай байна.");
    }

    @FXML
    private void handleClose() {
        ((Stage) totalProductsLabel.getScene().getWindow()).close();
    }
}