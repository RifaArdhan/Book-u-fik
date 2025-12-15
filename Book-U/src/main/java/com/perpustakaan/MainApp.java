package com.perpustakaan;

import javafx.application.Application;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.effect.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import com.perpustakaan.controller.*;
import com.perpustakaan.database.DatabaseHelper;
import com.perpustakaan.model.Buku;

public class MainApp extends Application {
    
    private Stage primaryStage;
    private BorderPane mainLayout;
    private DashboardController dashboardController;
    private BukuController bukuController;
    private PeminjamanController peminjamanController;
    private DetailBukuController detailBukuController;
    
    private Button btnDashboard, btnBuku, btnPeminjaman, btnProfile;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        DatabaseHelper.initializeDatabase();
        
        primaryStage.setTitle("Book-U | Perpustakaan Digital");
        
        // Langsung tampilkan aplikasi utama (tanpa login)
        initializeMainApp();
        
        primaryStage.show();
    }
    
    /**
     * Inisialisasi aplikasi utama
     */
    private void initializeMainApp() {
        // Inisialisasi controllers
        dashboardController = new DashboardController();
        bukuController = new BukuController();
        peminjamanController = new PeminjamanController();
        
        // Set callback untuk dashboard ke detail buku
        dashboardController.setOnBookClickCallback(this::showDetailBuku);
        
        // Main layout
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f0c29, #302b63, #24243e);");
        
        // Top bar navigation - FUTURISTIC
        HBox topBar = createFuturisticTopBar();
        mainLayout.setTop(topBar);
        
        // Default view - Dashboard
        mainLayout.setCenter(dashboardController.getView());
        setActiveButton(btnDashboard);
        
        Scene scene = new Scene(mainLayout, 1280, 750);
        primaryStage.setScene(scene);
    }
    
    private HBox createFuturisticTopBar() {
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20, 40, 20, 40));
        
        // Glassmorphic background dengan gradient
        topBar.setStyle(
            "-fx-background-color: rgba(30, 30, 60, 0.7); " +
            "-fx-border-color: rgba(255, 255, 255, 0.1); " +
            "-fx-border-width: 0 0 1 0;"
        );
        
        // Glow effect
        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(102, 126, 234, 0.4));
        glow.setRadius(20);
        glow.setSpread(0.3);
        topBar.setEffect(glow);
        
        // Left section - Logo dengan icon dan glow effect
        HBox logoBox = new HBox(12);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        
        // Icon circle dengan gradient
        Circle iconCircle = new Circle(20);
        iconCircle.setFill(new javafx.scene.paint.LinearGradient(
            0, 0, 1, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.rgb(102, 126, 234)),
            new javafx.scene.paint.Stop(1, Color.rgb(118, 75, 162))
        ));
        
        Bloom bloom = new Bloom(0.3);
        iconCircle.setEffect(bloom);
        
        Label iconLabel = new Label("📚");
        iconLabel.setStyle("-fx-font-size: 24px;");
        
        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        
        Label title = new Label("BOOK-U");
        title.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(255, 255, 255, 0.5), 10, 0, 0, 0);"
        );
        
        Label subtitle = new Label("Digital Library");
        subtitle.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.6); " +
            "-fx-font-size: 11px; " +
            "-fx-translate-y: 8;"
        );
        
        logoBox.getChildren().addAll(iconStack, title, subtitle);
        
        // Center section - Navigation buttons dengan lebih besar area klik
        HBox navButtons = new HBox(5);
        navButtons.setAlignment(Pos.CENTER);
        
        btnDashboard = createFuturisticNavButton("🏠 Beranda");
        btnBuku = createFuturisticNavButton("📚 Daftar Buku");
        btnPeminjaman = createFuturisticNavButton("📖 Aktivitas");
        btnProfile = createFuturisticNavButton("👤 Profil");
        
        btnDashboard.setOnAction(e -> {
            showView("dashboard");
            setActiveButton(btnDashboard);
        });
        
        btnBuku.setOnAction(e -> {
            showView("buku");
            setActiveButton(btnBuku);
        });
        
        btnPeminjaman.setOnAction(e -> {
            showView("peminjaman");
            setActiveButton(btnPeminjaman);
        });
        
        btnProfile.setOnAction(e -> {
            showView("profile");
            setActiveButton(btnProfile);
        });
        
        navButtons.getChildren().addAll(btnDashboard, btnBuku, btnPeminjaman, btnProfile);
        
        // Right section - Exit button (ganti dari Keluar)
        Button btnExit = createExitButton();
        btnExit.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Konfirmasi Keluar");
            confirm.setHeaderText("Keluar dari Aplikasi");
            confirm.setContentText("Apakah Anda yakin ingin keluar?");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                // Tutup aplikasi
                primaryStage.close();
            }
        });
        
        // Spacers
        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        
        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        
        topBar.getChildren().addAll(logoBox, leftSpacer, navButtons, rightSpacer, btnExit);
        
        return topBar;
    }
    
    private Button createFuturisticNavButton(String text) {
        Button btn = new Button(text);
        
        // Style dengan padding lebih besar untuk area klik yang lebih mudah
        btn.setMinWidth(140);
        btn.setPrefHeight(45);
        btn.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.05); " +
            "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 12 20 12 20; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: transparent; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 12; " +
            "-fx-cursor: hand;"
        );
        
        // Hover effect dengan scale animation
        btn.setOnMouseEntered(e -> {
            if (!btn.getStyle().contains("rgba(102, 126, 234")) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
                st.setToX(1.05);
                st.setToY(1.05);
                st.play();
                
                btn.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.1); " +
                    "-fx-text-fill: white; " +
                    "-fx-font-size: 13px; " +
                    "-fx-font-weight: bold; " +
                    "-fx-padding: 12 20 12 20; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (!btn.getStyle().contains("rgba(102, 126, 234")) {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
                
                btn.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.05); " +
                    "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
                    "-fx-font-size: 13px; " +
                    "-fx-font-weight: bold; " +
                    "-fx-padding: 12 20 12 20; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: transparent; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        return btn;
    }
    
    private Button createExitButton() {
        Button btn = new Button("🚪 KELUAR");
        btn.setPrefHeight(45);
        btn.setMinWidth(120);
        btn.setStyle(
            "-fx-background-color: rgba(244, 67, 54, 0.2); " +
            "-fx-text-fill: #FF5252; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 12 25 12 25; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: rgba(244, 67, 54, 0.4); " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 12; " +
            "-fx-cursor: hand;"
        );
        
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: rgba(244, 67, 54, 0.3); " +
                "-fx-text-fill: #FF5252; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 25 12 25; " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: rgba(244, 67, 54, 0.6); " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(244, 67, 54, 0.5), 15, 0, 0, 0);"
            );
        });
        
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: rgba(244, 67, 54, 0.2); " +
                "-fx-text-fill: #FF5252; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 25 12 25; " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: rgba(244, 67, 54, 0.4); " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand;"
            );
        });
        
        return btn;
    }
    
    private void setActiveButton(Button activeBtn) {
        // Reset all buttons
        resetAllButtons();
        
        // Set active button style dengan gradient dan glow
        activeBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(102, 126, 234, 0.4), rgba(118, 75, 162, 0.4)); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 12 20 12 20; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: rgba(102, 126, 234, 0.8); " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 12; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.6), 15, 0, 0, 0);"
        );
    }
    
    private void resetAllButtons() {
        Button[] buttons = {btnDashboard, btnBuku, btnPeminjaman, btnProfile};
        
        for (Button btn : buttons) {
            btn.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.05); " +
                "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12 20 12 20; " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: transparent; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand;"
            );
        }
    }

    private void showView(String viewName) {
        // Fade out animation
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), mainLayout.getCenter());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        
        fadeOut.setOnFinished(e -> {
            switch (viewName) {
                case "dashboard":
                    mainLayout.setCenter(dashboardController.getView());
                    dashboardController.refresh();
                    setActiveButton(btnDashboard);
                    break;
                case "buku":
                    mainLayout.setCenter(bukuController.getView());
                    bukuController.refresh();
                    setActiveButton(btnBuku);
                    break;
                case "peminjaman":
                    mainLayout.setCenter(peminjamanController.getView());
                    peminjamanController.refresh();
                    setActiveButton(btnPeminjaman);
                    break;
                case "profile":
                    showProfileView();
                    setActiveButton(btnProfile);
                    break;
            }
            
            // Fade in animation
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), mainLayout.getCenter());
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        
        fadeOut.play();
    }
    
    private void showProfileView() {
        // Create futuristic profile placeholder
        VBox profileView = new VBox(30);
        profileView.setAlignment(Pos.CENTER);
        profileView.setStyle("-fx-background-color: transparent;");
        
        Label icon = new Label("👤");
        icon.setStyle("-fx-font-size: 80px;");
        
        Label title = new Label("PROFIL PENGGUNA");
        title.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 28px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(100, 150, 255, 0.8), 20, 0, 0, 0);"
        );
        
        Label subtitle = new Label("Fitur profil akan segera hadir");
        subtitle.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.6); " +
            "-fx-font-size: 14px;"
        );
        
        // Info card
        VBox infoCard = new VBox(15);
        infoCard.setMaxWidth(400);
        infoCard.setAlignment(Pos.CENTER);
        infoCard.setPadding(new Insets(30));
        infoCard.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.08); " +
            "-fx-background-radius: 20; " +
            "-fx-border-color: rgba(255, 255, 255, 0.18); " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 20; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 25, 0, 0, 10);"
        );
        
        Label info1 = new Label("✨ Kelola profil Anda");
        info1.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");
        
        Label info2 = new Label("📊 Lihat riwayat peminjaman");
        info2.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");
        
        Label info3 = new Label("⚙️ Pengaturan akun");
        info3.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");
        
        infoCard.getChildren().addAll(info1, info2, info3);
        
        profileView.getChildren().addAll(icon, title, subtitle, infoCard);
        
        mainLayout.setCenter(profileView);
    }
    
    /**
     * Method untuk menampilkan detail buku
     * Dipanggil ketika user klik card buku di dashboard
     */
    public void showDetailBuku(Buku buku) {
        // Tampilkan dialog pop-up untuk detail buku
        detailBukuController = new DetailBukuController(buku, this::showView);
        detailBukuController.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}