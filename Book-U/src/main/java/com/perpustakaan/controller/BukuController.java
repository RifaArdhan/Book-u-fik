package com.perpustakaan.controller;

import javafx.animation.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.effect.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.util.Duration;
import com.perpustakaan.model.Buku;
import com.perpustakaan.database.DatabaseHelper;
import java.sql.*;

public class BukuController {
    
    private StackPane view;
    private TableView<Buku> table;
    private ObservableList<Buku> bukuList;
    
    private TextField txtKodeBuku, txtJudul, txtPengarang, txtPenerbit, txtTahun, txtStok;
    private Button btnTambah, btnUpdate, btnHapus, btnClear;
    
    public BukuController() {
        view = new StackPane();
        view.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f0c29, #302b63, #24243e);");
        
        createView();
        loadBukuData();
        
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fillFormWithSelectedBuku(newVal);
            }
        });
    }
    
    private void createView() {
        // Particle background
        Pane particleLayer = createParticleBackground();
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        VBox mainContent = new VBox(30);
        mainContent.setPadding(new Insets(40));
        mainContent.setMaxWidth(1200);
        mainContent.setAlignment(Pos.TOP_CENTER);
        
        // Header
        VBox header = createHeader();
        
        // Form card dengan glassmorphism
        VBox formCard = createFormCard();
        
        // Button bar
        HBox buttonBar = createButtonBar();
        
        // Table card
        VBox tableCard = createTableCard();
        
        mainContent.getChildren().addAll(header, formCard, buttonBar, tableCard);
        
        HBox centerBox = new HBox(mainContent);
        centerBox.setAlignment(Pos.TOP_CENTER);
        scrollPane.setContent(centerBox);
        
        view.getChildren().addAll(particleLayer, scrollPane);
        
        // Fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), mainContent);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    
    private Pane createParticleBackground() {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);
        
        for (int i = 0; i < 15; i++) {
            Circle particle = new Circle(Math.random() * 3 + 1);
            particle.setFill(Color.rgb(100, 150, 255, 0.3));
            
            particle.setLayoutX(Math.random() * 1400);
            particle.setLayoutY(Math.random() * 1000);
            
            Glow glow = new Glow(0.8);
            particle.setEffect(glow);
            
            TranslateTransition tt = new TranslateTransition(
                Duration.millis(3000 + Math.random() * 4000), particle
            );
            tt.setByY(-100 - Math.random() * 200);
            tt.setByX((Math.random() - 0.5) * 100);
            tt.setCycleCount(Timeline.INDEFINITE);
            tt.setAutoReverse(true);
            tt.play();
            
            FadeTransition ft = new FadeTransition(Duration.millis(2000), particle);
            ft.setFromValue(0.2);
            ft.setToValue(0.8);
            ft.setCycleCount(Timeline.INDEFINITE);
            ft.setAutoReverse(true);
            ft.play();
            
            pane.getChildren().add(particle);
        }
        
        return pane;
    }
    
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 20, 0));
        
        Label title = new Label("📚 MANAJEMEN DATA BUKU");
        title.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 32px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(100, 150, 255, 0.8), 20, 0, 0, 0);"
        );
        
        Label subtitle = new Label("Kelola Database Buku Perpustakaan");
        subtitle.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
            "-fx-font-size: 14px;"
        );
        
        header.getChildren().addAll(title, subtitle);
        return header;
    }
    
    private VBox createFormCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(30));
        card.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.08); " +
            "-fx-background-radius: 20; " +
            "-fx-border-color: rgba(255, 255, 255, 0.18); " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 20; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 25, 0, 0, 10);"
        );
        
        Label formTitle = new Label("📝 FORM DATA BUKU");
        formTitle.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold;"
        );
        
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(20, 0, 0, 0));
        
        // Row 1
        grid.add(createLabel("Kode Buku"), 0, 0);
        txtKodeBuku = createTextField("Masukkan kode buku");
        grid.add(txtKodeBuku, 1, 0);
        
        grid.add(createLabel("Judul"), 2, 0);
        txtJudul = createTextField("Masukkan judul buku");
        grid.add(txtJudul, 3, 0);
        
        // Row 2
        grid.add(createLabel("Pengarang"), 0, 1);
        txtPengarang = createTextField("Masukkan pengarang");
        grid.add(txtPengarang, 1, 1);
        
        grid.add(createLabel("Penerbit"), 2, 1);
        txtPenerbit = createTextField("Masukkan penerbit");
        grid.add(txtPenerbit, 3, 1);
        
        // Row 3
        grid.add(createLabel("Tahun Terbit"), 0, 2);
        txtTahun = createTextField("Masukkan tahun");
        grid.add(txtTahun, 1, 2);
        
        grid.add(createLabel("Stok"), 2, 2);
        txtStok = createTextField("Masukkan stok");
        grid.add(txtStok, 3, 2);
        
        card.getChildren().addAll(formTitle, grid);
        return card;
    }
    
    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.8); " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold;"
        );
        return label;
    }
    
    private TextField createTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1); " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 1; " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
            "-fx-padding: 5 15 5 15; " +
            "-fx-font-size: 13px;"
        );
        
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.15); " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: rgba(102, 126, 234, 0.8); " +
                    "-fx-border-radius: 10; " +
                    "-fx-border-width: 2; " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-padding: 5 15 5 15; " +
                    "-fx-font-size: 13px; " +
                    "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.4), 10, 0, 0, 0);"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.1); " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                    "-fx-border-radius: 10; " +
                    "-fx-border-width: 1; " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-padding: 5 15 5 15; " +
                    "-fx-font-size: 13px;"
                );
            }
        });
        
        return field;
    }
    
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(15);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(10, 0, 10, 0));
        
        btnTambah = createActionButton("➕ TAMBAH", "#00E676", "#00C853");
        btnTambah.setOnAction(e -> tambahBuku());
        
        btnUpdate = createActionButton("✏️ UPDATE", "#2196F3", "#1976D2");
        btnUpdate.setOnAction(e -> updateBuku());
        
        btnHapus = createActionButton("🗑️ HAPUS", "#F44336", "#D32F2F");
        btnHapus.setOnAction(e -> hapusBuku());
        
        btnClear = createActionButton("🔄 CLEAR", "#9E9E9E", "#757575");
        btnClear.setOnAction(e -> clearForm());
        
        buttonBar.getChildren().addAll(btnTambah, btnUpdate, btnHapus, btnClear);
        return buttonBar;
    }
    
    private Button createActionButton(String text, String color1, String color2) {
        Button btn = new Button(text);
        btn.setPrefHeight(45);
        btn.setPrefWidth(150);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + color1 + ", " + color2 + "); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 12; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, " + color1 + "80, 15, 0, 0, 5);"
        );
        
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), btn);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right, " + color2 + ", " + color1 + "); " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, " + color1 + ", 20, 0, 0, 8);"
            );
        });
        
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right, " + color1 + ", " + color2 + "); " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, " + color1 + "80, 15, 0, 0, 5);"
            );
        });
        
        return btn;
    }
    
    private VBox createTableCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.08); " +
            "-fx-background-radius: 20; " +
            "-fx-border-color: rgba(255, 255, 255, 0.18); " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 20; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 25, 0, 0, 10);"
        );
        
        Label tableTitle = new Label("📊 DATA BUKU");
        tableTitle.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold;"
        );
        
        table = createTable();
        
        card.getChildren().addAll(tableTitle, table);
        return card;
    }
    
    private TableView<Buku> createTable() {
        TableView<Buku> tbl = new TableView<>();
        tbl.setPrefHeight(350);
        tbl.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.1); " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 10;"
        );
        
        // Custom table styling
        tbl.setRowFactory(tv -> {
            TableRow<Buku> row = new TableRow<>();
            row.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-text-fill: white;");
            
            row.setOnMouseEntered(e -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: rgba(102, 126, 234, 0.3); -fx-text-fill: white;");
                }
            });
            
            row.setOnMouseExited(e -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-text-fill: white;");
                }
            });
            
            return row;
        });
        
        TableColumn<Buku, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);
        styleColumn(colId);
        
        TableColumn<Buku, String> colKode = new TableColumn<>("Kode");
        colKode.setCellValueFactory(new PropertyValueFactory<>("kodeBuku"));
        colKode.setPrefWidth(100);
        styleColumn(colKode);
        
        TableColumn<Buku, String> colJudul = new TableColumn<>("Judul");
        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colJudul.setPrefWidth(250);
        styleColumn(colJudul);
        
        TableColumn<Buku, String> colPengarang = new TableColumn<>("Pengarang");
        colPengarang.setCellValueFactory(new PropertyValueFactory<>("pengarang"));
        colPengarang.setPrefWidth(180);
        styleColumn(colPengarang);
        
        TableColumn<Buku, String> colPenerbit = new TableColumn<>("Penerbit");
        colPenerbit.setCellValueFactory(new PropertyValueFactory<>("penerbit"));
        colPenerbit.setPrefWidth(180);
        styleColumn(colPenerbit);
        
        TableColumn<Buku, Integer> colTahun = new TableColumn<>("Tahun");
        colTahun.setCellValueFactory(new PropertyValueFactory<>("tahunTerbit"));
        colTahun.setPrefWidth(80);
        styleColumn(colTahun);
        
        TableColumn<Buku, Integer> colStok = new TableColumn<>("Stok");
        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
        colStok.setPrefWidth(70);
        styleColumn(colStok);
        
        tbl.getColumns().addAll(colId, colKode, colJudul, colPengarang, colPenerbit, colTahun, colStok);
        
        return tbl;
    }
    
    private <T> void styleColumn(TableColumn<Buku, T> column) {
        column.setStyle(
            "-fx-background-color: rgba(102, 126, 234, 0.2); " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER;"
        );
    }
    
    private void loadBukuData() {
        bukuList = FXCollections.observableArrayList();
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buku")) {
            
            while (rs.next()) {
                Buku buku = new Buku(
                    rs.getInt("id"),
                    rs.getString("kode_buku"),
                    rs.getString("judul"),
                    rs.getString("pengarang"),
                    rs.getString("penerbit"),
                    rs.getInt("tahun_terbit"),
                    rs.getInt("stok")
                );
                bukuList.add(buku);
            }
            
        } catch (SQLException e) {
            showAlert("Error", "Gagal memuat data buku: " + e.getMessage());
        }
        
        table.setItems(bukuList);
    }
    
    private void tambahBuku() {
        if (!validateInput()) return;
        
        String sql = "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, txtKodeBuku.getText());
            pstmt.setString(2, txtJudul.getText());
            pstmt.setString(3, txtPengarang.getText());
            pstmt.setString(4, txtPenerbit.getText());
            pstmt.setInt(5, Integer.parseInt(txtTahun.getText()));
            pstmt.setInt(6, Integer.parseInt(txtStok.getText()));
            
            pstmt.executeUpdate();
            showAlert("Sukses", "✅ Buku berhasil ditambahkan!");
            loadBukuData();
            clearForm();
            
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal menambahkan buku: " + e.getMessage());
        }
    }
    
    private void updateBuku() {
        Buku selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Peringatan", "⚠️ Pilih buku yang akan diupdate!");
            return;
        }
        
        if (!validateInput()) return;
        
        String sql = "UPDATE buku SET kode_buku=?, judul=?, pengarang=?, penerbit=?, tahun_terbit=?, stok=? WHERE id=?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, txtKodeBuku.getText());
            pstmt.setString(2, txtJudul.getText());
            pstmt.setString(3, txtPengarang.getText());
            pstmt.setString(4, txtPenerbit.getText());
            pstmt.setInt(5, Integer.parseInt(txtTahun.getText()));
            pstmt.setInt(6, Integer.parseInt(txtStok.getText()));
            pstmt.setInt(7, selected.getId());
            
            pstmt.executeUpdate();
            showAlert("Sukses", "✅ Buku berhasil diupdate!");
            loadBukuData();
            clearForm();
            
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal mengupdate buku: " + e.getMessage());
        }
    }
    
    private void hapusBuku() {
        Buku selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Peringatan", "⚠️ Pilih buku yang akan dihapus!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi");
        confirm.setHeaderText("Hapus Buku");
        confirm.setContentText("Yakin ingin menghapus buku ini?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM buku WHERE id=?";
            
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, selected.getId());
                pstmt.executeUpdate();
                showAlert("Sukses", "✅ Buku berhasil dihapus!");
                loadBukuData();
                clearForm();
                
            } catch (SQLException e) {
                showAlert("Error", "❌ Gagal menghapus buku: " + e.getMessage());
            }
        }
    }
    
    private void fillFormWithSelectedBuku(Buku buku) {
        txtKodeBuku.setText(buku.getKodeBuku());
        txtJudul.setText(buku.getJudul());
        txtPengarang.setText(buku.getPengarang());
        txtPenerbit.setText(buku.getPenerbit());
        txtTahun.setText(String.valueOf(buku.getTahunTerbit()));
        txtStok.setText(String.valueOf(buku.getStok()));
    }
    
    private void clearForm() {
        txtKodeBuku.clear();
        txtJudul.clear();
        txtPengarang.clear();
        txtPenerbit.clear();
        txtTahun.clear();
        txtStok.clear();
        table.getSelectionModel().clearSelection();
    }
    
    private boolean validateInput() {
        if (txtKodeBuku.getText().isEmpty() || txtJudul.getText().isEmpty() || 
            txtPengarang.getText().isEmpty() || txtPenerbit.getText().isEmpty() ||
            txtTahun.getText().isEmpty() || txtStok.getText().isEmpty()) {
            showAlert("Peringatan", "⚠️ Semua field harus diisi!");
            return false;
        }
        
        try {
            Integer.parseInt(txtTahun.getText());
            Integer.parseInt(txtStok.getText());
        } catch (NumberFormatException e) {
            showAlert("Peringatan", "⚠️ Tahun dan Stok harus berupa angka!");
            return false;
        }
        
        return true;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public Node getView() {
        return view;
    }
    
    public void refresh() {
        loadBukuData();
    }
}