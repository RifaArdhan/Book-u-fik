package com.perpustakaan.controller;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.effect.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.util.Duration;
import com.perpustakaan.model.Buku;
import com.perpustakaan.database.DatabaseHelper;
import java.sql.*;
import java.util.function.Consumer;
import javafx.stage.Stage;

public class DetailBukuController {
    
    private Dialog<ButtonType> dialog;
    private Buku buku;
    private Consumer<String> onBackCallback;
    
    public DetailBukuController(Buku buku, Consumer<String> onBackCallback) {
        this.buku = buku;
        this.onBackCallback = onBackCallback;
        
        createPopupDialog();
    }
    
    private void createPopupDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Detail Buku");
        
        // Remove default header
        dialog.setHeaderText(null);
        
        // Create custom dialog content
        VBox content = createDialogContent();
        
        // Set content dengan padding
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setContent(content);
        
        // Custom styling untuk dialog
        dialogPane.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 15; " +
            "-fx-border-radius: 15;"
        );
        
        // Tambahkan button type dummy agar ESC key dan close berfungsi
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        Node closeButton = dialogPane.lookupButton(ButtonType.CLOSE);
        if (closeButton != null) {
            closeButton.setVisible(false);
            closeButton.setManaged(false);
        }
        
        // Handle window close request (tombol X di window)
        dialog.setOnCloseRequest(e -> {
            closeDialog();
            e.consume();
        });
        
        // Tampilkan dialog
        dialog.show();
        
        // Fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), dialogPane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    
    private VBox createDialogContent() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPrefWidth(480);
        mainContainer.setPadding(new Insets(25, 30, 25, 30));
        mainContainer.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        
        // Close button di kanan atas
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.TOP_RIGHT);
        
        Button btnClose = new Button("✕");
        btnClose.setStyle(
            "-fx-background-color: #f0f0f0; " +
            "-fx-text-fill: #666; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 5 10 5 10; " +
            "-fx-background-radius: 20; " +
            "-fx-border-width: 0; " +
            "-fx-cursor: hand;"
        );
        
        btnClose.setOnMouseEntered(e -> {
            btnClose.setStyle(
                "-fx-background-color: #e0e0e0; " +
                "-fx-text-fill: #333; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 5 10 5 10; " +
                "-fx-background-radius: 20; " +
                "-fx-border-width: 0; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnClose.setOnMouseExited(e -> {
            btnClose.setStyle(
                "-fx-background-color: #f0f0f0; " +
                "-fx-text-fill: #666; " +
                "-fx-font-size: 16px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 5 10 5 10; " +
                "-fx-background-radius: 20; " +
                "-fx-border-width: 0; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnClose.setOnAction(e -> {
            closeDialog();
            if (onBackCallback != null) {
                onBackCallback.accept("closed");
            }
        });
        
        topBar.getChildren().add(btnClose);
        
        // Content section
        HBox contentSection = new HBox(25);
        contentSection.setAlignment(Pos.TOP_CENTER);
        
        // Left: Book cover
        VBox leftSection = createBookCoverSection();
        
        // Right: Book details
        VBox rightSection = createBookDetailsSection();
        
        contentSection.getChildren().addAll(leftSection, rightSection);
        
        // Action buttons
        HBox actionButtons = createActionButtons();
        
        mainContainer.getChildren().addAll(topBar, contentSection, actionButtons);
        
        return mainContainer;
    }
    
    private VBox createBookCoverSection() {
        VBox section = new VBox(10);
        section.setAlignment(Pos.TOP_CENTER);
        section.setPrefWidth(180);
        
        // Book cover placeholder
        Rectangle cover = new Rectangle(160, 220);
        cover.setFill(Color.rgb(220, 220, 220));
        cover.setArcWidth(8);
        cover.setArcHeight(8);
        
        // Drop shadow
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        shadow.setRadius(8);
        shadow.setOffsetY(3);
        cover.setEffect(shadow);
        
        section.getChildren().add(cover);
        return section;
    }
    
    private VBox createBookDetailsSection() {
        VBox section = new VBox(12);
        section.setPrefWidth(240);
        
        // Title
        Label title = new Label(buku.getJudul());
        title.setWrapText(true);
        title.setMaxWidth(240);
        title.setStyle(
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #333;"
        );
        
        // Status badge
        Label status = new Label("Tersedia");
        status.setStyle(
            "-fx-background-color: #E8F5E9; " +
            "-fx-text-fill: #2E7D32; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 4 10 4 10; " +
            "-fx-background-radius: 12;"
        );
        
        // Points
        Label points = new Label("50 Poin");
        points.setStyle(
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #2E7D32;"
        );
        
        Label pointsSubtitle = new Label("Baik | Kurang Baik");
        pointsSubtitle.setStyle(
            "-fx-font-size: 11px; " +
            "-fx-text-fill: #999;"
        );
        
        // Info grid
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(15);
        infoGrid.setVgap(10);
        infoGrid.setPadding(new Insets(10, 0, 0, 0));
        
        addInfoRow(infoGrid, 0, "Penulis", "Peminjam");
        addInfoRow(infoGrid, 1, buku.getPengarang(), "Cipung");
        
        // Separator
        Separator separator = new Separator();
        separator.setPrefWidth(240);
        separator.setStyle("-fx-background-color: #e0e0e0;");
        
        section.getChildren().addAll(
            title, 
            status, 
            points, 
            pointsSubtitle, 
            separator,
            infoGrid
        );
        
        return section;
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label lblLabel = new Label(label);
        lblLabel.setStyle(
            "-fx-text-fill: #666; " +
            "-fx-font-size: 12px;"
        );
        
        Label lblValue = new Label(value);
        lblValue.setStyle(
            "-fx-text-fill: #333; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold;"
        );
        
        grid.add(lblLabel, 0, row);
        grid.add(lblValue, 1, row);
    }
    
    private HBox createActionButtons() {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        // Deskripsi button (expandable)
        Button btnDeskripsi = new Button("Deskripsi");
        btnDeskripsi.setPrefWidth(140);
        btnDeskripsi.setPrefHeight(40);
        btnDeskripsi.setStyle(
            "-fx-background-color: white; " +
            "-fx-text-fill: #666; " +
            "-fx-font-size: 13px; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        
        btnDeskripsi.setOnMouseEntered(e -> {
            btnDeskripsi.setStyle(
                "-fx-background-color: #f5f5f5; " +
                "-fx-text-fill: #333; " +
                "-fx-font-size: 13px; " +
                "-fx-border-color: #d0d0d0; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 8; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnDeskripsi.setOnMouseExited(e -> {
            btnDeskripsi.setStyle(
                "-fx-background-color: white; " +
                "-fx-text-fill: #666; " +
                "-fx-font-size: 13px; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 8; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnDeskripsi.setOnAction(e -> showDescription());
        
        // Ajukan Pinjaman button
        Button btnPinjam = new Button("Ajukan Pinjaman");
        btnPinjam.setPrefWidth(240);
        btnPinjam.setPrefHeight(40);
        btnPinjam.setStyle(
            "-fx-background-color: #4169E1; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-width: 0; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );
        
        btnPinjam.setOnMouseEntered(e -> {
            btnPinjam.setStyle(
                "-fx-background-color: #3558c7; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-border-width: 0; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnPinjam.setOnMouseExited(e -> {
            btnPinjam.setStyle(
                "-fx-background-color: #4169E1; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-border-width: 0; " +
                "-fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
        });
        
        btnPinjam.setOnAction(e -> ajukanPinjaman());
        
        buttonBox.getChildren().addAll(btnDeskripsi, btnPinjam);
        return buttonBox;
    }
    
    private void showDescription() {
        Alert descAlert = new Alert(Alert.AlertType.INFORMATION);
        descAlert.setTitle("Deskripsi Buku");
        descAlert.setHeaderText(buku.getJudul());
        descAlert.setContentText(
            "Deskripsi buku:\n\n" +
            "Penulis: " + buku.getPengarang() + "\n" +
            "Penerbit: " + buku.getPenerbit() + "\n" +
            "Tahun Terbit: " + buku.getTahunTerbit() + "\n" +
            "Kode Buku: " + buku.getKodeBuku() + "\n" +
            "Stok: " + buku.getStok() + "\n\n" +
            "Buku ini membahas topik yang menarik dan bermanfaat " +
            "untuk menambah wawasan pembaca."
        );
        descAlert.showAndWait();
    }
    
    private void ajukanPinjaman() {
        // Dialog konfirmasi peminjaman yang lebih modern
        Dialog<ButtonType> confirmDialog = new Dialog<>();
        confirmDialog.setTitle("Ajukan Peminjaman");
        confirmDialog.setHeaderText(null);
        
        // Content
        VBox confirmContent = new VBox(15);
        confirmContent.setPadding(new Insets(20));
        confirmContent.setAlignment(Pos.CENTER);
        
        Label icon = new Label("📚");
        icon.setStyle("-fx-font-size: 36px;");
        
        Label message = new Label("Ajukan Peminjaman");
        message.setStyle(
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #333;"
        );
        
        Label subMessage = new Label(
            "Pastikan untuk Pinjam (Wajib diisi untuk jarak termu)"
        );
        subMessage.setWrapText(true);
        subMessage.setMaxWidth(300);
        subMessage.setAlignment(Pos.CENTER);
        subMessage.setStyle(
            "-fx-font-size: 12px; " +
            "-fx-text-fill: #666;"
        );
        
        Label bookInfo = new Label(
            "\"Halo Bali Cipung, saya berniat untuk meminjam buku ini. Kapan " +
            "saat dimana ini bisa dipinjam ya? Terima kasih.\""
        );
        bookInfo.setWrapText(true);
        bookInfo.setMaxWidth(300);
        bookInfo.setAlignment(Pos.CENTER);
        bookInfo.setStyle(
            "-fx-font-size: 11px; " +
            "-fx-text-fill: #999; " +
            "-fx-font-style: italic; " +
            "-fx-padding: 10;"
        );
        
        Label pointInfo = new Label("Poin yang akan dikenakan: 50 Poin");
        pointInfo.setStyle(
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #2E7D32;"
        );
        
        confirmContent.getChildren().addAll(
            icon, message, subMessage, bookInfo, pointInfo
        );
        
        DialogPane confirmPane = confirmDialog.getDialogPane();
        confirmPane.setContent(confirmContent);
        confirmPane.setStyle("-fx-background-color: white;");
        
        // Buttons
        ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType btnKirim = new ButtonType("Kirim", ButtonBar.ButtonData.OK_DONE);
        
        confirmPane.getButtonTypes().addAll(btnBatal, btnKirim);
        
        // Style buttons
        Button batalBtn = (Button) confirmPane.lookupButton(btnBatal);
        batalBtn.setStyle(
            "-fx-background-color: #f0f0f0; " +
            "-fx-text-fill: #666; " +
            "-fx-font-size: 13px; " +
            "-fx-padding: 8 20 8 20; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );
        
        Button kirimBtn = (Button) confirmPane.lookupButton(btnKirim);
        kirimBtn.setStyle(
            "-fx-background-color: #4169E1; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 8 20 8 20; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand;"
        );
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == btnKirim) {
                // Sukses
                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Berhasil");
                success.setHeaderText(null);
                success.setContentText("✅ Pengajuan peminjaman berhasil dikirim!");
                success.showAndWait();
                
                closeDialog();
            }
        });
    }
    
    private void closeDialog() {
        if (dialog != null && dialog.isShowing()) {
            // Langsung close tanpa animasi untuk reliability
            dialog.close();
            
            /* Alternatif dengan animasi fade out (opsional):
            DialogPane pane = dialog.getDialogPane();
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), pane);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> dialog.close());
            fadeOut.play();
            */
        }
    }
    
    public void show() {
        // Method ini bisa dipanggil untuk menampilkan dialog
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
        }
    }
    
    public Node getView() {
        // Untuk kompatibilitas dengan kode yang ada
        return null;
    }
    
    public void refresh() {
        // Refresh logic if needed
    }
}