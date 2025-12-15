package com.perpustakaan.controller;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.effect.*;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import com.perpustakaan.database.DatabaseHelper;

public class LoginController {
    
    private VBox view;
    private TextField txtUsername;
    private PasswordField txtPassword;
    private CheckBox chkRemember;
    private Button btnLogin;
    private Hyperlink linkRegister;
    
    private Runnable onLoginSuccess;
    
    public LoginController(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        initializeView();
    }
    
    private void initializeView() {
        view = new VBox(25);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(40));
        view.setStyle("-fx-background-color: transparent;");
        
        // Login container - Futuristic glassmorphic card
        VBox loginBox = new VBox(30);
        loginBox.setMaxWidth(450);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(50, 40, 50, 40));
        loginBox.setStyle(
            "-fx-background-color: rgba(30, 30, 60, 0.85); " +
            "-fx-background-radius: 25; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 25; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 40, 0, 0, 15);"
        );
        
        // Logo section dengan animasi
        VBox logoSection = createLogoSection();
        
        // Input fields
        VBox inputSection = createInputSection();
        
        // Remember me & Forgot password
        HBox rememberSection = createRememberSection();
        
        // Login button
        btnLogin = createLoginButton();
        
        // Register link
        HBox registerSection = createRegisterSection();
        
        loginBox.getChildren().addAll(
            logoSection,
            inputSection,
            rememberSection,
            btnLogin,
            registerSection
        );
        
        view.getChildren().add(loginBox);
        
        // Entrance animation
        playEntranceAnimation(loginBox);
    }
    
    private VBox createLogoSection() {
        VBox logoSection = new VBox(15);
        logoSection.setAlignment(Pos.CENTER);
        
        // Icon dengan glow effect
        Circle iconCircle = new Circle(35);
        iconCircle.setFill(new javafx.scene.paint.LinearGradient(
            0, 0, 1, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, Color.rgb(102, 126, 234)),
            new javafx.scene.paint.Stop(1, Color.rgb(118, 75, 162))
        ));
        
        Bloom bloom = new Bloom(0.4);
        iconCircle.setEffect(bloom);
        
        Label iconLabel = new Label("📚");
        iconLabel.setStyle("-fx-font-size: 36px;");
        
        StackPane iconStack = new StackPane(iconCircle, iconLabel);
        
        // Rotating animation untuk icon
        RotateTransition rotate = new RotateTransition(Duration.seconds(3), iconStack);
        rotate.setByAngle(360);
        rotate.setCycleCount(Timeline.INDEFINITE);
        rotate.setInterpolator(Interpolator.LINEAR);
        rotate.play();
        
        Label title = new Label("BOOK-U");
        title.setStyle(
            "-fx-text-fill: white; " +
            "-fx-font-size: 32px; " +
            "-fx-font-weight: bold; " +
            "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.8), 15, 0, 0, 0);"
        );
        
        Label subtitle = new Label("Digital Library System");
        subtitle.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
            "-fx-font-size: 13px;"
        );
        
        Label welcomeText = new Label("Masuk ke Akun Anda");
        welcomeText.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.5); " +
            "-fx-font-size: 12px;"
        );
        
        logoSection.getChildren().addAll(iconStack, title, subtitle, welcomeText);
        
        return logoSection;
    }
    
    private VBox createInputSection() {
        VBox inputSection = new VBox(20);
        inputSection.setAlignment(Pos.CENTER);
        
        // Username field
        VBox usernameBox = new VBox(8);
        Label lblUsername = new Label("👤 Username");
        lblUsername.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.8); " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold;"
        );
        
        txtUsername = new TextField();
        txtUsername.setPromptText("Masukkan username");
        txtUsername.setPrefHeight(45);
        txtUsername.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1); " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
            "-fx-font-size: 14px; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 12; " +
            "-fx-padding: 10 15 10 15;"
        );
        
        // Focus effect
        txtUsername.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                txtUsername.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.15); " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-font-size: 14px; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: rgba(102, 126, 234, 0.8); " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-padding: 10 15 10 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.5), 10, 0, 0, 0);"
                );
            } else {
                txtUsername.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.1); " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-font-size: 14px; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 12; " +
                    "-fx-padding: 10 15 10 15;"
                );
            }
        });
        
        usernameBox.getChildren().addAll(lblUsername, txtUsername);
        
        // Password field
        VBox passwordBox = new VBox(8);
        Label lblPassword = new Label("🔒 Password");
        lblPassword.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.8); " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold;"
        );
        
        txtPassword = new PasswordField();
        txtPassword.setPromptText("Masukkan password");
        txtPassword.setPrefHeight(45);
        txtPassword.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.1); " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
            "-fx-font-size: 14px; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: rgba(255, 255, 255, 0.2); " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 12; " +
            "-fx-padding: 10 15 10 15;"
        );
        
        // Focus effect
        txtPassword.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                txtPassword.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.15); " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-font-size: 14px; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: rgba(102, 126, 234, 0.8); " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 12; " +
                    "-fx-padding: 10 15 10 15; " +
                    "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.5), 10, 0, 0, 0);"
                );
            } else {
                txtPassword.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.1); " +
                    "-fx-text-fill: white; " +
                    "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4); " +
                    "-fx-font-size: 14px; " +
                    "-fx-background-radius: 12; " +
                    "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 12; " +
                    "-fx-padding: 10 15 10 15;"
                );
            }
        });
        
        // Enter key untuk login
        txtPassword.setOnAction(e -> handleLogin());
        
        passwordBox.getChildren().addAll(lblPassword, txtPassword);
        
        inputSection.getChildren().addAll(usernameBox, passwordBox);
        
        return inputSection;
    }
    
    private HBox createRememberSection() {
        HBox rememberSection = new HBox();
        rememberSection.setAlignment(Pos.CENTER_LEFT);
        
        chkRemember = new CheckBox("Ingat saya");
        chkRemember.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.7); " +
            "-fx-font-size: 12px;"
        );
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Hyperlink forgotPassword = new Hyperlink("Lupa password?");
        forgotPassword.setStyle(
            "-fx-text-fill: rgba(102, 126, 234, 1); " +
            "-fx-font-size: 12px; " +
            "-fx-border-width: 0;"
        );
        forgotPassword.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Lupa Password");
            alert.setHeaderText("Fitur Pemulihan Password");
            alert.setContentText("Silakan hubungi administrator untuk mereset password Anda.");
            alert.showAndWait();
        });
        
        rememberSection.getChildren().addAll(chkRemember, spacer, forgotPassword);
        
        return rememberSection;
    }
    
    private Button createLoginButton() {
        Button btn = new Button("🚀 MASUK");
        btn.setPrefWidth(Double.MAX_VALUE);
        btn.setPrefHeight(50);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, rgba(102, 126, 234, 1), rgba(118, 75, 162, 1)); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 12; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.6), 20, 0, 0, 5);"
        );
        
        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.03);
            st.setToY(1.03);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(118, 142, 244, 1), rgba(138, 95, 182, 1)); " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 15px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.8), 25, 0, 0, 5);"
            );
        });
        
        btn.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(102, 126, 234, 1), rgba(118, 75, 162, 1)); " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 15px; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 12; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.6), 20, 0, 0, 5);"
            );
        });
        
        btn.setOnAction(e -> handleLogin());
        
        return btn;
    }
    
    private HBox createRegisterSection() {
        HBox registerSection = new HBox(5);
        registerSection.setAlignment(Pos.CENTER);
        
        Label lblNewUser = new Label("Belum punya akun?");
        lblNewUser.setStyle(
            "-fx-text-fill: rgba(255, 255, 255, 0.6); " +
            "-fx-font-size: 12px;"
        );
        
        linkRegister = new Hyperlink("Daftar sekarang");
        linkRegister.setStyle(
            "-fx-text-fill: rgba(102, 126, 234, 1); " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-width: 0;"
        );
        linkRegister.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registrasi");
            alert.setHeaderText("Fitur Pendaftaran");
            alert.setContentText("Silakan hubungi administrator untuk membuat akun baru.");
            alert.showAndWait();
        });
        
        registerSection.getChildren().addAll(lblNewUser, linkRegister);
        
        return registerSection;
    }
    
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        
        // Validasi input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Peringatan", "Username dan password harus diisi!");
            shakeAnimation(view);
            return;
        }
        
        // Verifikasi login
        if (DatabaseHelper.verifyLogin(username, password)) {
            // Login berhasil
            showSuccess("Berhasil!", "Login berhasil! Selamat datang, " + username);
            
            // Delay sebelum pindah ke main app
            PauseTransition pause = new PauseTransition(Duration.millis(800));
            pause.setOnFinished(e -> {
                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                }
            });
            pause.play();
            
        } else {
            // Login gagal
            showError("Login Gagal", "Username atau password salah!");
            shakeAnimation(view);
            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }
    
    private void playEntranceAnimation(VBox loginBox) {
        // Scale animation
        loginBox.setScaleX(0.8);
        loginBox.setScaleY(0.8);
        loginBox.setOpacity(0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(500), loginBox);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);
        
        FadeTransition fade = new FadeTransition(Duration.millis(500), loginBox);
        fade.setToValue(1.0);
        
        ParallelTransition parallel = new ParallelTransition(scale, fade);
        parallel.play();
    }
    
    private void shakeAnimation(VBox node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
        
        // Auto close setelah 1 detik
        PauseTransition pause = new PauseTransition(Duration.millis(1000));
        pause.setOnFinished(e -> alert.close());
        pause.play();
    }
    
    public VBox getView() {
        return view;
    }
}