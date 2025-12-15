package com.perpustakaan.controller;

import javafx.animation.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.effect.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.util.Duration;
import com.perpustakaan.database.DatabaseHelper;
import java.sql.*;
import java.time.LocalDate;

public class PeminjamanController {
    
    private StackPane view;
    private TableView<PeminjamanData> table;
    private ObservableList<PeminjamanData> peminjamanList;
    
    private ComboBox<String> cbBuku, cbAnggota;
    private DatePicker dpTanggalPinjam;
    private Button btnPinjam, btnKembalikan;
    
    public PeminjamanController() {
        view = new StackPane();
        view.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f0c29, #302b63, #24243e);");
        
        createView();
        loadPeminjamanData();
        loadComboBoxData();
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
        
        // Form card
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
        
        Label title = new Label("📖 MANAJEMEN PEMINJAMAN");
        title.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 32px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(100, 150, 255, 0.8), 20, 0, 0, 0);"
        );
        
        Label subtitle = new Label("Kelola Transaksi Peminjaman & Pengembalian Buku");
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
        
        Label formTitle = new Label("📝 FORM PEMINJAMAN BUKU");
        formTitle.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold;"
        );
        
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(20, 0, 0, 0));
        
        // Pilih Buku
        grid.add(createLabel("📚 Pilih Buku"), 0, 0);
        cbBuku = createComboBox();
        cbBuku.setPrefWidth(350);
        grid.add(cbBuku, 1, 0);
        
        // Pilih Anggota
        grid.add(createLabel("👤 Pilih Anggota"), 2, 0);
        cbAnggota = createComboBox();
        cbAnggota.setPrefWidth(350);
        grid.add(cbAnggota, 3, 0);
        
        // Tanggal Pinjam
        grid.add(createLabel("📅 Tanggal Pinjam"), 0, 1);
        dpTanggalPinjam = createDatePicker();
        grid.add(dpTanggalPinjam, 1, 1);
        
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
    
    private ComboBox<String> createComboBox() {
        ComboBox<String> cb = new ComboBox<>();
        cb.setPrefHeight(40);
        cb.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1); " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 1; " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
            "-fx-font-size: 13px;"
        );
        return cb;
    }
    
    private DatePicker createDatePicker() {
        DatePicker dp = new DatePicker(LocalDate.now());
        dp.setPrefHeight(40);
        dp.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1); " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 1; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px;"
        );
        return dp;
    }
    
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(20);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(10, 0, 10, 0));
        
        btnPinjam = createActionButton("📤 PINJAM BUKU", "#00E676", "#00C853");
        btnPinjam.setOnAction(e -> pinjamBuku());
        
        btnKembalikan = createActionButton("📥 KEMBALIKAN BUKU", "#2196F3", "#1976D2");
        btnKembalikan.setOnAction(e -> kembalikanBuku());
        
        buttonBar.getChildren().addAll(btnPinjam, btnKembalikan);
        return buttonBar;
    }
    
    private Button createActionButton(String text, String color1, String color2) {
        Button btn = new Button(text);
        btn.setPrefHeight(50);
        btn.setPrefWidth(200);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + color1 + ", " + color2 + "); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 14px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 15; " +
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
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 15; " +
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
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 15; " +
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
        
        Label tableTitle = new Label("📊 RIWAYAT PEMINJAMAN");
        tableTitle.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold;"
        );
        
        table = createTable();
        
        card.getChildren().addAll(tableTitle, table);
        return card;
    }
    
    private TableView<PeminjamanData> createTable() {
        TableView<PeminjamanData> tbl = new TableView<>();
        tbl.setPrefHeight(350);
        tbl.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.1); " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 10;"
        );
        
        tbl.setRowFactory(tv -> {
            TableRow<PeminjamanData> row = new TableRow<>();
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
        
        TableColumn<PeminjamanData, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().id).asObject());
        colId.setPrefWidth(50);
        styleColumn(colId);
        
        TableColumn<PeminjamanData, String> colBuku = new TableColumn<>("Judul Buku");
        colBuku.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().judulBuku));
        colBuku.setPrefWidth(280);
        styleColumn(colBuku);
        
        TableColumn<PeminjamanData, String> colAnggota = new TableColumn<>("Nama Anggota");
        colAnggota.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().namaAnggota));
        colAnggota.setPrefWidth(200);
        styleColumn(colAnggota);
        
        TableColumn<PeminjamanData, String> colTglPinjam = new TableColumn<>("Tgl Pinjam");
        colTglPinjam.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().tanggalPinjam));
        colTglPinjam.setPrefWidth(120);
        styleColumn(colTglPinjam);
        
        TableColumn<PeminjamanData, String> colTglKembali = new TableColumn<>("Tgl Kembali");
        colTglKembali.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().tanggalKembali));
        colTglKembali.setPrefWidth(120);
        styleColumn(colTglKembali);
        
        TableColumn<PeminjamanData, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().status));
        colStatus.setPrefWidth(120);
        styleColumn(colStatus);
        
        // Custom cell factory for status with badges
        colStatus.setCellFactory(column -> {
            return new TableCell<PeminjamanData, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item.toUpperCase());
                        if ("dipinjam".equals(item)) {
                            setStyle(
                                "-fx-text-fill: #FFD700; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-color: rgba(255, 215, 0, 0.2); " +
                                "-fx-background-radius: 8; " +
                                "-fx-alignment: CENTER;"
                            );
                        } else {
                            setStyle(
                                "-fx-text-fill: #00E676; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-color: rgba(0, 230, 118, 0.2); " +
                                "-fx-background-radius: 8; " +
                                "-fx-alignment: CENTER;"
                            );
                        }
                    }
                }
            };
        });
        
        tbl.getColumns().addAll(colId, colBuku, colAnggota, colTglPinjam, colTglKembali, colStatus);
        
        return tbl;
    }
    
    private <T> void styleColumn(TableColumn<PeminjamanData, T> column) {
        column.setStyle(
            "-fx-background-color: rgba(102, 126, 234, 0.2); " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER;"
        );
    }
    
    private void loadComboBoxData() {
        // Load Buku
        ObservableList<String> bukuItems = FXCollections.observableArrayList();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, judul FROM buku WHERE stok > 0")) {
            
            while (rs.next()) {
                bukuItems.add(rs.getInt("id") + " - " + rs.getString("judul"));
            }
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal memuat data buku: " + e.getMessage());
        }
        cbBuku.setItems(bukuItems);
        
        // Load Anggota
        ObservableList<String> anggotaItems = FXCollections.observableArrayList();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, nama FROM anggota")) {
            
            while (rs.next()) {
                anggotaItems.add(rs.getInt("id") + " - " + rs.getString("nama"));
            }
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal memuat data anggota: " + e.getMessage());
        }
        cbAnggota.setItems(anggotaItems);
    }
    
    private void loadPeminjamanData() {
        peminjamanList = FXCollections.observableArrayList();
        
        String sql = "SELECT p.id, b.judul, a.nama, p.tanggal_pinjam, p.tanggal_kembali, p.status " +
                     "FROM peminjaman p " +
                     "JOIN buku b ON p.id_buku = b.id " +
                     "JOIN anggota a ON p.id_anggota = a.id " +
                     "ORDER BY p.id DESC";
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PeminjamanData data = new PeminjamanData(
                    rs.getInt("id"),
                    rs.getString("judul"),
                    rs.getString("nama"),
                    rs.getString("tanggal_pinjam"),
                    rs.getString("tanggal_kembali"),
                    rs.getString("status")
                );
                peminjamanList.add(data);
            }
            
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal memuat data peminjaman: " + e.getMessage());
        }
        
        table.setItems(peminjamanList);
    }
    
    private void pinjamBuku() {
        if (cbBuku.getValue() == null || cbAnggota.getValue() == null) {
            showAlert("Peringatan", "⚠️ Pilih buku dan anggota terlebih dahulu!");
            return;
        }
        
        int idBuku = Integer.parseInt(cbBuku.getValue().split(" - ")[0]);
        int idAnggota = Integer.parseInt(cbAnggota.getValue().split(" - ")[0]);
        String tanggalPinjam = dpTanggalPinjam.getValue().toString();
        
        String sql = "INSERT INTO peminjaman (id_buku, id_anggota, tanggal_pinjam, status) VALUES (?, ?, ?, 'dipinjam')";
        String updateStok = "UPDATE buku SET stok = stok - 1 WHERE id = ?";
        
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, idBuku);
                pstmt.setInt(2, idAnggota);
                pstmt.setString(3, tanggalPinjam);
                pstmt.executeUpdate();
            }
            
            try (PreparedStatement pstmt = conn.prepareStatement(updateStok)) {
                pstmt.setInt(1, idBuku);
                pstmt.executeUpdate();
            }
            
            conn.commit();
            showAlert("Sukses", "✅ Buku berhasil dipinjam!");
            loadPeminjamanData();
            loadComboBoxData();
            
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal memproses peminjaman: " + e.getMessage());
        }
    }
    
    private void kembalikanBuku() {
        PeminjamanData selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Peringatan", "⚠️ Pilih peminjaman yang akan dikembalikan!");
            return;
        }
        
        if ("dikembalikan".equals(selected.status)) {
            showAlert("Peringatan", "⚠️ Buku sudah dikembalikan!");
            return;
        }
        
        String tanggalKembali = LocalDate.now().toString();
        String sql = "UPDATE peminjaman SET tanggal_kembali = ?, status = 'dikembalikan' WHERE id = ?";
        String updateStok = "UPDATE buku SET stok = stok + 1 WHERE id = (SELECT id_buku FROM peminjaman WHERE id = ?)";
        
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, tanggalKembali);
                pstmt.setInt(2, selected.id);
                pstmt.executeUpdate();
            }
            
            try (PreparedStatement pstmt = conn.prepareStatement(updateStok)) {
                pstmt.setInt(1, selected.id);
                pstmt.executeUpdate();
            }
            
            conn.commit();
            showAlert("Sukses", "✅ Buku berhasil dikembalikan!");
            loadPeminjamanData();
            loadComboBoxData();
            
        } catch (SQLException e) {
            showAlert("Error", "❌ Gagal memproses pengembalian: " + e.getMessage());
        }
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
        loadPeminjamanData();
        loadComboBoxData();
    }
    
    public static class PeminjamanData {
        public int id;
        public String judulBuku;
        public String namaAnggota;
        public String tanggalPinjam;
        public String tanggalKembali;
        public String status;
        
        public PeminjamanData(int id, String judulBuku, String namaAnggota, 
                             String tanggalPinjam, String tanggalKembali, String status) {
            this.id = id;
            this.judulBuku = judulBuku;
            this.namaAnggota = namaAnggota;
            this.tanggalPinjam = tanggalPinjam;
            this.tanggalKembali = tanggalKembali != null ? tanggalKembali : "-";
            this.status = status;
        }
    }
}