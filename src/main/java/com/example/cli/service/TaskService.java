package com.example.cli.service;

import com.example.cli.model.Status;
import com.example.cli.model.Task;
import com.example.cli.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository){
        this.taskRepository=taskRepository;
    }

    public void addTask(String description) throws FileNotFoundException {
       List<Task> tasks = taskRepository.readTasksFromFiles();

       long newId = tasks.stream().mapToLong(Task::getId).max().orElse(0L) + 1;


       Task task = new Task();

       task.setId(newId);
       task.setDescription(description);
       task.setStatus(Status.TODO);
       task.setCreatedAt(LocalDateTime.now());
       task.setUpdatedAt(LocalDateTime.now());

       tasks.add(task);


       taskRepository.writeTasksToFile(tasks);



    }

    public void listTask(String statusFiler) throws FileNotFoundException {
        List<Task> tasks = taskRepository.readTasksFromFiles();

        if(tasks.isEmpty()){
            System.out.println("No tasks found. Try adding one first!");
        }

        if (statusFiler == null || statusFiler.isBlank()){
            tasks.forEach(this::printTask);
        }

        String formattedFilter = statusFiler.replace("-", "_").toUpperCase();

        List<Task> listTask = tasks.stream().filter(task -> task.getStatus().equals(formattedFilter)).toList();

        if (listTask.isEmpty()) {
            System.out.println("No tasks found with status: " + statusFiler);
        } else {
            listTask.forEach(this::printTask);
        }
    }

    private void printTask(Task task) {
        System.out.printf("ID: %d | [%s] | %s%n",
                task.getId(), task.getStatus(), task.getDescription());
    }


    public void updateTask(Long id , String description) throws FileNotFoundException {
        List<Task> tasks = taskRepository.readTasksFromFiles();

        Task taskToUpdate = tasks.stream().filter(task -> task.getId().equals(id)).findFirst().orElse(null);

        if (taskToUpdate == null) {
            System.out.println("Error: Task with ID " + id + " not found.");
            return;
        }

        taskToUpdate.setDescription(description);
        taskToUpdate.setUpdatedAt(LocalDateTime.now());

        // Save the updated list back to the file
        taskRepository.writeTasksToFile(tasks);
        System.out.println("Task updated successfully (ID: " + id + ")");
    }


    public void updateStatus (long id, Status status) throws FileNotFoundException {
        List<Task> tasks = taskRepository.readTasksFromFiles();

        Task taskToUpdateStatus = tasks.stream().filter(task-> task.getId() == id).findFirst().orElse(null);

       if (taskToUpdateStatus == null){
           System.out.println("Error: Task with ID " + id + " not found.");
           return;
       }
        taskToUpdateStatus.setStatus(status);
       taskToUpdateStatus.setUpdatedAt(LocalDateTime.now());

       taskRepository.writeTasksToFile(tasks);
        System.out.println("Task status updated successfully (ID: " + id + ")");

    }

    public void deleteTask(long id) throws FileNotFoundException {
        List<Task> tasks = taskRepository.readTasksFromFiles();

        Task taskToDelete = tasks.stream().filter(task-> task.getId() == id).findFirst().orElse(null);
        if (taskToDelete != null) {
            tasks.remove(taskToDelete);             // Remove the object directly
            taskRepository.writeTasksToFile(tasks); // Save to the JSON file
            System.out.println("Task deleted successfully (ID: " + id + ")");
        } else {
            System.out.println("Error: Task with ID " + id + " not found.");
        }
    }
}
