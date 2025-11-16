package controller;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import model.Block;
import model.Course;
import model.Module;
import model.StudentProfile;
import view.ModuleSelectorRootPane;
import view.OverviewSelectionPane;
import view.SelectModulesPane;
import view.CreateStudentProfilePane;
import view.ModuleSelectorMenuBar;
//import view.SelectModulesPane;
//import view.OverviewSelectionPane;

import java.io.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleSelectorController {

	private ModuleSelectorRootPane view;
	private StudentProfile model;
	
	private CreateStudentProfilePane cspp;
	private SelectModulesPane smp;
	private OverviewSelectionPane osp;
	private ModuleSelectorMenuBar msmb;

	public ModuleSelectorController(ModuleSelectorRootPane view, StudentProfile model) {
		// Initialise view and model fields
		this.view = view;
		this.model = model;
		
		// Initialise view subcontainer fields
		cspp = view.getCreateStudentProfilePane();
		smp = view.getSelectModulesPane();
		osp = view.getOverviewSelectionPane();
		msmb = view.getModuleSelectorMenuBar();

		// Add courses to combobox in create student profile pane
		cspp.addCourseDataToComboBox(createModulesAndCourses());

		// Attach event handlers to view using private helper method
		this.attachEventHandlers();
	}

	// Helper method - used to attach event handlers
	private void attachEventHandlers() {
		// Attach an event handler to the create student profile pane
		cspp.addCreateStudentProfileHandler(new CreateStudentProfileHandler());
		
		// Attach event handlers for module selection
		smp.addAddSelectedHandler(new AddSelectedHandler());
		smp.addAddReservedHandler(new AddReservedHandler());
		smp.addRemoveSelectedHandler(new RemoveSelectedHandler());
		smp.addRemoveReservedHandler(new RemoveReservedHandler());
		
		// Attach menu bar event handlers for saving and loading
		msmb.addSaveHandler(new SaveHandler());
		msmb.addLoadHandler(new LoadHandler());
		msmb.addAboutHandler(e -> showAboutDialog());
		msmb.addExitHandler(e -> System.exit(0));
	}
	
	// Event handler for creating student profile
	private class CreateStudentProfileHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			// Validate profile data before creation
			if (validateProfileData()) {
				// Set model data from view inputs
				model.setStudentPnumber(cspp.getStudentPnumber());
				model.setStudentName(cspp.getStudentName());
				model.setStudentEmail(cspp.getStudentEmail());
				model.setSubmissionDate(cspp.getStudentDate());
				model.setStudentCourse(cspp.getSelectedCourse());
				
				// Setup module selection based on course
				setupModuleSelection();
				
				// Navigate to module selection tab
				view.changeTab(1);
				
				// Show success message
				showAlert("Profile Created", "Student profile created successfully!", AlertType.INFORMATION);
			}
		}
	}
	
	// Event handler for adding modules to selected list
	private class AddSelectedHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			Module selectedModule = smp.getSelectedOptionalModule();
			if (selectedModule != null) {
				if (validateModuleSelection(selectedModule, true)) {
					model.addSelectedModule(selectedModule);
					smp.addSelectedModule(selectedModule);
					updateCreditsDisplay();
					checkModuleCompletion();
					osp.updateOverview(model);
				}
			} else {
				showAlert("Selection Error", "Please select an optional module first.", AlertType.WARNING);
			}
		}
	}
	
	// Event handler for adding modules to reserved list
	private class AddReservedHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			Module selectedModule = smp.getSelectedOptionalModule();
			if (selectedModule != null) {
				if (validateModuleSelection(selectedModule, false)) {
					model.addReservedModule(selectedModule);
					smp.addReservedModule(selectedModule);
					checkModuleCompletion();
					osp.updateOverview(model);
				}
			} else {
				showAlert("Selection Error", "Please select an optional module first.", AlertType.WARNING);
			}
		}
	}
	
	// Event handler for removing modules from selected list
	private class RemoveSelectedHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			Module selectedModule = smp.getSelectedSelectedModule();
			// Only allow removal of optional modules, not mandatory ones
			if (selectedModule != null && !selectedModule.isMandatory()) {
				model.getAllSelectedModules().remove(selectedModule);
				smp.removeSelectedModule(selectedModule);
				updateCreditsDisplay();
				checkModuleCompletion();
				osp.updateOverview(model);
			}
		}
	}
	
	// Event handler for removing modules from reserved list
	private class RemoveReservedHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			Module selectedModule = smp.getSelectedReservedModule();
			if (selectedModule != null) {
				model.getAllReservedModules().remove(selectedModule);
				smp.removeReservedModule(selectedModule);
				checkModuleCompletion();
				osp.updateOverview(model);
			}
		}
	}
	
	// Event handler for saving student profile
	private class SaveHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			if (model.getStudentPnumber().isEmpty()) {
				showAlert("Save Error", "No student profile to save.", AlertType.ERROR);
				return;
			}
			
			FileChooser fileChooser = new FileChooser();
			fileChooser.setTitle("Save Student Profile");
			fileChooser.getExtensionFilters().add(
				new FileChooser.ExtensionFilter("Binary Files", "*.dat"));
			fileChooser.setInitialFileName(model.getStudentPnumber() + "_profile.dat");
			
			File file = fileChooser.showSaveDialog(null);
			if (file != null) {
				try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
					oos.writeObject(model);
					showAlert("Save Successful", "Student profile saved successfully.", AlertType.INFORMATION);
				} catch (IOException ex) {
					showAlert("Save Error", "Error saving student profile: " + ex.getMessage(), AlertType.ERROR);
				}
			}
		}
	}
	
	// Event handler for loading student profile
	private class LoadHandler implements EventHandler<ActionEvent> {
		public void handle(ActionEvent e) {
			FileChooser fileChooser = new FileChooser();
			fileChooser.setTitle("Load Student Profile");
			fileChooser.getExtensionFilters().add(
				new FileChooser.ExtensionFilter("Binary Files", "*.dat"));
			
			File file = fileChooser.showOpenDialog(null);
			if (file != null) {
				try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
					StudentProfile loadedProfile = (StudentProfile) ois.readObject();
					
					// Update model with loaded data
					model.setStudentPnumber(loadedProfile.getStudentPnumber());
					model.setStudentName(loadedProfile.getStudentName());
					model.setStudentEmail(loadedProfile.getStudentEmail());
					model.setSubmissionDate(loadedProfile.getSubmissionDate());
					model.setStudentCourse(loadedProfile.getStudentCourse());
					model.clearSelectedModules();
					model.clearReservedModules();
					
					loadedProfile.getAllSelectedModules().forEach(model::addSelectedModule);
					loadedProfile.getAllReservedModules().forEach(model::addReservedModule);
					
					// Update view
					setupModuleSelection();
					view.changeTab(2); // Go to overview tab
					showAlert("Load Successful", "Student profile loaded successfully.", AlertType.INFORMATION);
					
				} catch (IOException | ClassNotFoundException ex) {
					showAlert("Load Error", "Error loading student profile: " + ex.getMessage(), AlertType.ERROR);
				}
			}
		}
	}
	
	// Validation method for profile data
	private boolean validateProfileData() {
		// Validate P-number format
		if (cspp.getStudentPnumber().isEmpty() || !cspp.getStudentPnumber().matches("[pP]\\d{7}")) {
			showAlert("Validation Error", "Please enter a valid P number (format: P1234567).", AlertType.ERROR);
			return false;
		}
		
		// Validate name fields
		if (cspp.getStudentName().getFirstName().isEmpty() || cspp.getStudentName().getFamilyName().isEmpty()) {
			showAlert("Validation Error", "Please enter both first name and surname.", AlertType.ERROR);
			return false;
		}
		
		// Validate email format
		if (cspp.getStudentEmail().isEmpty() || !cspp.getStudentEmail().contains("@")) {
			showAlert("Validation Error", "Please enter a valid email address.", AlertType.ERROR);
			return false;
		}
		
		// Validate date
		if (cspp.getStudentDate() == null || cspp.getStudentDate().isAfter(LocalDate.now())) {
			showAlert("Validation Error", "Please select a valid submission date.", AlertType.ERROR);
			return false;
		}
		
		return true;
	}
	
	// Validation method for module selection
	private boolean validateModuleSelection(Module module, boolean isSelected) {
		int currentCredits = model.getAllSelectedModules().stream()
				.mapToInt(Module::getModuleCredits)
				.sum();
		
		if (isSelected) {
			// Check credit limit
			if (currentCredits + module.getModuleCredits() > 120) {
				showAlert("Credit Limit", "Cannot exceed 120 total credits.", AlertType.WARNING);
				return false;
			}
			
			// Check for duplicate selection
			if (model.getAllSelectedModules().contains(module)) {
				showAlert("Duplicate Module", "This module is already selected.", AlertType.WARNING);
				return false;
			}
		} else {
			// Check for duplicate reservation
			if (model.getAllReservedModules().contains(module)) {
				showAlert("Duplicate Module", "This module is already reserved.", AlertType.WARNING);
				return false;
			}
		}
		
		return true;
	}
	
	// Setup module selection based on course
	private void setupModuleSelection() {
		Course course = model.getStudentCourse();
		smp.setCourseLabel(course.getCourseName());
		
		// Get mandatory and optional modules for the course
		List<Module> mandatoryModules = course.getAllModulesOnCourse().stream()
				.filter(Module::isMandatory)
				.collect(Collectors.toList());
		
		List<Module> optionalModules = course.getAllModulesOnCourse().stream()
				.filter(module -> !module.isMandatory())
				.collect(Collectors.toList());
		
		// Populate the selection panes
		smp.addMandatoryModules(mandatoryModules);
		smp.addOptionalModules(optionalModules);
		
		// Clear previous selections and re-add mandatory modules
		smp.clearAllSelections();
		model.clearSelectedModules();
		model.clearReservedModules();
		
		mandatoryModules.forEach(module -> {
			model.addSelectedModule(module);
			smp.addSelectedModule(module);
		});
		
		// Add any previously selected optional modules
		model.getAllSelectedModules().stream()
				.filter(module -> !module.isMandatory())
				.forEach(smp::addSelectedModule);
		
		// Add any previously reserved modules
		model.getAllReservedModules().forEach(smp::addReservedModule);
		
		updateCreditsDisplay();
		checkModuleCompletion();
		osp.updateOverview(model);
	}
	
	// Update credits display
	private void updateCreditsDisplay() {
		int currentCredits = model.getAllSelectedModules().stream()
				.mapToInt(Module::getModuleCredits)
				.sum();
		smp.updateCreditsDisplay(currentCredits, 120);
	}
	
	// Check if module selection is complete
	private void checkModuleCompletion() {
		int currentCredits = model.getAllSelectedModules().stream()
				.mapToInt(Module::getModuleCredits)
				.sum();
		
		if (currentCredits == 120 && !model.getAllReservedModules().isEmpty()) {
			smp.setValidationMessage("Module selection complete with reserve module!", false);
		} else if (currentCredits == 120) {
			smp.setValidationMessage("Module selection complete - add a reserve module", true);
		} else if (currentCredits > 120) {
			smp.setValidationMessage("Too many credits selected!", true);
		} else if (currentCredits < 120) {
			smp.setValidationMessage("Select additional " + (120 - currentCredits) + " credits", true);
		}
	}
	
	// Helper method to show alerts
	private void showAlert(String title, String message, AlertType type) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}
	
	// About dialog
	private void showAboutDialog() {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle("About");
		alert.setHeaderText("Final Year Module Selection Tool");
		alert.setContentText("This application allows second-year computing students to select their final year modules based on their course requirements.\n\n"
				+ "Features:\n"
				+ "- Course-specific module selection\n"
				+ "- Mandatory and optional module management\n"
				+ "- 120 credit validation\n"
				+ "- First preference and reserve module selection\n"
				+ "- Save and load student profiles");
		alert.showAndWait();
	}

	// Helper method - creates modules and course data and returns courses within an array
	private Course[] createModulesAndCourses() {
		Module ctec3701 = new Module("CTEC3701", "Software Development: Methods & Standards", 30, true, Block.BLOCK_1);

		Module ctec3702 = new Module("CTEC3702", "Big Data and Machine Learning", 30, true, Block.BLOCK_2);
		Module ctec3703 = new Module("CTEC3703", "Mobile App Development and Big Data", 30, true, Block.BLOCK_2);

		Module ctec3451 = new Module("CTEC3451", "Development Project", 30, true, Block.BLOCK_3_4);

		Module ctec3704 = new Module("CTEC3704", "Functional Programming", 30, false, Block.BLOCK_3_4);
		Module ctec3705 = new Module("CTEC3705", "Advanced Web Development", 30, false, Block.BLOCK_3_4);

		Module imat3711 = new Module("IMAT3711", "Privacy and Data Protection", 30, false, Block.BLOCK_3_4);
		Module imat3722 = new Module("IMAT3722", "Fuzzy Logic and Inference Systems", 30, false, Block.BLOCK_3_4);

		Module ctec3706 = new Module("CTEC3706", "Embedded Systems and IoT", 30, false, Block.BLOCK_3_4);

		Course compSci = new Course("Computer Science");
		compSci.addModule(ctec3701);
		compSci.addModule(ctec3702);
		compSci.addModule(ctec3451);
		compSci.addModule(ctec3704);
		compSci.addModule(ctec3705);
		compSci.addModule(imat3711);
		compSci.addModule(imat3722);

		Course softEng = new Course("Software Engineering");
		softEng.addModule(ctec3701);
		softEng.addModule(ctec3703);
		softEng.addModule(ctec3451);
		softEng.addModule(ctec3704);
		softEng.addModule(ctec3705);
		softEng.addModule(ctec3706);

		Course[] courses = new Course[2];
		courses[0] = compSci;
		courses[1] = softEng;

		return courses;
	}

}