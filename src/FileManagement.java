package DP;
import java.io.File;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.InputMismatchException;
import java.util.Scanner;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class FileManagement {

	public static void showFileManager(BorderPane borderPane, TaskScheduler taskScheduler) {

		Label title = new Label("File Manager");
		Label subtitle = new Label("Upload, load, or manage your tasks file (tasks.txt)");
		Label fileLabel = new Label("No file selected");

		title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #0D47A1;");
		subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");
		fileLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #333; -fx-font-weight: bold;");

		Button selectFileBtn = new Button("Select File");
		Button loadBtn = new Button("Load Tasks");
		Button uploadBtn = new Button("Upload File");
		Button cancelBtn = new Button("Cancel");
		cancelBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; "
				+ "-fx-font-size: 16px; -fx-background-radius: 25; -fx-padding: 10 20;");
		selectFileBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; "
				+ "-fx-font-size: 16px; -fx-background-radius: 25; -fx-padding: 10 20;");
		uploadBtn.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white; "
				+ "-fx-font-size: 16px; -fx-background-radius: 25; -fx-padding: 10 20;");
		loadBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; "
				+ "-fx-font-size: 16px; -fx-background-radius: 25; -fx-padding: 10 20;");

		// File Chooser
		FileChooser chooser = new FileChooser();
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

		final String[] selectedFilePath = { null };

		// Select Button Action
		selectFileBtn.setOnAction(e -> {
			Stage stage = (Stage) selectFileBtn.getScene().getWindow();
			File selectedFile = chooser.showOpenDialog(stage);

			if (selectedFile != null) {
				selectedFilePath[0] = selectedFile.getAbsolutePath();
				fileLabel.setText("Selected File: " + selectedFile.getName());
			}
		});

		loadBtn.setOnAction(e -> {
			if (selectedFilePath[0] == null) {
				AlertManager.showError("No file selected! Please choose a file first.");
			} else {
				FileManagement.fileReader(selectedFilePath[0], taskScheduler);
			}
		});

		uploadBtn.setOnAction(e -> {
			if (selectedFilePath[0] == null) {
				AlertManager.showError("No file selected!");
			} else {
				FileManagement.saveToFile(selectedFilePath[0], taskScheduler);
			}
		});

		cancelBtn.setOnAction(e -> {
			selectedFilePath[0] = null;
			fileLabel.setText("No file selected");
		});

		// Layout
		HBox buttonsRow = new HBox(20, loadBtn, uploadBtn, cancelBtn);
		buttonsRow.setAlignment(Pos.CENTER);

		VBox contentBox = new VBox(20, selectFileBtn, fileLabel, buttonsRow);
		contentBox.setAlignment(Pos.CENTER);
		contentBox.setPadding(new Insets(40));
		contentBox.setMinWidth(800);
		contentBox.setMinHeight(400);
		contentBox.setStyle("-fx-background-color: white; " + "-fx-background-radius: 15; " + "-fx-padding: 20; "
				+ "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 12, 0, 0, 6);");

		VBox finalLayout = new VBox(50, title, subtitle, contentBox);
		finalLayout.setAlignment(Pos.TOP_CENTER);
		finalLayout.setPadding(new Insets(40));

		finalLayout.setStyle("-fx-background-color: linear-gradient(to bottom right, #f5f7fa, #c3cfe2);");

		borderPane.setCenter(finalLayout);
	}

	public static void fileReader(String fileName, TaskScheduler taskScheduler) {

		File file = new File(fileName);
		if (!file.exists()) {
			AlertManager.showError("The file does not exist");
			return;
		}

		// check if the file is empty
		if (file.length() == 0) {
			AlertManager.showError("The file is empty");
			return;
		}

		// scanner object to read input
		Scanner scanner;
		// variable indicating whether the operation completed without exceptions
		boolean noExceptionOccurs = true;

		try {
			scanner = new Scanner(file);

			if (scanner.hasNext()) {

				String firstLine = scanner.nextLine().trim();
				String[] firstLineParts = firstLine.split(",");

				if (firstLineParts.length != 1) {
					AlertManager.showError("First line must contain : number of tasks total hours");
					return;
				}
				try {

					float timeHours = Integer.parseInt(firstLineParts[0].trim());
					taskScheduler.setTotalTimeAvailable(timeHours);

				} catch (NumberFormatException e) {
					AlertManager.showError("Invalid format in first line - must be numbers only");
					return;
				}

			}

			// initialize the counter variable read line
			int lineCount = 2;

			while (scanner.hasNext()) {
				try {
					// read the next line of the file
					String readLine = scanner.nextLine().trim();

					// skip empty lines
					if (readLine.isEmpty()) {
						lineCount++;
						continue;
					}

					// divide the line into parts using a comm
					String[] readParts = readLine.split(",");

					// Trim each part to remove extra spaces
					for (int i = 0; i < readParts.length; i++) {
						readParts[i] = readParts[i].trim();
					}

					if (readParts.length != 3) {
						String message = "Line " + lineCount
								+ " skipped must contain 3 values (task name, time required, productivity value)";
						AlertManager.showError(message);
						lineCount++;
						continue;
					}

					String taskName = readParts[0];

					// validate task name
					if (!Task.isValidTaskName(taskName)) {
						String message = "Line " + lineCount + " skipped invalid task name : " + taskName;
						AlertManager.showError(message);
						lineCount++;
						continue;
					}

					float timeRequired;

					try {

						timeRequired = Float.parseFloat(readParts[1]);
						// validate task time
						if (!Task.isValidTimeRequired(timeRequired)) {
							String message = "Line " + lineCount + " skipped invalid time required : " + timeRequired;
							AlertManager.showError(message);
							lineCount++;
							continue;
						}

					} catch (NumberFormatException e) {
						String message = "Line " + lineCount + " skipped time required must be a number";
						AlertManager.showError(message);
						lineCount++;
						continue;
					}

					int productivityValue;
					try {

						productivityValue = Integer.parseInt(readParts[2]);
						// validate task value
						if (!Task.isValidProductivityValue(productivityValue)) {
							String message = "Line " + lineCount + " skipped invalid productivity value : "
									+ productivityValue;
							AlertManager.showError(message);
							lineCount++;
							continue;
						}

					} catch (NumberFormatException e) {
						String message = "Line " + lineCount + " skipped productivity value must be a number";
						AlertManager.showError(message);
						lineCount++;
						continue;
					}

					// check for duplicate tasks
					if (isTaskDuplicate(taskScheduler.getTasks(), taskName, timeRequired, productivityValue)) {
						String message = "Line " + lineCount + " skipped - duplicate task found: \"" + taskName
								+ "\" (Time: " + timeRequired + " hours, Productivity: " + productivityValue + ")";
						AlertManager.showError(message);
						lineCount++;
						continue;
					}

					// add task
					Task task = new Task(taskName, timeRequired, productivityValue);
					taskScheduler.getTasks().add(task);

					lineCount++;

				} catch (InputMismatchException e) {
					String message = "Line " + lineCount
							+ " was skipped due to input mismatch. Please check the file format " + "\n" + "(" + e
							+ ")";
					AlertManager.showError(message);
					lineCount++;
					continue;
				}

			}

			// close the scanner after reading the file
			scanner.close();
			AlertManager.showInformationMessage("File Loaded Successfully!");

		} catch (FileNotFoundException e) {
			String message = "The file ( " + fileName
					+ " )could not be found please check if the file exists in the specified location and try again "
					+ e.getMessage();
			AlertManager.showError(" File Not Found !! ");
		}

	}

	private static boolean isTaskDuplicate(MyArrayList tasks, String taskName, float timeRequired,
			int productivityValue) {

		for (int i = 0; i < tasks.getSize(); i++) {
			if (tasks.get(i).getTaskName().equalsIgnoreCase(taskName) && tasks.get(i).getTimeRequired() == timeRequired
					&& tasks.get(i).getProductivityValue() == productivityValue) {
				return true;
			}
		}

		return false;
	}

	public static void saveToFile(String fileName, TaskScheduler taskScheduler) {

		if (fileName == null || fileName.trim().isEmpty()) {
			AlertManager.showError("File name cannot be empty.");
			return;
		}

		if (!fileName.toLowerCase().endsWith(".txt")) {
			AlertManager.showError("File must be a .txt file");
			return;
		}

		File file = new File(fileName);

		try (PrintWriter writer = new PrintWriter(file)) {
			writer.println(taskScheduler.getTotalTimeAvailable());

			for (int i = 0; i < taskScheduler.getTasks().getSize(); i++) {
				Task t = taskScheduler.getTasks().get(i);

				writer.println(t.getTaskName() + ", " + (t.getTimeRequired()) + ", " + t.getProductivityValue());
			}
			AlertManager.showInformationMessage("Tasks saved successfully into file!");
		} catch (IOException e) {
			AlertManager.showError("Error saving to file: " + e.getMessage());
		}
	}

}