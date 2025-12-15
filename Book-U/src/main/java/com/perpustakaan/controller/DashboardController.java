package com.perpustakaan.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import com.perpustakaan.model.Buku;
import com.perpustakaan.database.DatabaseHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DashboardController {
    
    private VBox view;
    private FlowPane bookCardsContainer;
    private List<Buku> bukuList;
    private Consumer<Buku> onBookClickCallback;
    private TextField searchField;
    private ToggleButton btnPenulis;
    private ToggleButton btnJudul;
    
    public DashboardController() {
        view = new VBox(20);
        view.setPadding(new Insets(30));
        view.setStyle("-fx-background-color: #f5f5f5;");
        
        createDashboardView();
        loadBukuData();
    }
    
    // Method untuk set callback dari MainApp
    public void setOnBookClickCallback(Consumer<Buku> callback) {
        this.onBookClickCallback = callback;
    }
    
    private void createDashboardView() {
        // Header
        Label headerLabel = new Label("Katalog Ensiklan Buku");
        headerLabel.setStyle(
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: #333; " +
            "-fx-padding: 0 0 10 0;"
        );
        
        // Search bar
        HBox searchBar = createSearchBar();
        
        // Book cards container
        bookCardsContainer = new FlowPane();
        bookCardsContainer.setHgap(20);
        bookCardsContainer.setVgap(20);
        bookCardsContainer.setPadding(new Insets(20, 30, 20, 30));
        bookCardsContainer.setStyle("-fx-background-color: transparent;");
        
        // Scroll pane for books
        ScrollPane scrollPane = new ScrollPane(bookCardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPannable(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        // Pagination
        HBox pagination = createPagination();
        
        // Add all to view
        view.getChildren().addAll(headerLabel, searchBar, scrollPane, pagination);
    }
    
    private HBox createSearchBar() {
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(20, 30, 10, 30));
        
        // Search field container with icon
        HBox searchFieldContainer = new HBox(0);
        searchFieldContainer.setAlignment(Pos.CENTER_LEFT);
        searchFieldContainer.setPrefWidth(450);
        searchFieldContainer.setStyle(
            "-fx-background-color: #f0f0f0; " +
            "-fx-background-radius: 25; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 25; " +
            "-fx-border-width: 1;"
        );
        
        searchField = new TextField();
        searchField.setPromptText("Cari berdasarkan judul atau penulis...");
        searchField.setPrefWidth(390);
        searchField.setPrefHeight(45);
        searchField.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-background-radius: 25; " +
            "-fx-border-width: 0; " +
            "-fx-padding: 5 15 5 20; " +
            "-fx-font-size: 14px; " +
            "-fx-text-fill: #333;"
        );
        
        // Search button (icon only)
        Button searchBtn = new Button("🔍");
        searchBtn.setPrefSize(45, 45);
        searchBtn.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: #999; " +
            "-fx-font-size: 18px; " +
            "-fx-background-radius: 25; " +
            "-fx-cursor: hand; " +
            "-fx-border-width: 0;"
        );
        
        searchBtn.setOnAction(e -> performSearch());
        searchField.setOnAction(e -> performSearch());
        
        searchBtn.setOnMouseEntered(e -> {
            searchBtn.setStyle(
                "-fx-background-color: #e0e0e0; " +
                "-fx-text-fill: #666; " +
                "-fx-font-size: 18px; " +
                "-fx-background-radius: 25; " +
                "-fx-cursor: hand; " +
                "-fx-border-width: 0;"
            );
        });
        
        searchBtn.setOnMouseExited(e -> {
            searchBtn.setStyle(
                "-fx-background-color: transparent; " +
                "-fx-text-fill: #999; " +
                "-fx-font-size: 18px; " +
                "-fx-background-radius: 25; " +
                "-fx-cursor: hand; " +
                "-fx-border-width: 0;"
            );
        });
        
        searchFieldContainer.getChildren().addAll(searchField, searchBtn);
        
        // Filter toggles
        ToggleGroup filterGroup = new ToggleGroup();
        
        btnPenulis = createFilterToggle("⚪ Penulis", filterGroup);
        btnJudul = createFilterToggle("⚪ Judul", filterGroup);
        
        // Select Penulis by default
        btnPenulis.setSelected(true);
        updateToggleStyle(btnPenulis, true);
        
        btnPenulis.setOnAction(e -> {
            updateToggleStyle(btnPenulis, true);
            updateToggleStyle(btnJudul, false);
        });
        
        btnJudul.setOnAction(e -> {
            updateToggleStyle(btnJudul, true);
            updateToggleStyle(btnPenulis, false);
        });
        
        searchBox.getChildren().addAll(searchFieldContainer, btnPenulis, btnJudul);
        return searchBox;
    }
    
    private void performSearch() {
        String keyword = searchField.getText().trim();
        
        if (keyword.isEmpty()) {
            loadBukuData();
            return;
        }
        
        bukuList = new ArrayList<>();
        String searchColumn = btnJudul.isSelected() ? "judul" : "pengarang";
        String query = "SELECT * FROM buku WHERE " + searchColumn + " LIKE ?";
        
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            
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
            showAlert("Error", "Gagal mencari data buku: " + e.getMessage());
        }
        
        displayBooks();
    }
    
    private ToggleButton createFilterToggle(String text, ToggleGroup group) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setPrefHeight(45);
        btn.setStyle(
            "-fx-background-color: white; " +
            "-fx-text-fill: #666; " +
            "-fx-font-size: 13px; " +
            "-fx-padding: 8 20 8 20; " +
            "-fx-background-radius: 25; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 25; " +
            "-fx-border-width: 1; " +
            "-fx-cursor: hand;"
        );
        return btn;
    }
    
    private void updateToggleStyle(ToggleButton btn, boolean selected) {
        if (selected) {
            btn.setStyle(
                "-fx-background-color: #4169E1; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 13px; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 8 20 8 20; " +
                "-fx-background-radius: 25; " +
                "-fx-border-color: #4169E1; " +
                "-fx-border-radius: 25; " +
                "-fx-border-width: 1; " +
                "-fx-cursor: hand;"
            );
            // Update emoji
            String text = btn.getText();
            if (text.startsWith("⚪")) {
                btn.setText(text.replace("⚪", "⚫"));
            }
        } else {
            btn.setStyle(
                "-fx-background-color: white; " +
                "-fx-text-fill: #666; " +
                "-fx-font-size: 13px; " +
                "-fx-padding: 8 20 8 20; " +
                "-fx-background-radius: 25; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-radius: 25; " +
                "-fx-border-width: 1; " +
                "-fx-cursor: hand;"
            );
            // Update emoji
            String text = btn.getText();
            if (text.startsWith("⚫")) {
                btn.setText(text.replace("⚫", "⚪"));
            }
        }
    }
    
    private void loadBukuData() {
        bukuList = new ArrayList<>();
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buku LIMIT 20")) {
            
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
        
        displayBooks();
    }
    
    private void displayBooks() {
        bookCardsContainer.getChildren().clear();
        
        if (bukuList.isEmpty()) {
            Label noResultLabel = new Label("Tidak ada buku ditemukan");
            noResultLabel.setStyle(
                "-fx-font-size: 16px; " +
                "-fx-text-fill: #999; " +
                "-fx-padding: 50;"
            );
            bookCardsContainer.getChildren().add(noResultLabel);
            return;
        }
        
        for (Buku buku : bukuList) {
            VBox card = createBookCard(buku);
            bookCardsContainer.getChildren().add(card);
        }
    }
    
    private VBox createBookCard(Buku buku) {
        VBox card = new VBox(10);
        card.setPrefWidth(160);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 12; " +
            "-fx-cursor: hand;"
        );
        
        // Drop shadow
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.08));
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        card.setEffect(shadow);
        
        // Image placeholder
        Rectangle image = new Rectangle(130, 160);
        image.setFill(Color.rgb(220, 220, 220));
        image.setArcWidth(8);
        image.setArcHeight(8);
        
        // Book title
        Label title = new Label(buku.getJudul());
        title.setWrapText(true);
        title.setMaxWidth(130);
        title.setMaxHeight(50);
        title.setAlignment(Pos.CENTER);
        title.setStyle(
            "-fx-text-fill: #333; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold;"
        );
        
        // Poin
        Label poin = new Label("50 Poin");
        poin.setStyle(
            "-fx-text-fill: #666; " +
            "-fx-font-size: 11px;"
        );
        
        // Author
        Label author = new Label(buku.getPengarang());
        author.setWrapText(true);
        author.setMaxWidth(130);
        author.setAlignment(Pos.CENTER);
        author.setStyle(
            "-fx-text-fill: #999; " +
            "-fx-font-size: 11px;"
        );
        
        card.getChildren().addAll(image, title, poin, author);
        
        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: #f9f9f9; " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: #4169E1; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand;"
            );
            
            DropShadow hoverShadow = new DropShadow();
            hoverShadow.setColor(Color.rgb(65, 105, 225, 0.3));
            hoverShadow.setRadius(15);
            hoverShadow.setOffsetY(5);
            card.setEffect(hoverShadow);
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 12; " +
                "-fx-border-color: #e0e0e0; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 12; " +
                "-fx-cursor: hand;"
            );
            card.setEffect(shadow);
        });
        
        // Click event - open detail
        card.setOnMouseClicked(e -> {
            if (onBookClickCallback != null) {
                onBookClickCallback.accept(buku);
            }
        });
        
        return card;
    }
    
    private HBox createPagination() {
        HBox paginationBox = new HBox(10);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setPadding(new Insets(20, 0, 0, 0));
        
        Button btnPrev = new Button("← Sebelumnya");
        btnPrev.setStyle(
            "-fx-background-color: white; " +
            "-fx-text-fill: #4169E1; " +
            "-fx-font-size: 13px; " +
            "-fx-padding: 8 15 8 15; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #4169E1; " +
            "-fx-border-radius: 8; " +
            "-fx-cursor: hand;"
        );
        
        Button btnNext = new Button("Selanjutnya →");
        btnNext.setStyle(
            "-fx-background-color: white; " +
            "-fx-text-fill: #4169E1; " +
            "-fx-font-size: 13px; " +
            "-fx-padding: 8 15 8 15; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #4169E1; " +
            "-fx-border-radius: 8; " +
            "-fx-cursor: hand;"
        );
        
        paginationBox.getChildren().addAll(btnPrev, btnNext);
        return paginationBox;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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