package DP;
public class MyArrayList {

	private Task[] tasks;
	private int size=0;

		public MyArrayList() {
		this.tasks = new Task[2];
	}

	public MyArrayList(int size) {
		this.tasks = new Task[size];
		this.size = size;
	}

	public Task[] getTasks() {
		return tasks;
	}

	public void setTasks(Task[] tasks) {
		this.tasks = tasks;
	}

	public int getSize() {
		return size;
	}

	public void setSize(int size) {
		this.size = size;
	}

	public boolean isEmpty() {
		return size == 0;
	}

	private void resize() {
		Task[] newTask = new Task[tasks.length * 2];
		for (int i = 0; i < tasks.length; i++) {
			newTask[i] = tasks[i];
		}
		tasks = newTask;
	}

	public void add(Task task) {
		if (size == tasks.length) {
			resize();
		}
		tasks[size] = task;
		size++;
	}

	public Task get(int index) {
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("Index : " + index + ", Size : " + size);
		}
		return tasks[index];
	}

	public void set(int index, Task task) {
		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("Index : " + index + "Size : " + size);
		}
		tasks[index] = task;
	}

	public void delete(int index) {

		if (index < 0 || index >= size) {
			throw new IndexOutOfBoundsException("Index : " + index + "Size : " + size);
		}

		for (int i = index; i < size - 1; i++) {
			tasks[i] = tasks[i + 1];
		}

		tasks[size - 1] = null;
		size--;
	}

	public boolean delete(Task task) {
		for (int i = 0; i < size; i++) {
			if (tasks[i].equals(task)) {
				delete(i);
				return true;
			}
		}
		return false;
	}

}
