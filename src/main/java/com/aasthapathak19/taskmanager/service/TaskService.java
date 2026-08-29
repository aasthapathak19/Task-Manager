package com.aasthapathak19.taskmanager.service;

import com.aasthapathak19.taskmanager.model.Task;
import com.aasthapathak19.taskmanager.model.TaskExecution;
import com.aasthapathak19.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private KubernetesService kubernetesService;
    
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
    
    public Optional<Task> getTaskById(String id) {
        return taskRepository.findById(id);
    }
    
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
    
    public boolean deleteTask(String id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public List<Task> findTasksByName(String name) {
        return taskRepository.findByNameContaining(name);
    }
    
    public Optional<TaskExecution> executeTask(String taskId) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isPresent()) {
            Task task = taskOptional.get();
            TaskExecution execution = executeCommandInKubernetes(task.getCommand());
            task.addTaskExecution(execution);
            taskRepository.save(task);
            return Optional.of(execution);
        }
        
        return Optional.empty();
    }
    
    private TaskExecution executeCommandInKubernetes(String command) {
        Date startTime = new Date();
        
        try {
            // Execute command in Kubernetes pod
            String output = kubernetesService.executeCommandInPod(command);
            Date endTime = new Date();
            
            return new TaskExecution(startTime, endTime, output);
            
        } catch (Exception e) {
            Date endTime = new Date();
            return new TaskExecution(startTime, endTime, 
                "Kubernetes execution error: " + e.getMessage());
        }
    }
}