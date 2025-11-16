package view;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TabPane.TabClosingPolicy;
import javafx.scene.layout.BorderPane;


public class ModuleSelectorRootPane extends BorderPane {

	private CreateStudentProfilePane cspp;
	private SelectModulesPane smp;
	private OverviewSelectionPane osp;
	private ModuleSelectorMenuBar msmb;
	private TabPane tp;
	
	public ModuleSelectorRootPane() {
		// Create tab pane and disable tabs from being closed
		tp = new TabPane();
		tp.setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
		
		// Create panes
		cspp = new CreateStudentProfilePane();
		smp = new SelectModulesPane();
		osp = new OverviewSelectionPane();
		
		// Create tabs with panes added
		Tab t1 = new Tab("Create Profile", cspp);
		Tab t2 = new Tab("Select Modules", smp);
		Tab t3 = new Tab("Overview", osp);
		
		// Add tabs to tab pane
		tp.getTabs().addAll(t1, t2, t3);
		
		// Create menu bar
		msmb = new ModuleSelectorMenuBar();
		
		// Add menu bar and tab pane to this root pane
		this.setTop(msmb);
		this.setCenter(tp);
		
	}

	// Methods allowing sub-containers to be accessed by the controller
	public CreateStudentProfilePane getCreateStudentProfilePane() {
		return cspp;
	}
	
	public SelectModulesPane getSelectModulesPane() {
		return smp;
	}
	
	public OverviewSelectionPane getOverviewSelectionPane() {
		return osp;
	}
	
	public ModuleSelectorMenuBar getModuleSelectorMenuBar() {
		return msmb;
	}
	
	// Method to allow the controller to change tabs
	public void changeTab(int index) {
		tp.getSelectionModel().select(index); 
	}

}
