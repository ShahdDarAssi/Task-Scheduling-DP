package DP;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ComparisonScreen {

	private BorderPane borderPane;
	private TaskScheduler taskScheduler;

	public ComparisonScreen(BorderPane borderPane, TaskScheduler taskScheduler) {
		this.borderPane = borderPane;
		this.taskScheduler = taskScheduler;
	}

	public void createComparisonScreen() {

		if (taskScheduler.getTasks().getSize() == 0) {
			new TaskController(borderPane, taskScheduler).showEmptyTasksView();

			return;
		}

		Label title = new Label("DP vs Greedy Comparison");
		title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2C3E50; -fx-alignment: center;");

		Label dpTitle = new Label("DP Solution");
		dpTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27AE60;");

		TableView<Task> dpTable = new TableView<>();
		dpTable.setPrefHeight(150);
		dpTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		dpTable.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #27AE60; -fx-border-width: 1px;");

		TableColumn<Task, String> dpNameColumn = new TableColumn<>("Task");
		dpNameColumn.setCellValueFactory(new PropertyValueFactory<>("taskName"));
		dpNameColumn.setPrefWidth(100);

		TableColumn<Task, Float> dpTimeColumn = new TableColumn<>("Time");
		dpTimeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRequired"));
		dpTimeColumn.setPrefWidth(60);

		TableColumn<Task, Number> dpProductivityColumn = new TableColumn<>("Prod");
		dpProductivityColumn.setCellValueFactory(new PropertyValueFactory<>("productivityValue"));
		dpProductivityColumn.setPrefWidth(60);

		dpTable.getColumns().addAll(dpNameColumn, dpTimeColumn, dpProductivityColumn);

		Label dpResultLabel = new Label();
		dpResultLabel.setStyle(
				"-fx-font-size: 12px; -fx-padding: 8px; -fx-background-color: #D5F5E3; -fx-border-color: #27AE60; -fx-text-fill: #145A32;");
		dpResultLabel.setMaxWidth(Double.MAX_VALUE);

		Label greedyTitle = new Label("Greedy Solution");
		greedyTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #E74C3C;");

		TableView<Task> greedyTable = new TableView<>();
		greedyTable.setPrefHeight(150);
		greedyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		greedyTable.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E74C3C; -fx-border-width: 1px;");

		TableColumn<Task, String> greedyNameColumn = new TableColumn<>("Task");
		greedyNameColumn.setCellValueFactory(new PropertyValueFactory<>("taskName"));
		greedyNameColumn.setPrefWidth(100);

		TableColumn<Task, Number> greedyTimeColumn = new TableColumn<>("Time");
		greedyTimeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRequired"));
		greedyTimeColumn.setPrefWidth(60);

		TableColumn<Task, Number> greedyProdColumn = new TableColumn<>("Prod");
		greedyProdColumn.setCellValueFactory(new PropertyValueFactory<>("productivityValue"));
		greedyProdColumn.setPrefWidth(60);

		greedyTable.getColumns().addAll(greedyNameColumn, greedyTimeColumn, greedyProdColumn);

		Label greedyResultLabel = new Label();
		greedyResultLabel.setStyle(
				"-fx-font-size: 12px; -fx-padding: 8px; -fx-background-color: #FADBD8; -fx-border-color: #E74C3C; -fx-text-fill: #C0392B;");
		greedyResultLabel.setMaxWidth(Double.MAX_VALUE);

		Label comparisonTitle = new Label("Comparison Summary");
		comparisonTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2980B9;");

		Label comparisonLabel = new Label();
		comparisonLabel.setStyle(
				"-fx-font-size: 12px; -fx-padding: 10px; -fx-background-color: #EBF5FB; -fx-border-color: #3498DB; -fx-text-fill: #2C3E50;");
		comparisonLabel.setMaxWidth(Double.MAX_VALUE);

		taskScheduler.solveWithDP();
		MyArrayList dpTasks = taskScheduler.getSelectedTasks();
		MyArrayList greedyTasks = taskScheduler.solveWithGreedy();

		if (dpTasks != null && !dpTasks.isEmpty()) {
			dpTable.getItems().clear();
			for (int i = 0; i < dpTasks.getSize(); i++) {
				Task task = dpTasks.get(i);
				if (task != null) {
					dpTable.getItems().add(task);
				}
			}

			String dpMsg = "Prod: " + taskScheduler.getMaximumProductivity() + " | Time: " + taskScheduler.getTimeDp()
					+ "h" + " | Tasks: " + dpTasks.getSize();
			dpResultLabel.setText(dpMsg);
		} else {
			dpTable.setPlaceholder(new Label("No tasks"));
			dpResultLabel.setText("No DP solution");
		}

		if (greedyTasks != null && !greedyTasks.isEmpty()) {
			greedyTable.getItems().clear();
			for (int i = 0; i < greedyTasks.getSize(); i++) {
				Task task = greedyTasks.get(i);
				if (task != null) {
					greedyTable.getItems().add(task);
				}
			}

			String greedyMsg = "Prod: " + taskScheduler.getTotalProductivityGreedy() + " | Time: "
					+ taskScheduler.getTimeGreedy() + "h" + " | Tasks: " + greedyTasks.getSize();
			greedyResultLabel.setText(greedyMsg);
		} else {
			greedyTable.setPlaceholder(new Label("No tasks"));
			greedyResultLabel.setText("No Greedy solution");
		}

		if (dpTasks != null && greedyTasks != null && dpTasks.getSize() > 0 && greedyTasks.getSize() > 0) {

			int dpProductivity = taskScheduler.getMaximumProductivity();
			int greedyProductivity = taskScheduler.getTotalProductivityGreedy();
			int productivityDifference = dpProductivity - greedyProductivity;

			StringBuilder comparisonMsg = new StringBuilder();
			comparisonMsg.append("DP: " + dpProductivity + " points , " + taskScheduler.getTimeDp() + "h\n");
			comparisonMsg
					.append("Greedy: " + greedyProductivity + " points , " + taskScheduler.getTimeGreedy() + "h\n\n");
			if (productivityDifference > 0) {
				comparisonMsg.append("DP better by +" + productivityDifference + " points");
			} else if (productivityDifference < 0) {
				comparisonMsg.append("Greedy better by +" + Math.abs(productivityDifference) + " points");
			} else {
				comparisonMsg.append("Same productivity");
			}

			comparisonLabel.setText(comparisonMsg.toString());
		} else {
			comparisonLabel.setText("No comparison possible");
		}

		VBox dpSection = new VBox(5);
		dpSection.setStyle("-fx-padding: 10px;");
		dpSection.getChildren().addAll(dpTitle, dpTable, dpResultLabel);

		VBox greedySection = new VBox(5);
		greedySection.setStyle("-fx-padding: 10px;");
		greedySection.getChildren().addAll(greedyTitle, greedyTable, greedyResultLabel);

		HBox solutionsLayout = new HBox(10);
		solutionsLayout.setAlignment(Pos.TOP_CENTER);
		solutionsLayout.getChildren().addAll(dpSection, greedySection);

		VBox comparisonSection = new VBox(5);
		comparisonSection.setStyle("-fx-padding: 10px;");
		comparisonSection.getChildren().addAll(comparisonTitle, comparisonLabel);

		VBox mainLayout = new VBox(10);
		mainLayout.setAlignment(Pos.TOP_CENTER);
		mainLayout.setStyle("-fx-padding: 15px;");
		mainLayout.getChildren().addAll(title, solutionsLayout, comparisonSection);

		borderPane.setCenter(mainLayout);
	}
}
