package DP;

import java.io.File;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainApp extends Application {

	private Stage primaryStage;
	private TaskScheduler taskScheduler = new TaskScheduler();
	private BorderPane borderPane = new BorderPane();
	TableView<Task> tasksTable = new TableView<>();

	@Override
	public void start(Stage primaryStage) throws Exception {

		this.primaryStage = primaryStage;

		// left side
		Button buttonViewTasks = new Button("Tasks Manager");
		Button buttonFileManager = new Button("File Manager");
		Button buttonSolveDP = new Button("Solve with DP");
		Button buttonShowDPTable = new Button("Show DP Table");
		Button buttonSolveGreedy = new Button("Solve with Greedy");
		Button buttoncompare = new Button("Compare");
		Button buttonExit = new Button("Exit");

		StyleButton(buttonViewTasks);
		StyleButton(buttonFileManager);
		StyleButton(buttonSolveDP);
		StyleButton(buttonShowDPTable);
		StyleButton(buttonSolveGreedy);
		StyleButton(buttoncompare);

		buttonExit.setStyle(
				"-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
		buttonExit.setMaxWidth(Double.MAX_VALUE);

		VBox options = new VBox(30, buttonViewTasks, buttonFileManager, buttonSolveDP, buttonShowDPTable,
				buttonSolveGreedy, buttoncompare, buttonExit);
		options.setPrefWidth(300);
		options.setPadding(new Insets(50));
		options.setStyle("-fx-background-color: #1c1c1c;");

		borderPane.setLeft(options);

		addButtonListeners(buttonViewTasks, buttonFileManager, buttonSolveDP, buttonShowDPTable, buttonSolveGreedy,
				buttoncompare, buttonExit);

		// top bar
		HBox topBar = new HBox();
		topBar.setPadding(new Insets(15, 25, 15, 25));
		topBar.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-backdrop-filter: blur(10px);");

		Label title = new Label("Intelligent Daily Task Scheduler");
		title.setStyle("-fx-font-size: 28px; -fx-text-fill: #0d47a1; -fx-font-weight: bold;");

		Label subtitle = new Label("Optimize your day");
		subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #555;");

		Button startBtn = new Button("Start Planning");
		startBtn.setStyle("-fx-background-color: linear-gradient(to right, #1976d2, #42a5f5);"
				+ "-fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 20; "
				+ "-fx-font-size: 14px; -fx-cursor: hand;");

		startBtn.setOnAction(e -> FileManagement.showFileManager(borderPane, taskScheduler));

		VBox center = new VBox(15, title, subtitle, startBtn);
		center.setAlignment(Pos.CENTER);
		center.setPadding(new Insets(40));

		borderPane.setCenter(center);

		// scene
		Scene scene = new Scene(borderPane, 1100, 700);
		primaryStage.setTitle("Intelligent Task Scheduler");
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	private void addButtonListeners(Button buttontasks, Button buttonfileManager, Button buttonsolveDP,
			Button buttonShowDPTable, Button buttonsolveGreedy, Button compare, Button buttonexit) {

		// show tasks manager
		buttontasks.setOnAction(e -> new TaskController(borderPane, taskScheduler).showTasks());

		// file manager tasks
		buttonfileManager.setOnAction(e -> FileManagement.showFileManager(borderPane, taskScheduler));

		// solve with Dynamic Programming
		buttonsolveDP.setOnAction(e -> new DpSolution(borderPane, taskScheduler).showDPSolveScreen());

		// show DP table
		buttonShowDPTable.setOnAction(e -> new DpSolution(borderPane, taskScheduler).showDPScreen());

		// solve with Greedy
		buttonsolveGreedy.setOnAction(e -> new Greedy(borderPane, taskScheduler).createGreedyScreen());

		// compare
		compare.setOnAction(e -> new ComparisonScreen(borderPane, taskScheduler).createComparisonScreen());

		// exit
		buttonexit.setOnAction(e -> primaryStage.close());
	}

	public static void createTasksTable(MyArrayList myTasks, TableView<Task> tasksTable) {

		if (tasksTable == null) {
			tasksTable = new TableView<>();
		} else {
			tasksTable.getItems().clear();
			tasksTable.getColumns().clear();
		}

		tasksTable.setStyle(
				"-fx-background-color: #A5BFCC; -fx-border-color: #7E99A3; -fx-border-width: 3px; -fx-cell-spacing: 100px");
		tasksTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

		TableColumn<Task, String> nameColumn = new TableColumn<>("Task Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("taskName"));

		TableColumn<Task, Float> timeColumn = new TableColumn<>("Time (hours)");
		timeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRequired"));

		TableColumn<Task, Number> productivityColumn = new TableColumn<>("Productivity");
		productivityColumn.setCellValueFactory(new PropertyValueFactory<>("productivityValue"));

		tasksTable.getColumns().addAll(nameColumn, timeColumn, productivityColumn);

		refreshTable(myTasks, tasksTable);
	}

	private static void refreshTable(MyArrayList myTasks, TableView<Task> tasksTable) {

		ObservableList<Task> observableList = FXCollections.observableArrayList();

		for (int i = 0; i < myTasks.getSize(); i++) {
			Task task = myTasks.get(i);
			if (task != null) {
				observableList.add(task);
			}
		}
		tasksTable.setItems(observableList);
	}

	public static boolean isValidTaskInput(TextField nameField, TextField timeField, TextField valueField) {
		if (nameField.getText().trim().isEmpty()) {
			AlertManager.showError("Task name cannot be empty!");
			return false;
		}

		try {
			double time = Double.parseDouble(timeField.getText());
			if (time <= 0) {
				AlertManager.showError("Time must be greater than 0!");
				return false;
			}
		} catch (NumberFormatException e) {
			AlertManager.showError("Please enter a valid number for time!");
			return false;
		}

		try {
			int value = Integer.parseInt(valueField.getText());
			if (value <= 0) {
				AlertManager.showError("Productivity value must be greater than 0!");
				return false;
			}
		} catch (NumberFormatException e) {
			AlertManager.showError("Please enter a valid number for productivity value!");
			return false;
		}

		return true;
	}

	private void StyleButton(Button button) {
		button.setStyle("-fx-background-color: #222; -fx-text-fill: white;");
		button.setMaxWidth(Double.MAX_VALUE);

		button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #555; -fx-text-fill: white;"));
		button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #222; -fx-text-fill: white;"));
	}

	public static Button createStyledButton(String text, String backgroundColor, String hoverColor) {
		Button button = new Button(text);
		button.setStyle("-fx-background-color: " + backgroundColor + ";" + "-fx-text-fill: white;"
				+ "-fx-font-weight: bold;" + "-fx-background-radius: 8;" + "-fx-padding: 10 20 10 20;"
				+ "-fx-font-size: 14px; -fx-cursor: hand;");

		button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: " + hoverColor + ";"
				+ "-fx-text-fill: white;" + "-fx-font-weight: bold;" + "-fx-background-radius: 8;"
				+ "-fx-padding: 10 20 10 20;" + "-fx-font-size: 14px; -fx-cursor: hand;"));

		button.setOnMouseExited(e -> button.setStyle("-fx-background-color: " + backgroundColor + ";"
				+ "-fx-text-fill: white;" + "-fx-font-weight: bold;" + "-fx-background-radius: 8;"
				+ "-fx-padding: 10 20 10 20;" + "-fx-font-size: 14px; -fx-cursor: hand;"));

		return button;
	}

	public static void styleTextField(TextField textField) {
		textField.setStyle("-fx-background-color: #ffffff; " + "-fx-border-color: #cbd5e1; " + "-fx-border-radius: 8; "
				+ "-fx-background-radius: 8; " + "-fx-padding: 10 15; " + "-fx-font-size: 14; "
				+ "-fx-pref-width: 200;");
	}

	public static void main(String[] args) {
		launch(args);
	}

}
