package com.example.cli.repository;

import com.example.cli.model.Task;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TaskRepository {

    private static final String FILE_PATH = "tasks.json";

    @Autowired
    private final ObjectMapper objectMapper;

    public  TaskRepository (ObjectMapper objectMapper){

        this.objectMapper=objectMapper;
    }


    public List<Task> readTasksFromFiles() throws FileNotFoundException {
        File file = new File(FILE_PATH);

      if(!file.exists()){
          return new ArrayList<>();
      }

      try{
          return objectMapper.readValue(file, new TypeReference<List<Task>>() {});
      } catch (IOException e) {
          // If the JSON is corrupted or something goes wrong, print an error and return an empty list
          System.out.println("Oops! Could not read the tasks file: " + e.getMessage());
          return new ArrayList<>();
      }

    }

    public void writeTasksToFile(List<Task> tasks){
        File file = new File(FILE_PATH);
        try{
            objectMapper.writeValue(file,tasks);
        }  catch (IOException e) {
            // If the JSON is corrupted or something goes wrong, print an error and return an empty list
            System.out.println("Oops! Could not write the tasks file: " + e.getMessage());
        }
    }

}
