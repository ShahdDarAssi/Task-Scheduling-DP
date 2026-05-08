package DP;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

public class TaskController {

	private BorderPane borderPane;
	private TaskScheduler taskScheduler;
	private TableView<Task> tasksTable;

	public TaskController(BorderPane borderPane, TaskScheduler taskScheduler) {
		this.borderPane = borderPane;
		this.taskScheduler = taskScheduler;
		this.tasksTable = new TableView<>();
	}

	public void showTasks() {
		if (taskScheduler.getTasks().getSize() == 0) {
			showEmptyTasksView();
		} else {
			showTasksTableView();
		}
	}

	public void showEmptyTasksView() {
		GridPane gridPane = new GridPane();
		gridPane.setHgap(15);
		gridPane.setVgap(15);
		gridPane.setPadding(new Insets(25));
		gridPane.setAlignment(Pos.CENTER);
		gridPane.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #f8fafc);"
				+ "-fx-border-radius: 15;" + "-fx-background-radius: 15;"
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);"
				+ "-fx-border-color: #e2e8f0;" + "-fx-border-width: 1;");

		ImageView icon = new ImageView(new Image("file:Notask.png"));
		icon.setFitWidth(80);
		icon.setFitHeight(80);
		gridPane.add(icon, 0, 0);
		GridPane.setHalignment(icon, HPos.CENTER);

		Label label = new Label("No tasks available!\nUse 'Add Task' or 'Load Tasks' to add tasks.");
		label.setTextAlignment(TextAlignment.CENTER);
		label.setStyle("-fx-font-size: 16px;" + "-fx-text-fill: #64748b;" + "-fx-font-weight: bold;"
				+ "-fx-font-family: 'Segoe UI', sans-serif;");
		gridPane.add(label, 0, 1);
		GridPane.setHalignment(label, HPos.CENTER);

		Button addButton = MainApp.createStyledButton("Add New Task", "#4CAF50", "#45a049");
		addButton.setOnAction(e -> addTask());
		gridPane.add(addButton, 0, 2);
		GridPane.setHalignment(addButton, HPos.CENTER);

		borderPane.setCenter(gridPane);
	}

	private void showTasksTableView() {

		VBox vbox = new VBox(15);
		vbox.setPadding(new Insets(25));
		vbox.setAlignment(Pos.TOP_CENTER);
		vbox.setStyle("-fx-background-color: #f8fafc;");

		HBox headerBox = new HBox(20);
		headerBox.setAlignment(Pos.CENTER);
		headerBox.setPadding(new Insets(0, 0, 20, 0));

		Label titleLabel = new Label("Task Manager");
		titleLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #1e293b; -fx-font-weight: bold;"
				+ "-fx-font-family: 'Segoe UI', sans-serif;");

		headerBox.getChildren().add(titleLabel);

		HBox infoPanel = new HBox(20);
		infoPanel.setAlignment(Pos.CENTER);
		infoPanel.setPadding(new Insets(15));
		infoPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-radius: 10;"
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");

		Label infoLabel = new Label("Total Tasks: " + taskScheduler.getTasks().getSize());
		infoLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #475569; -fx-font-weight: bold;");

		Label timeLabel = new Label("Available Time:");
		timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #475569;");

		TextField timeField = new TextField(taskScheduler.getTotalTimeAvailable() + "");
		MainApp.styleTextField(timeField);
		timeField.setPrefWidth(100);

		Label hoursLabel = new Label("hours");
		hoursLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

		Button updateTimeButton = MainApp.createStyledButton("Update Time", "#4CAF50", "#45a049");

		infoPanel.getChildren().addAll(infoLabel, createSeparator(), timeLabel, timeField, hoursLabel,
				updateTimeButton);

		HBox actionPanel = new HBox(15);
		actionPanel.setAlignment(Pos.CENTER);
		actionPanel.setPadding(new Insets(10, 0, 10, 0));

		Button addButton = MainApp.createStyledButton(" Add Task", "#6366f1", "#4f46e5");
		Button editButton = MainApp.createStyledButton(" Edit Task", "#f59e0b", "#d97706");
		Button deleteButton = MainApp.createStyledButton(" Delete Task", "#ef4444", "#dc2626");

		actionPanel.getChildren().addAll(addButton, editButton, deleteButton);

		MainApp.createTasksTable(taskScheduler.getTasks(), tasksTable);

		tasksTable.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-radius: 10;"
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");

		Label resultsLabel = new Label("Showing all tasks");
		resultsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-style: italic;");
		resultsLabel.setPadding(new Insets(5, 0, 0, 0));

		vbox.getChildren().addAll(headerBox, infoPanel, actionPanel, resultsLabel, tasksTable);
		borderPane.setCenter(vbox);

		updateTimeButton.setOnAction(e -> updateTotalTime(timeField));

		addButton.setOnAction(e -> addTask());

		editButton.setOnAction(e -> {
			Task selected = tasksTable.getSelectionModel().getSelectedItem();
			if (selected != null) {
				updateTask(selected);
			} else {
				AlertManager.showError("Please select a task to edit.");
			}
		});

		deleteButton.setOnAction(e -> {
			Task selected = tasksTable.getSelectionModel().getSelectedItem();
			if (selected != null) {
				deleteTaskWithConfirmation(selected);
			} else {
				AlertManager.showError("Please select a task to delete.");
			}
		});

	}

	private void updateTotalTime(TextField timeField) {
		try {
			float newTime = Float.parseFloat(timeField.getText());
			if (newTime > 0) {

				if (AlertManager
						.showConfirmation("Are you sure you want to change available time to " + newTime + " hours?")) {
					taskScheduler.setTotalTimeAvailable(newTime);
					AlertManager.showInformationMessage("Available time updated to " + newTime + " hours");
				}
			} else {
				AlertManager.showError("Time must be greater than 0!");
				timeField.setText(String.valueOf(taskScheduler.getTotalTimeAvailable()));
			}
		} catch (NumberFormatException ex) {
			AlertManager.showError("Please enter a valid number for time");
			timeField.setText(String.format("%.2f", taskScheduler.getTotalTimeAvailable()));

		}
	}

	private void deleteTaskWithConfirmation(Task task) {

		if (AlertManager.showConfirmation("Are you sure you want to delete task")) {
			if (taskScheduler.getTasks().delete(task)) {
				tasksTable.getItems().remove(task);
				AlertManager.showInformationMessage("Task deleted successfully");
				showTasks();
			} else {
				AlertManager.showError("Failed to delete task");
			}
		}
	}

	private void updateTask(Task task) {

		VBox mainContainer = new VBox(20);
		mainContainer.setAlignment(Pos.TOP_CENTER);
		mainContainer.setPadding(new Insets(30));
		mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #fff7ed, #fed7aa);");

		VBox headerBox = new VBox(10);
		headerBox.setAlignment(Pos.CENTER);

		ImageView imageView = new ImageView(new Image("file:edit_icon.png")); // أو استخدم "file:Add Task.png"
		imageView.setFitHeight(120);
		imageView.setFitWidth(120);

		Label titleLabel = new Label("Edit Task");
		titleLabel.setStyle("-fx-font-size: 28px; -fx-text-fill: #7c2d12; -fx-font-weight: bold;"
				+ "-fx-font-family: 'Segoe UI', sans-serif;");

		Label subTitleLabel = new Label("Update the task details below");
		subTitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #9a3412; -fx-font-weight: normal;");

		headerBox.getChildren().addAll(imageView, titleLabel, subTitleLabel);

		GridPane formGrid = new GridPane();
		formGrid.setHgap(20);
		formGrid.setVgap(20);
		formGrid.setPadding(new Insets(30, 40, 30, 40));
		formGrid.setStyle("-fx-background-color: white;" + "-fx-border-radius: 15;" + "-fx-background-radius: 15;"
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);"
				+ "-fx-border-color: #fdba74;" + "-fx-border-width: 2;");

		TextField nameField = new TextField(task.getTaskName());
		TextField timeField = new TextField(String.valueOf(task.getTimeRequired()));
		TextField valueField = new TextField(String.valueOf(task.getProductivityValue()));

		Label nameLabel = createFormLabel("Task Name");
		Label timeLabel = createFormLabel("Time Required (hours)");
		Label valueLabel = createFormLabel("Productivity Value");

		MainApp.styleTextField(nameField);
		MainApp.styleTextField(timeField);
		MainApp.styleTextField(valueField);

		formGrid.add(nameLabel, 0, 0);
		formGrid.add(nameField, 1, 0);
		formGrid.add(timeLabel, 0, 1);
		formGrid.add(timeField, 1, 1);
		formGrid.add(valueLabel, 0, 2);
		formGrid.add(valueField, 1, 2);

		HBox currentValuesBox = new HBox(20);
		currentValuesBox.setAlignment(Pos.CENTER);
		currentValuesBox.setPadding(new Insets(15, 0, 5, 0));

		Label currentTimeLabel = new Label("Current: " + (task.getTimeRequired()) + " hours");
		Label currentValueLabel = new Label("Current Value: " + task.getProductivityValue());

		currentTimeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #d97706; -fx-font-weight: bold;");
		currentValueLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #d97706; -fx-font-weight: bold;");

		currentValuesBox.getChildren().addAll(currentTimeLabel, currentValueLabel);
		formGrid.add(currentValuesBox, 0, 3, 2, 1);

		HBox buttonBox = new HBox(20);
		buttonBox.setAlignment(Pos.CENTER);
		buttonBox.setPadding(new Insets(20, 0, 0, 0));

		Button saveButton = MainApp.createStyledButton("Save Changes", "#f59e0b", "#d97706");
		Button cancelButton = MainApp.createStyledButton("Cancel", "#6b7280", "#4b5563");
		Button resetButton = MainApp.createStyledButton("Reset", "#94a3b8", "#64748b");

		buttonBox.getChildren().addAll(saveButton, resetButton, cancelButton);
		formGrid.add(buttonBox, 0, 4, 2, 1);

		mainContainer.getChildren().addAll(headerBox, formGrid);

		borderPane.setCenter(mainContainer);

		saveButton.setOnAction(e -> {
			if (MainApp.isValidTaskInput(nameField, timeField, valueField)) {

				if (AlertManager.showConfirmation("Are you sure you want to update this task?")) {
					task.setTaskName(nameField.getText());
					task.setTimeRequired((Float.parseFloat(timeField.getText())));
					task.setProductivityValue(Integer.parseInt(valueField.getText()));

					tasksTable.refresh();
					AlertManager.showInformationMessage("Task updated successfully!");
					//Return to main view
					showTasks(); 
				}
			}
		});

		resetButton.setOnAction(e -> {

			nameField.setText(task.getTaskName());
			timeField.setText(String.valueOf(task.getTimeRequired()));
			valueField.setText(String.valueOf(task.getProductivityValue()));
			AlertManager.showInformationMessage("Form reset to original values");
		});

		cancelButton.setOnAction(e -> {

			if (AlertManager.showConfirmation("Are you sure you want to discard all changes?")) {
				showTasks();
			}
		});

		addRealTimeValidation(nameField, timeField, valueField);
	}

	private void addRealTimeValidation(TextField nameField, TextField timeField, TextField valueField) {

		nameField.textProperty().addListener((observable, oldValue, newValue) -> {
			if (newValue.trim().isEmpty()) {
				nameField.setStyle(
						"-fx-background-color: #fef2f2; -fx-border-color: #dc2626; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 15; -fx-font-size: 14;");
			} else {
				MainApp.styleTextField(nameField);
			}
		});

		timeField.textProperty().addListener((observable, oldValue, newValue) -> {
			try {
				if (!newValue.isEmpty()) {
					double time = Double.parseDouble(newValue);
					if (time <= 0) {
						timeField.setStyle(
								"-fx-background-color: #fef2f2; -fx-border-color: #dc2626; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 15; -fx-font-size: 14;");
					} else {
						MainApp.styleTextField(timeField);
					}
				}
			} catch (NumberFormatException e) {
				timeField.setStyle(
						"-fx-background-color: #fef2f2; -fx-border-color: #dc2626; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 15; -fx-font-size: 14;");
			}
		});

		valueField.textProperty().addListener((observable, oldValue, newValue) -> {
			try {
				if (!newValue.isEmpty()) {
					int value = Integer.parseInt(newValue);
					if (value <= 0) {
						valueField.setStyle(
								"-fx-background-color: #fef2f2; -fx-border-color: #dc2626; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 15; -fx-font-size: 14;");
					} else {
						MainApp.styleTextField(valueField);
					}
				}
			} catch (NumberFormatException e) {
				valueField.setStyle(
						"-fx-background-color: #fef2f2; -fx-border-color: #dc2626; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 15; -fx-font-size: 14;");
			}
		});
	}

	public void addTask() {
		VBox mainContainer = new VBox(20);
		mainContainer.setAlignment(Pos.TOP_CENTER);
		mainContainer.setPadding(new Insets(30));
		mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #f0f9ff, #e0f2fe);");

		VBox headerBox = new VBox(10);
		headerBox.setAlignment(Pos.CENTER);

		ImageView imageView = new ImageView(new Image("file:Add Task.png"));
		imageView.setFitHeight(120);
		imageView.setFitWidth(120);

		Label titleLabel = new Label("Add New Task");
		titleLabel.setStyle("-fx-font-size: 28px; -fx-text-fill: #1e293b; -fx-font-weight: bold;"
				+ "-fx-font-family: 'Segoe UI', sans-serif;");

		headerBox.getChildren().addAll(imageView, titleLabel);

		GridPane formGrid = new GridPane();
		formGrid.setHgap(20);
		formGrid.setVgap(20);
		formGrid.setPadding(new Insets(30, 40, 30, 40));
		formGrid.setStyle("-fx-background-color: white;" + "-fx-border-radius: 15;" + "-fx-background-radius: 15;"
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);"
				+ "-fx-border-color: #e2e8f0;" + "-fx-border-width: 1;");

		String[] labels = { "Task Name", "Time Required (hours)", "Productivity Value" };
		TextField[] fields = { new TextField(), new TextField(), new TextField() };

		for (int i = 0; i < labels.length; i++) {
			Label label = new Label(labels[i]);
			label.setStyle("-fx-font-size: 14px; -fx-text-fill: #475569; -fx-font-weight: bold;");

			fields[i].setPromptText("Enter " + labels[i].toLowerCase() + "...");
			MainApp.styleTextField(fields[i]);

			formGrid.add(label, 0, i);
			formGrid.add(fields[i], 1, i);
		}

		HBox buttonBox = new HBox(15);
		buttonBox.setAlignment(Pos.CENTER);

		Button addButton = MainApp.createStyledButton("Add Task", "#4CAF50", "#45a049");
		Button cancelButton = MainApp.createStyledButton("Cancel", "#6b7280", "#4b5563");

		buttonBox.getChildren().addAll(addButton, cancelButton);
		formGrid.add(buttonBox, 0, 3, 2, 1);

		mainContainer.getChildren().addAll(headerBox, formGrid);
		borderPane.setCenter(mainContainer);

		addButton.setOnAction(e -> {
			if (MainApp.isValidTaskInput(fields[0], fields[1], fields[2])) {

				if (AlertManager.showConfirmation("Are you sure you want to add this task?")) {
					Task task = new Task(fields[0].getText(), Float.parseFloat(fields[1].getText()),
							Integer.parseInt(fields[2].getText()));

					taskScheduler.addTask(task);
					AlertManager.showInformationMessage("Task added successfully!");
					showTasks();
				}
			}
		});

		cancelButton.setOnAction(e -> showTasks());
	}

	private Label createFormLabel(String text) {
		Label label = new Label(text);
		label.setStyle("-fx-font-size: 14px; -fx-text-fill: #7c2d12; -fx-font-weight: bold;");
		return label;
	}

	private Separator createSeparator() {
		Separator separator = new Separator();
		separator.setOrientation(Orientation.VERTICAL);
		separator.setPrefHeight(20);
		return separator;
	}

}
