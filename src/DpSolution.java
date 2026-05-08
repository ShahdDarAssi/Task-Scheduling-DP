package DP;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class DpSolution {

	private BorderPane borderPane;
	private TaskScheduler taskScheduler;
	private TableView<Task> tasksTable;

	public DpSolution(BorderPane borderPane, TaskScheduler taskScheduler) {
		this.borderPane = borderPane;
		this.taskScheduler = taskScheduler;
		this.tasksTable = new TableView<>();
	}

	public void showDPSolveScreen() {

		if (taskScheduler.getTasks().getSize() == 0) {
			new TaskController(borderPane, taskScheduler).showEmptyTasksView();
			return;
		}

		taskScheduler.solveWithDP();

		VBox mainContainer = new VBox(20);
		mainContainer.setAlignment(Pos.CENTER);
		mainContainer.setStyle("-fx-background-color: #F7FAFC; -fx-padding: 20;");

		Text header = new Text("Dynamic Programming Solution");
		header.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-fill: #2D3748;");

		TextArea recurrenceFormula = new TextArea("dp[t] = max(dp[t],dp[t - time] + value)");
		recurrenceFormula.setEditable(false);
		recurrenceFormula.setPrefHeight(60);
		recurrenceFormula.setStyle("-fx-font-family: Consolas; -fx-font-size: 14px;"
				+ "-fx-background-color: white; -fx-border-color: #CBD5E0;");

		HBox statsBox = new HBox(40);
		statsBox.setAlignment(Pos.CENTER);

		Label timeLabel = new Label("Total Time Available: " + taskScheduler.getTotalTimeAvailable() + " hours");
		Label tasksLabel = new Label("Tasks Count: " + taskScheduler.getTasks().getSize());
		Label valueLabel = new Label("Maximum Productivity: " + taskScheduler.getMaximumProductivity());

		timeLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");
		tasksLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");
		valueLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");

		statsBox.getChildren().addAll(tasksLabel, timeLabel, valueLabel);

		TableView<Task> selectedTasksTable = createSelectedTasksTable();

		mainContainer.getChildren().addAll(header, recurrenceFormula, statsBox, selectedTasksTable);

		borderPane.setCenter(mainContainer);
	}

	private TableView<Task> createSelectedTasksTable() {
		TableView<Task> table = new TableView<>();
		table.setStyle("-fx-background-color: #A5BFCC; -fx-border-color: #7E99A3; -fx-border-width: 3px;");
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

		TableColumn<Task, String> nameColumn = new TableColumn<>("Task Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("taskName"));
		nameColumn.setPrefWidth(200);

		TableColumn<Task, Float> timeColumn = new TableColumn<>("Time (hours)");
		timeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRequired"));
		timeColumn.setPrefWidth(150);

		TableColumn<Task, Integer> productivityColumn = new TableColumn<>("Productivity");
		productivityColumn.setCellValueFactory(new PropertyValueFactory<>("productivityValue"));
		productivityColumn.setPrefWidth(150);

		table.getColumns().addAll(nameColumn, timeColumn, productivityColumn);

		ObservableList<Task> tasks = FXCollections.observableArrayList();
		MyArrayList selectedTasks = taskScheduler.getSelectedTasks();

		if (selectedTasks != null) {
			for (int i = 0; i < selectedTasks.getSize(); i++) {
				Task task = selectedTasks.get(i);
				if (task != null) {
					tasks.add(task);
				}
			}
		}

		table.setItems(tasks);
		return table;
	}

	public void showDPScreen() {

		if (taskScheduler.getTasks().getSize() == 0) {
			new TaskController(borderPane, taskScheduler).showEmptyTasksView();

			return;
		}
		taskScheduler.solveWithDP();

		VBox mainContainer = new VBox(20);
		mainContainer.setAlignment(Pos.CENTER);
		mainContainer.setStyle("-fx-background-color: #F7FAFC; -fx-padding: 20;");

		Text header = new Text("Dynamic Programming Solution");
		header.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-fill: #2D3748;");

		TextArea recurrenceFormula = new TextArea("dp[t] = max(dp[t],dp[t - time] + value)");
		recurrenceFormula.setEditable(false);
		recurrenceFormula.setPrefHeight(60);
		recurrenceFormula.setStyle("-fx-font-family: Consolas; -fx-font-size: 14px;"
				+ "-fx-background-color: white; -fx-border-color: #CBD5E0;");

		TableView<ObservableList<String>> dpTable = createDPTableView();
		dpTable.setPrefWidth(800);
		dpTable.setPrefHeight(400);

		ScrollPane scroll = new ScrollPane(dpTable);
		scroll.setFitToWidth(true);
		scroll.setFitToHeight(true);
		scroll.setPannable(true);
		scroll.setStyle("-fx-background: #F7FAFC;");

		Button showSelectedTasksButton = new Button("Show Selected Tasks");
		showSelectedTasksButton.setStyle("-fx-background-color: #2B6CB0; -fx-text-fill: white;"
				+ "-fx-padding: 10 20; -fx-background-radius: 8;");

		showSelectedTasksButton.setOnAction(e -> showSelectedTasksScreen());

		mainContainer.getChildren().addAll(header, recurrenceFormula, scroll, showSelectedTasksButton);

		borderPane.setCenter(mainContainer);
	}

	private void showSelectedTasksScreen() {
		VBox container = new VBox(20);
		container.setAlignment(Pos.CENTER);
		container.setStyle("-fx-background-color: #F7FAFC; -fx-padding: 20;");

		Text header = new Text("Selected Tasks");
		header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #2D3748;");

		HBox statsBox = new HBox(30);
		statsBox.setAlignment(Pos.CENTER);

		Label productivityLabel = new Label("Total Productivity: " + taskScheduler.getMaximumProductivity());
		Label timeLabel = new Label("Total Time Used: " + taskScheduler.getTimeDp() + " hours");
		Label tasksLabel = new Label("Tasks Selected: " + taskScheduler.getSelectedTasks().getSize());

		productivityLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");
		timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");
		tasksLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2B6CB0;");

		statsBox.getChildren().addAll(tasksLabel, timeLabel, productivityLabel);

		TableView<Task> selectedTable = createSelectedTasksTable();
		selectedTable.setPrefHeight(300);

		Button backButton = new Button("Back to DP Table");
		backButton.setStyle("-fx-background-color: #4A5568; -fx-text-fill: white;"
				+ "-fx-padding: 10 20; -fx-background-radius: 8;");
		backButton.setOnAction(e -> showDPScreen());

		container.getChildren().addAll(header, statsBox, selectedTable, backButton);
		borderPane.setCenter(container);
	}

	private TableView<ObservableList<String>> createDPTableView() {
		int[] dp = taskScheduler.getDp();

		if (dp == null || dp.length == 0) {
			AlertManager.showError("DP array is empty. Cannot display.");
			return new TableView<>();
		}

		TableView<ObservableList<String>> tableView = new TableView<>();
		tableView.setStyle("-fx-background-color: #A5BFCC; -fx-border-color: #7E99A3; -fx-border-width: 3px;");
		tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

		TableColumn<ObservableList<String>, String> timeColumn = new TableColumn<>("Time");
		timeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().get(0)));
		tableView.getColumns().add(timeColumn);

		TableColumn<ObservableList<String>, String> valueColumn = new TableColumn<>("Max Productivity");
		valueColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().get(1)));
		tableView.getColumns().add(valueColumn);

		ObservableList<ObservableList<String>> tableData = FXCollections.observableArrayList();
		for (int t = 0; t < dp.length; t++) {
			ObservableList<String> row = FXCollections.observableArrayList();
			row.add("T" + t);
			row.add(String.valueOf(dp[t]));
			tableData.add(row);
		}

		tableView.setItems(tableData);
		return tableView;
	}
}