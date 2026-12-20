package tasktracker;

import tasktracker.model.Task;

public class Main {

    public static void main(String[] args) {
        Task task = new Task(1, "Learn Java");

        System.out.println("Created:");
        System.out.println(task);

        task.updateDescription("Learn Java NIO");

        System.out.println("\nUpdated:");
        System.out.println(task);

        task.markInProgress();

        System.out.println("\nIn progress:");
        System.out.println(task);

        task.markDone();

        System.out.println("\nCompleted:");
        System.out.println(task);
    }
}