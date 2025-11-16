package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import model.StudentProfile;

public class OverviewSelectionPane extends BorderPane {

    private TextArea taOverview;
    private Label lblTitle;
    
    public OverviewSelectionPane() {
        // Create title label with styling
        lblTitle = new Label("Student Profile Overview");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Create text area for overview display
        taOverview = new TextArea();
        taOverview.setEditable(false);
        taOverview.setPrefRowCount(20);
        taOverview.setWrapText(true);
        
        // Layout configuration
        VBox container = new VBox(10, lblTitle, taOverview);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);
        
        this.setCenter(container);
    }
    
    public void updateOverview(StudentProfile profile) {
        StringBuilder sb = new StringBuilder();
        
        // Check if profile exists
        if (profile.getStudentPnumber().isEmpty()) {
            taOverview.setText("No student profile created yet.");
            return;
        }
        
        // Build overview text
        sb.append("STUDENT PROFILE OVERVIEW\n");
        sb.append("========================\n\n");
        sb.append("P Number: ").append(profile.getStudentPnumber()).append("\n");
        sb.append("Name: ").append(profile.getStudentName().getFullName()).append("\n");
        sb.append("Email: ").append(profile.getStudentEmail()).append("\n");
        sb.append("Course: ").append(profile.getStudentCourse().getCourseName()).append("\n");
        sb.append("Submission Date: ").append(profile.getSubmissionDate()).append("\n\n");
        
        // Selected modules section
        sb.append("SELECTED MODULES:\n");
        sb.append("-----------------\n");
        if (profile.getAllSelectedModules().isEmpty()) {
            sb.append("No modules selected\n");
        } else {
            profile.getAllSelectedModules().forEach(module -> 
                sb.append("• ").append(module.getModuleCode()).append(" - ")
                  .append(module.getModuleName()).append(" (")
                  .append(module.getModuleCredits()).append(" credits)\n"));
        }
        
        // Reserved modules section
        sb.append("\nRESERVED MODULES:\n");
        sb.append("-----------------\n");
        if (profile.getAllReservedModules().isEmpty()) {
            sb.append("No reserved modules\n");
        } else {
            profile.getAllReservedModules().forEach(module -> 
                sb.append("• ").append(module.getModuleCode()).append(" - ")
                  .append(module.getModuleName()).append(" (")
                  .append(module.getModuleCredits()).append(" credits)\n"));
        }
        
        // Credit calculation
        int totalCredits = profile.getAllSelectedModules().stream()
                .mapToInt(model.Module::getModuleCredits)
                .sum();
        sb.append("\nTOTAL CREDITS: ").append(totalCredits).append("/120\n");
        
        // Update text area
        taOverview.setText(sb.toString());
    }
}