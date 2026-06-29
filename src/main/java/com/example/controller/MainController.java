package com.example.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.example.dao.CategoryDAO;
import com.example.dao.ProductDAO;
import com.example.dao.StockDAO;
import com.example.dao.SupplierDAO;
import com.example.models.Category;
import com.example.models.Product;
import com.example.models.Supplier;
import com.example.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {

    @FXML private Label userLabel;
    @FXML private Label messageLabel;

    // Барааны форм
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private TextField lowStockField;
    @FXML private DatePicker expiryPicker;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private ComboBox<Supplier> supplierCombo;

    // Хайлт ба шүүлт
    @FXML private TextField searchField;
    @FXML private ComboBox<Category> filterCategoryCombo;

    // Агуулахын хөдөлгөөн
    @FXML private TextField movementQtyField;
    @FXML private TextField movementNoteField;

    // Хүснэгт
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQuantity;
    @FXML private TableColumn<Product, LocalDate> colExpiry;
    @FXML private TableColumn<Product, String> colSupplier;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final StockDAO stockDAO = new StockDAO();

    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private FilteredList<Product> filtered;

    @FXML
    public void initialize() {
        if (SessionManager.getUser() != null) {
            userLabel.setText("Хэрэглэгч: " + SessionManager.getUser().getFullName()
                + " (" + SessionManager.getUser().getRole() + ")");
        }

        // Багана → модель
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colExpiry.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));

        // Бага үлдэгдэлтэй тоог улаанаар
        colQuantity.setCellFactory(col -> new TableCell<Product, Integer>() {
            @Override protected void updateItem(Integer qty, boolean empty) {
                super.updateItem(qty, empty);
                if (empty || qty == null) { setText(null); setStyle(""); return; }
                setText(String.valueOf(qty));
                Product p = (getTableRow() == null) ? null : (Product) getTableRow().getItem();
                if (p != null && qty <= p.getLowStockThreshold())
                    setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                else setStyle("");
            }
        });

        // Хугацаагаар мөрийг өнгөөр
        productTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null || p.getExpiryDate() == null) { setStyle(""); return; }
                long days = ChronoUnit.DAYS.between(LocalDate.now(), p.getExpiryDate());
                if (days < 0) setStyle("-fx-background-color: #ffcccc;");        // дууссан
                else if (days <= 7) setStyle("-fx-background-color: #fff0b3;");  // удахгүй
                else setStyle("");
            }
        });

        // Ангиллыг нэг удаа татаж форм + шүүлтэд хуваан ашиглах
        List<Category> cats = categoryDAO.getAll();
        categoryCombo.setItems(FXCollections.observableArrayList(cats));

        ObservableList<Category> filterCats = FXCollections.observableArrayList();
        filterCats.add(new Category(-1, "— Бүгд —"));   // "Бүгд" сонголт
        filterCats.addAll(cats);
        filterCategoryCombo.setItems(filterCats);
        filterCategoryCombo.getSelectionModel().selectFirst();

        supplierCombo.setItems(FXCollections.observableArrayList(supplierDAO.getAll()));

        // Шүүсэн жагсаалтыг хүснэгтэд
        filtered = new FilteredList<>(products, p -> true);
        productTable.setItems(filtered);

        // Хайлт/шүүлтийн өөрчлөлт
        searchField.textProperty().addListener((o, a, b) -> applyFilter());
        filterCategoryCombo.valueProperty().addListener((o, a, b) -> applyFilter());

        // Мөр сонгоход форм дүүргэх
        productTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> { if (sel != null) fillForm(sel); });

        loadProducts();
    }

    // Нэрээр хайх + ангиллаар шүүх
    private void applyFilter() {
        String q = (searchField.getText() == null) ? "" : searchField.getText().trim().toLowerCase();
        Category fc = filterCategoryCombo.getValue();
        Integer catId = (fc != null && fc.getId() > 0) ? fc.getId() : null;

        filtered.setPredicate(p -> {
            boolean nameOk = q.isEmpty() || p.getName().toLowerCase().contains(q);
            boolean catOk = (catId == null) || p.getCategoryId() == catId;
            return nameOk && catOk;
        });
    }

    @FXML
    private void handleClearFilter() {
        searchField.clear();
        filterCategoryCombo.getSelectionModel().selectFirst();
        applyFilter();
    }

    private void loadProducts() { products.setAll(productDAO.getAll()); }

    private void fillForm(Product p) {
        nameField.setText(p.getName());
        priceField.setText(String.valueOf(p.getPrice()));
        quantityField.setText(String.valueOf(p.getQuantity()));
        lowStockField.setText(String.valueOf(p.getLowStockThreshold()));
        expiryPicker.setValue(p.getExpiryDate());
        selectById(categoryCombo, p.getCategoryId());
        selectById(supplierCombo, p.getSupplierId());
    }

    private void selectById(ComboBox<?> combo, int id) {
        for (Object o : combo.getItems()) {
            int oid = (o instanceof Category) ? ((Category) o).getId() : ((Supplier) o).getId();
            if (oid == id) { ((ComboBox<Object>) combo).setValue(o); return; }
        }
        combo.setValue(null);
    }

    // ---------- CRUD ----------

    @FXML
    private void handleAdd() {
        if (!validate()) return;
        boolean ok = productDAO.insert(
            nameField.getText().trim(),
            categoryCombo.getValue().getId(),
            Double.parseDouble(priceField.getText().trim()),
            Integer.parseInt(quantityField.getText().trim()),
            expiryPicker.getValue(),
            supplierCombo.getValue().getId(),
            parseOr(lowStockField.getText().trim(), 10));
        if (ok) { showMsg("Бараа нэмэгдлээ.", true); loadProducts(); handleClear(); }
        else showMsg("Нэмэхэд алдаа гарлаа.", false);
    }

    @FXML
    private void handleUpdate() {
        Product sel = productTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showMsg("Засах барааг хүснэгтээс сонго.", false); return; }
        if (!validate()) return;
        boolean ok = productDAO.update(
            sel.getId(),
            nameField.getText().trim(),
            categoryCombo.getValue().getId(),
            Double.parseDouble(priceField.getText().trim()),
            Integer.parseInt(quantityField.getText().trim()),
            expiryPicker.getValue(),
            supplierCombo.getValue().getId(),
            parseOr(lowStockField.getText().trim(), 10));
        if (ok) { showMsg("Бараа засагдлаа.", true); loadProducts(); handleClear(); }
        else showMsg("Засахад алдаа гарлаа.", false);
    }

    @FXML
    private void handleDelete() {
        Product sel = productTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showMsg("Устгах барааг хүснэгтээс сонго.", false); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "'" + sel.getName() + "' барааг устгах уу?", ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                if (productDAO.delete(sel.getId())) {
                    showMsg("Бараа устгагдлаа.", true); loadProducts(); handleClear();
                } else showMsg("Устгахад алдаа гарлаа.", false);
            }
        });
    }

    @FXML
    private void handleClear() {
        nameField.clear(); priceField.clear(); quantityField.clear(); lowStockField.clear();
        expiryPicker.setValue(null);
        categoryCombo.setValue(null); supplierCombo.setValue(null);
        productTable.getSelectionModel().clearSelection();
    }

    // ---------- Агуулах (бараа ирэх / гарах) ----------

    @FXML
    private void handleStockIn()  { doMovement("IN"); }

    @FXML
    private void handleStockOut() { doMovement("OUT"); }

    private void doMovement(String type) {
        Product sel = productTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showMsg("Эхлээд хүснэгтээс бараа сонго.", false); return; }

        int qty;
        try { qty = Integer.parseInt(movementQtyField.getText().trim()); }
        catch (NumberFormatException e) { showMsg("Хөдөлгөөний тоог зөв оруул.", false); return; }
        if (qty <= 0) { showMsg("Тоо 0-ээс их байх ёстой.", false); return; }

        // Гарахад үлдэгдлээс хэтрэхгүй
        if (type.equals("OUT") && qty > sel.getQuantity()) {
            showMsg("Үлдэгдэл хүрэлцэхгүй (одоо: " + sel.getQuantity() + " ширхэг).", false);
            return;
        }

        boolean ok = stockDAO.recordMovement(
            sel.getId(), type, qty, movementNoteField.getText().trim());

        if (ok) {
            int keepId = sel.getId();
            String word = type.equals("IN") ? "орлоо" : "гарлаа";
            showMsg(qty + " ширхэг " + word + ". Үлдэгдэл шинэчлэгдлээ.", true);
            loadProducts();
            movementQtyField.clear();
            movementNoteField.clear();
            reselectById(keepId);   // шинэчилсний дараа мөрийг дахин сонгох
        } else {
            showMsg("Хөдөлгөөн бүртгэхэд алдаа гарлаа.", false);
        }
    }

    private void reselectById(int id) {
        for (Product p : productTable.getItems()) {
            if (p.getId() == id) { productTable.getSelectionModel().select(p); break; }
        }
    }

    // ---------- Тайлан ----------

    @FXML
    private void handleReport() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/report.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Тайлан");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(productTable.getScene().getWindow());
            stage.show();
        } catch (Exception e) {
            showMsg("Тайлан нээхэд алдаа: " + e.getMessage(), false);
            e.printStackTrace();
        }
    }

    // ---------- Гарах ----------

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Системээс гарах уу?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                SessionManager.logout();
                try {
                    Parent root = FXMLLoader.load(getClass().getResource("/com/example/login.fxml"));
                    Stage stage = (Stage) productTable.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Хүнсний дэлгүүр — Нэвтрэх");
                    stage.sizeToScene();
                    stage.centerOnScreen();
                } catch (Exception e) {
                    showMsg("Гарахад алдаа: " + e.getMessage(), false);
                    e.printStackTrace();
                }
            }
        });
    }

    // ---------- Туслах ----------

    private boolean validate() {
        if (nameField.getText().trim().isEmpty()) { showMsg("Нэр оруулна уу.", false); return false; }
        if (categoryCombo.getValue() == null) { showMsg("Ангилал сонгоно уу.", false); return false; }
        if (supplierCombo.getValue() == null) { showMsg("Нийлүүлэгч сонгоно уу.", false); return false; }
        try {
            if (Double.parseDouble(priceField.getText().trim()) < 0
             || Integer.parseInt(quantityField.getText().trim()) < 0) {
                showMsg("Үнэ, тоо сөрөг байж болохгүй.", false); return false;
            }
        } catch (NumberFormatException e) {
            showMsg("Үнэ, тоо хэмжээ зөв тоо байх ёстой.", false); return false;
        }
        return true;
    }

    private int parseOr(String s, int def) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }

    private void showMsg(String text, boolean ok) {
        messageLabel.setStyle(ok ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        messageLabel.setText(text);
    }
}