package com.aasthapathak19.taskmanager.repository;

import com.aasthapathak19.taskmanager.model.Task;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByNameContaining(String name);
}