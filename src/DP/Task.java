package DP;

public class Task {

	private String taskName;
	private float timeRequired;
	private int productivityValue;

	public Task() {
	}

	public Task(String taskName, float timeRequired, int productivityValue) {
		this.taskName = taskName;
		this.timeRequired = timeRequired;
		this.productivityValue = productivityValue;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public float getTimeRequired() {
		return timeRequired;
	}

	public void setTimeRequired(float timeRequired) {
		this.timeRequired = timeRequired;
	}

	public int getProductivityValue() {
		return productivityValue;
	}

	public void setProductivityValue(int productivityValue) {
		this.productivityValue = productivityValue;
	}

	public static boolean isValidTaskName(String taskName) {

		if (taskName == null || taskName.trim().isEmpty()) {
			return false;
		}

		if (taskName.trim().length() < 2) {
			return false;
		}

		return true;
	}

	public static boolean isValidTimeRequired(float timeRequired) {

		if (timeRequired <= 0) {
			return false;
		}
		return true;
	}

	public static boolean isValidProductivityValue(int productivityValue) {

		if (productivityValue <= 0) {
			return false;
		}

		return true;
	}

	public int getTimeInUnits() {
		return (int) (timeRequired * 2);
	}

	public static float unitsToTime(int units) {
		return units * 0.5f;
	}

}
