package com.gearshare.ui;

import com.gearshare.dao.BookingDAO;
import com.gearshare.dao.DatabaseConnection;
import com.gearshare.dao.EquipmentDAO;
import com.gearshare.domain.enums.AssetCategory;
import com.gearshare.domain.model.RentalItem;
import com.gearshare.exception.ScheduleCollisionException;
import com.gearshare.observer.EmailNotificationService;
import com.gearshare.observer.InAppNotificationService;
import com.gearshare.service.BookingService;
import com.gearshare.service.EquipmentService;
import com.gearshare.service.PricingService;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

/**
 * Unit 5: Complete JavaFX Desktop Application.
 * Demonstrates:
 * - Application lifecycle: init(), start(), stop()
 * - Primary window Stage, Scene, Scene Graph
 * - Layout Management: BorderPane, HBox, VBox, GridPane
 * - Controls: Label, Button, ComboBox, DatePicker, TableView
 * - Event-Driven Programming: ActionEvents, Listeners
 * - Input validation and Dialogs/Alerts (ScheduleCollisionException display)
 */
public class JavaFXApp extends Application {

    private EquipmentService equipmentService;
    private BookingService bookingService;
    private PricingService pricingService;

    private TableView<RentalItem> tableView;
    private ObservableList<RentalItem> tableData;

    @Override
    public void init() throws Exception {
        // Initialize backend services for JavaFX
        DatabaseConnection.initializeSchema();
        EquipmentDAO equipmentDAO = new EquipmentDAO();
        BookingDAO bookingDAO = new BookingDAO();
        this.pricingService = new PricingService();
        this.equipmentService = new EquipmentService(equipmentDAO);
        this.bookingService = new BookingService(bookingDAO, equipmentDAO, pricingService);

        // Register Observers
        bookingService.registerObserver(new EmailNotificationService());
        bookingService.registerObserver(new InAppNotificationService());
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("GearShare - Peer-to-Peer Equipment Rental (JavaFX Enterprise)");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // 1. Top Banner / Header
        VBox headerBox = createHeader();
        root.setTop(headerBox);

        // 2. Center TableView (Unit 5: TableView for displaying dataset)
        VBox centerBox = createCenterCatalogTable();
        root.setCenter(centerBox);

        // 3. Right Panel: Booking Form & Dynamic Pricing Calculator
        VBox rightBox = createBookingSidePanel();
        root.setRight(rightBox);

        Scene scene = new Scene(root, 1050, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(5);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("GearShare: P2P Equipment Rental Marketplace");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        Label subtitleLabel = new Label("UCS553 Java Enterprise Architecture | Real-time Schedule Collision Guard");
        subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }

    private VBox createCenterCatalogTable() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(0, 15, 0, 0));

        // Filter Bar (HBox)
        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Category Filter:");
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("All Assets", "ELECTRONICS", "MACHINERY", "VEHICLE");
        categoryCombo.setValue("All Assets");

        categoryCombo.setOnAction(e -> {
            String selected = categoryCombo.getValue();
            if ("All Assets".equals(selected)) {
                tableData.setAll(equipmentService.getAllEquipment());
            } else {
                tableData.setAll(equipmentService.filterByCategory(AssetCategory.valueOf(selected)));
            }
        });

        filterBar.getChildren().addAll(filterLabel, categoryCombo);

        // TableView
        tableView = new TableView<>();
        tableData = FXCollections.observableArrayList(equipmentService.getAllEquipment());
        tableView.setItems(tableData);

        TableColumn<RentalItem, String> idCol = new TableColumn<>("Asset ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemId()));
        idCol.setPrefWidth(80);

        TableColumn<RentalItem, String> titleCol = new TableColumn<>("Equipment Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(220);

        TableColumn<RentalItem, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().name()));
        catCol.setPrefWidth(110);

        TableColumn<RentalItem, Number> rateCol = new TableColumn<>("Daily Rate ($)");
        rateCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getBaseDailyRate()));
        rateCol.setPrefWidth(90);

        TableColumn<RentalItem, Number> depositCol = new TableColumn<>("Deposit ($)");
        depositCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculateSecurityDeposit()));
        depositCol.setPrefWidth(90);

        tableView.getColumns().addAll(List.of(idCol, titleCol, catCol, rateCol, depositCol));
        VBox.setVgrow(tableView, Priority.ALWAYS);

        box.getChildren().addAll(filterBar, tableView);
        return box;
    }

    private VBox createBookingSidePanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(340);
        panel.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 8px; -fx-background-radius: 8px;");

        Label panelTitle = new Label("Instant Booking & Quote");
        panelTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        DatePicker startDatePicker = new DatePicker(LocalDate.now().plusDays(1));
        DatePicker endDatePicker = new DatePicker(LocalDate.now().plusDays(4));

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("Start Date:"), 0, 0);
        grid.add(startDatePicker, 1, 0);
        grid.add(new Label("End Date:"), 0, 1);
        grid.add(endDatePicker, 1, 1);

        Label quoteSummary = new Label("Select an asset to view dynamic quote.");
        quoteSummary.setWrapText(true);
        quoteSummary.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        // Calculate Button
        Button btnCalculate = new Button("Calculate Dynamic Quote");
        btnCalculate.setMaxWidth(Double.MAX_VALUE);
        btnCalculate.setStyle("-fx-background-color: #0284c7; -fx-text-fill: white; -fx-font-weight: bold;");

        btnCalculate.setOnAction(e -> {
            RentalItem selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select an equipment item from the table.");
                return;
            }
            try {
                var quote = pricingService.calculateQuote(selected, startDatePicker.getValue(), endDatePicker.getValue());
                quoteSummary.setText(String.format("""
                    Total Days: %d (Weekend: %d)
                    Weekday Charge: $%.2f
                    Weekend Surge: $%.2f
                    Long-term Discount: -$%.2f
                    Net Rental Fee: $%.2f
                    Security Deposit Hold: $%.2f
                    GRAND TOTAL: $%.2f
                    """, quote.totalDays(), quote.weekendDays(), quote.weekdayTotal(),
                         quote.weekendTotal(), quote.longTermDiscount(), quote.netRentalFee(),
                         quote.securityDeposit(), quote.grandTotal()));
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Calculation Error", ex.getMessage());
            }
        });

        // Book Button (Triggers Collision Check & Observer Pattern)
        Button btnBook = new Button("Confirm Reservation");
        btnBook.setMaxWidth(Double.MAX_VALUE);
        btnBook.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px;");

        btnBook.setOnAction(e -> {
            RentalItem selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select an asset to reserve.");
                return;
            }
            try {
                var booking = bookingService.createBooking(
                    selected.getItemId(),
                    "USR-201",
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
                );
                showAlert(Alert.AlertType.INFORMATION, "Booking Success",
                        "Reservation #" + booking.getBookingId() + " confirmed!\nObservers notified and escrow hold activated.");
                tableData.setAll(equipmentService.getAllEquipment());
            } catch (ScheduleCollisionException sce) {
                // Unit 5: User Feedback Alert for Collision
                showAlert(Alert.AlertType.ERROR, "Schedule Collision Exception",
                        "COLLISION DETECTED!\n" + sce.getMessage() + "\nPlease choose conflict-free dates.");
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Booking Error", ex.getMessage());
            }
        });

        panel.getChildren().addAll(panelTitle, grid, btnCalculate, quoteSummary, btnBook);
        return panel;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
