package com.example.cli.runner;

import com.example.cli.model.Status;
import com.example.cli.service.TaskService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TaskCliRunner implements CommandLineRunner {
    private TaskService taskService;

    public TaskCliRunner(TaskService taskService){
        this.taskService=taskService;
    }

    @Override
    public void run(String... args){
        if (args.length == 0) {
            printHelp();
            return;
        }

        String command = args[0].toLowerCase();

        try {
            switch (command) {
                case "add":
                    if (args.length < 2) {
                        System.out.println("Error: Missing description. Usage: task-cli add \"<description>\"");
                    } else {
                        taskService.addTask(args[1]);
                    }
                    break;

                case "update":
                    if (args.length < 3) {
                        System.out.println("Error: Missing ID or description. Usage: task-cli update <id> \"<description>\"");
                    } else {
                        taskService.updateTask(Long.parseLong(args[1]), args[2]);
                    }
                    break;

                case "delete":
                    if (args.length < 2) {
                        System.out.println("Error: Missing ID. Usage: task-cli delete <id>");
                    } else {
                        taskService.deleteTask(Long.parseLong(args[1]));
                    }
                    break;

                case "mark-in-progress":
                    if (args.length < 2) {
                        System.out.println("Error: Missing ID. Usage: task-cli mark-in-progress <id>");
                    } else {
                        taskService.updateStatus(Long.parseLong(args[1]), Status.IN_PROGRESS);
                    }
                    break;

                case "mark-done":
                    if (args.length < 2) {
                        System.out.println("Error: Missing ID. Usage: task-cli mark-done <id>");
                    } else {
                        taskService.updateStatus(Long.parseLong(args[1]), Status.DONE);
                    }
                    break;

                case "list":
                    // If they typed a filter like "list done", it will be in args[1]. Otherwise, pass null.
                    String filter = args.length > 1 ? args[1] : null;
                    taskService.listTask(filter);
                    break;

                default:
                    System.out.println("Unknown command: " + command);
                    printHelp();
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: The ID you provided must be a valid number.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private void printHelp() {
        System.out.println("Task Tracker CLI Usage:");
        System.out.println("  add \"<description>\"       - Adds a new task");
        System.out.println("  update <id> \"<description>\" - Updates a task description");
        System.out.println("  delete <id>               - Deletes a task");
        System.out.println("  mark-in-progress <id>     - Marks task as IN_PROGRESS");
        System.out.println("  mark-done <id>            - Marks task as DONE");
        System.out.println("  list                      - Lists all tasks");
        System.out.println("  list [done|todo|in-progress] - Lists tasks by status");
    }
}
