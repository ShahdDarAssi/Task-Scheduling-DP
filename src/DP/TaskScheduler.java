package DP;

import java.util.Arrays;

public class TaskScheduler {

	private MyArrayList tasks;
	private float totalTimeAvailable = 0f;
	private int[] dp;
	private boolean[][] selected;
	private MyArrayList selectedTasks;
	private int totalProductivityGreedy = 0;
	private float timeGreedy = 0f;
	private int maximumProductivity = 0;
	private float timeDp = 0f;

	public TaskScheduler() {
		this.tasks = new MyArrayList();
	}

	public MyArrayList getTasks() {
		return tasks;
	}

	public void setTasks(MyArrayList tasks) {
		this.tasks = tasks;
	}

	public float getTotalTimeAvailable() {
		return totalTimeAvailable;
	}

	public void setTotalTimeAvailable(float totalTimeAvailable) {
		this.totalTimeAvailable = totalTimeAvailable;
	}

	public int[] getDp() {
		return dp;
	}

	public void setDp(int[] dp) {
		this.dp = dp;
	}

	public MyArrayList getSelectedTasks() {
		return selectedTasks;
	}

	public void setSelectedTasks(MyArrayList selectedTasks) {
		this.selectedTasks = selectedTasks;
	}

	public int getTotalProductivityGreedy() {
		return totalProductivityGreedy;
	}

	public void setTotalProductivityGreedy(int totalProductivityGreedy) {
		this.totalProductivityGreedy = totalProductivityGreedy;
	}

	public float getTimeGreedy() {
		return timeGreedy;
	}

	public void setTimeGreedy(float timeGreedy) {
		this.timeGreedy = timeGreedy;
	}

	public int getMaximumProductivity() {
		return maximumProductivity;
	}

	public void setMaximumProductivity(int maximumProductivity) {
		this.maximumProductivity = maximumProductivity;
	}

	public float getTimeDp() {
		return timeDp;
	}

	public void setTimeDp(float timeDp) {
		this.timeDp = timeDp;
	}

	public void addTask(Task task) {
		if (Task.isValidTaskName(task.getTaskName()) && Task.isValidTimeRequired(task.getTimeRequired())
				&& Task.isValidProductivityValue(task.getProductivityValue())) {

			tasks.add(task);
		}
	}

	public void solveWithDP() {

		 //if no tasks
		if (tasks.getSize() == 0) {
			maximumProductivity = 0;
			selectedTasks = new MyArrayList();
			return;
		}

		int totalUnits = (int) (totalTimeAvailable * 2);
		dp = new int[totalUnits + 1];
		selected = new boolean[tasks.getSize()][totalUnits + 1];

		for (int i = 0; i < tasks.getSize(); i++) {
			Task task = tasks.get(i);
			int timeUnits = task.getTimeInUnits();
			int value = task.getProductivityValue();

			for (int j = totalUnits; j >= timeUnits; j--) {
				if (dp[j - timeUnits] + value > dp[j]) {
					dp[j] = dp[j - timeUnits] + value;
					selected[i][j] = true;
				}
			}
		}

		maximumProductivity = dp[totalUnits];

		solution(totalUnits);
	}

	private void solution(int totalUnits) {
		
		selectedTasks = new MyArrayList();
		timeDp = 0f;

		int time = totalUnits;

		for (int i = tasks.getSize() - 1; i >= 0 && time > 0; i--) {
			if (selected[i][time]) {
				Task task = tasks.get(i);
				selectedTasks.add(task);
				timeDp += task.getTimeRequired();
				time -= task.getTimeInUnits();
			}
		}

	}
  
	public MyArrayList sortTasks() {
		MyArrayList sortedTasks = new MyArrayList();

		for (int i = 0; i < tasks.getSize(); i++) {
			sortedTasks.add(tasks.get(i));
		}

		quickSort(sortedTasks, 0, sortedTasks.getSize() - 1);
		return sortedTasks;
	}

	private void quickSort(MyArrayList list, int low, int high) {
		if (low < high) {
			int pi = partition(list, low, high);

			quickSort(list, low, pi - 1);
			quickSort(list, pi + 1, high);
		}
	}

	private int partition(MyArrayList list, int low, int high) {
		Task pivot = list.get(high);
		int i = low - 1;

		for (int j = low; j < high; j++) {
			if (list.get(j).getTimeRequired() < pivot.getTimeRequired()) {
				i++;
				Task temp = list.get(i);
				list.set(i, list.get(j));
				list.set(j, temp);
			}
		}

		Task temp = list.get(i + 1);
		list.set(i + 1, list.get(high));
		list.set(high, temp);

		return i + 1;
	}

	public MyArrayList solveWithGreedy() {

		MyArrayList selectedTasks = new MyArrayList();
		MyArrayList sortedTasks = sortTasks();

		totalProductivityGreedy = 0;
		timeGreedy = 0;

		for (int i = 0; i < sortedTasks.getSize(); i++) {
			Task currentTask = sortedTasks.get(i);
			if (timeGreedy + currentTask.getTimeRequired() <= totalTimeAvailable) {
				totalProductivityGreedy += currentTask.getProductivityValue();
				timeGreedy += currentTask.getTimeRequired();
				selectedTasks.add(currentTask);
			}
		}

		return selectedTasks;
	}

}
