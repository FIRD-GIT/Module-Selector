package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Module;
import java.util.ArrayList;
import java.util.List;

public class SelectModulesPane extends GridPane {

    private Label lblCourse, lblCredits, lblMandatory, lblOptional, lblValidation;
    private ListView<Module> lvMandatory, lvOptional, lvSelected, lvReserved;
    private Button btnAddSelected, btnAddReserved, btnRemoveSelected, btnRemoveReserved;
    private ProgressBar pbCredits;
    
    public SelectModulesPane() {
        // Enhanced styling for better resizing behaviour
        this.setVgap(10);
        this.setHgap(15);
        this.setPadding(new Insets(15));
        this.setAlignment(Pos.CENTER);

        // Column constraints for proper resizing
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(35);
        col1.setHgrow(Priority.ALWAYS);
        
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(30);
        col2.setHgrow(Priority.NEVER);
        
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(35);
        col3.setHgrow(Priority.ALWAYS);
        
        this.getColumnConstraints().addAll(col1, col2, col3);

        // Create labels and controls with improved styling
        lblCourse = new Label("Course: Not Selected");
        lblCourse.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        lblCredits = new Label("Total Credits: 0/120");
        pbCredits = new ProgressBar(0);
        pbCredits.setPrefWidth(200);
        
        lblValidation = new Label("");
        lblValidation.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        
        lblMandatory = new Label("Mandatory Modules");
        lvMandatory = new ListView<>();
        lvMandatory.setPrefHeight(200);
        VBox.setVgrow(lvMandatory, Priority.ALWAYS);
        
        lblOptional = new Label("Optional Modules");
        lvOptional = new ListView<>();
        lvOptional.setPrefHeight(200);
        VBox.setVgrow(lvOptional, Priority.ALWAYS);
        
        Label lblSelected = new Label("Selected Modules (First Preference)");
        lvSelected = new ListView<>();
        lvSelected.setPrefHeight(150);
        VBox.setVgrow(lvSelected, Priority.ALWAYS);
        
        Label lblReserved = new Label("Reserved Modules");
        lvReserved = new ListView<>();
        lvReserved.setPrefHeight(150);
        VBox.setVgrow(lvReserved, Priority.ALWAYS);
        
        // Create buttons for module management
        btnAddSelected = new Button("Add to Selected →");
        btnAddSelected.setMaxWidth(Double.MAX_VALUE);
        btnAddReserved = new Button("Add to Reserved →");
        btnAddReserved.setMaxWidth(Double.MAX_VALUE);
        btnRemoveSelected = new Button("← Remove Selected");
        btnRemoveSelected.setMaxWidth(Double.MAX_VALUE);
        btnRemoveReserved = new Button("← Remove Reserved");
        btnRemoveReserved.setMaxWidth(Double.MAX_VALUE);
        
        VBox buttonBox = new VBox(8, btnAddSelected, btnAddReserved, btnRemoveSelected, btnRemoveReserved);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPrefWidth(150);
        
        // Layout using VBox containers for better vertical resizing
        VBox mandatoryBox = new VBox(5, lblMandatory, lvMandatory);
        VBox optionalBox = new VBox(5, lblOptional, lvOptional);
        VBox selectedBox = new VBox(5, lblSelected, lvSelected);
        VBox reservedBox = new VBox(5, lblReserved, lvReserved);
        
        mandatoryBox.setPrefHeight(300);
        optionalBox.setPrefHeight(300);
        selectedBox.setPrefHeight(200);
        reservedBox.setPrefHeight(200);
        
        VBox.setVgrow(lvMandatory, Priority.ALWAYS);
        VBox.setVgrow(lvOptional, Priority.ALWAYS);
        VBox.setVgrow(lvSelected, Priority.ALWAYS);
        VBox.setVgrow(lvReserved, Priority.ALWAYS);
        
        // Add all components to grid with proper row constraints
        this.add(lblCourse, 0, 0, 3, 1);
        this.add(lblCredits, 0, 1);
        this.add(pbCredits, 1, 1);
     // this.add(lvValidation, 2, 1);
        
        this.add(mandatoryBox, 0, 2);
        this.add(buttonBox, 1, 2);
        this.add(optionalBox, 2, 2);
        
        this.add(selectedBox, 0, 3);
        this.add(reservedBox, 2, 3);
        
        // Configure row constraints for vertical resizing
        RowConstraints row1 = new RowConstraints();
        row1.setPrefHeight(30);
        RowConstraints row2 = new RowConstraints();
        row2.setPrefHeight(30);
        RowConstraints row3 = new RowConstraints();
        row3.setPercentHeight(60);
        row3.setVgrow(Priority.ALWAYS);
        RowConstraints row4 = new RowConstraints();
        row4.setPercentHeight(40);
        row4.setVgrow(Priority.ALWAYS);
        
        this.getRowConstraints().addAll(row1, row2, row3, row4);
        
        GridPane.setHalignment(lblCourse, HPos.CENTER);
        GridPane.setHalignment(lblValidation, HPos.RIGHT);
    }
    
