package DP;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class Greedy {

	private BorderPane borderPane;
	private TaskScheduler taskScheduler;
	private TableView<Task> tasksTable;
	
	public Greedy(BorderPane borderPane, TaskScheduler taskScheduler) {
		this.borderPane = borderPane;
		this.taskScheduler = taskScheduler;
		this.tasksTable = new TableView<>();
	}
	
	public void createGreedyScreen() {
		
		if (taskScheduler.getTasks().getSize() == 0) {
			 new TaskController(borderPane,taskScheduler).showEmptyTasksView();
		       
		        return;
		 }
		
		Label title = new Label("Greedy Solution");
		title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

		Label resultLabel = new Label("");
		resultLabel.setStyle(
				"-fx-font-size: 16px; -fx-padding: 15px; -fx-background-color: #ECF0F1; -fx-border-radius: 5px; -fx-text-fill: #2C3E50;");
		resultLabel.setMaxWidth(Double.MAX_VALUE);
		resultLabel.setAlignment(Pos.CENTER);

		MyArrayList selectTasks = taskScheduler.solveWithGreedy();
	
		if (selectTasks == null || selectTasks.isEmpty()) {
			tasksTable.setPlaceholder(new Label("No tasks available"));
			resultLabel.setText("No tasks found. Please add some tasks first.");
			resultLabel.setStyle(
					"-fx-font-size: 16px; -fx-padding: 15px; -fx-background-color: #FADBD8; -fx-border-color: #E74C3C; -fx-border-radius: 5px; -fx-text-fill: #C0392B;");
		} else {
			
			MainApp.createTasksTable(selectTasks,tasksTable);
			tasksTable.getItems().clear();
			tasksTable.getItems().addAll(selectTasks.getTasks());

			String msg = "Greedy Solution Results :\n" + "Total Productivity : "
					+ taskScheduler.getTotalProductivityGreedy() + "\n" + "Total Time Used : "
					+ taskScheduler.getTimeGreedy() + " hours\n" + "Selected Tasks : " + selectTasks.getSize();

			resultLabel.setText(msg);
			resultLabel.setStyle(
					"-fx-font-size: 16px; -fx-padding: 15px; -fx-background-color: #D5F5E3; -fx-border-color: #27AE60; -fx-border-radius: 5px; -fx-text-fill: #145A32;");
		}

		VBox layout = new VBox(20);
		layout.setAlignment(Pos.TOP_CENTER);
		layout.setStyle("-fx-padding: 25px; -fx-background-color: #F8F9F9;");
		layout.getChildren().addAll(title, tasksTable, resultLabel);

		borderPane.setCenter(layout);
	}
	
	
	
	
	
	
	
	
	
	
}