    // Methods to update display information
    public void setCourseLabel(String courseName) {
        lblCourse.setText("Course: " + courseName);
    }
    
    public void updateCreditsDisplay(int currentCredits, int targetCredits) {
        lblCredits.setText("Total Credits: " + currentCredits + "/" + targetCredits);
        pbCredits.setProgress((double) currentCredits / targetCredits);
        
        // Update progress bar colour based on credit status
        if (currentCredits == targetCredits) {
            pbCredits.setStyle("-fx-accent: green;");
        } else if (currentCredits > targetCredits) {
            pbCredits.setStyle("-fx-accent: red;");
        } else {
            pbCredits.setStyle("-fx-accent: orange;");
        }
    }
    
    public void setValidationMessage(String message, boolean isError) {
        lblValidation.setText(message);
        if (isError) {
            lblValidation.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        } else {
            lblValidation.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        }
    }
    
    public void clearValidationMessage() {
        lblValidation.setText("");
    }
    
    // Methods to manage module lists
    public void addMandatoryModules(List<Module> modules) {
        lvMandatory.getItems().clear();
        lvMandatory.getItems().addAll(modules);
    }
    
    public void addOptionalModules(List<Module> modules) {
        lvOptional.getItems().clear();
        lvOptional.getItems().addAll(modules);
    }
    
    public void addSelectedModule(Module module) {
        if (!lvSelected.getItems().contains(module)) {
            lvSelected.getItems().add(module);
        }
    }
    
    public void addReservedModule(Module module) {
        if (!lvReserved.getItems().contains(module)) {
            lvReserved.getItems().add(module);
        }
    }
    
    public void removeSelectedModule(Module module) {
        lvSelected.getItems().remove(module);
    }
    
    public void removeReservedModule(Module module) {
        lvReserved.getItems().remove(module);
    }
    
    // Methods to get selected modules from list views
    public Module getSelectedOptionalModule() {
        return lvOptional.getSelectionModel().getSelectedItem();
    }
    
    public Module getSelectedSelectedModule() {
        return lvSelected.getSelectionModel().getSelectedItem();
    }
    
    public Module getSelectedReservedModule() {
        return lvReserved.getSelectionModel().getSelectedItem();
    }
    
    // Methods to get all modules from list views
    public List<Module> getAllSelectedModules() {
        return new ArrayList<>(lvSelected.getItems());
    }
    
    public List<Module> getAllReservedModules() {
        return new ArrayList<>(lvReserved.getItems());
    }
    
    public void clearAllSelections() {
        lvSelected.getItems().clear();
        lvReserved.getItems().clear();
    }
    
    // Event handler attachment methods
    public void addAddSelectedHandler(EventHandler<ActionEvent> handler) {
        btnAddSelected.setOnAction(handler);
    }
    
    public void addAddReservedHandler(EventHandler<ActionEvent> handler) {
        btnAddReserved.setOnAction(handler);
    }
    
    public void addRemoveSelectedHandler(EventHandler<ActionEvent> handler) {
        btnRemoveSelected.setOnAction(handler);
    }
    
    public void addRemoveReservedHandler(EventHandler<ActionEvent> handler) {
        btnRemoveReserved.setOnAction(handler);
    }
}