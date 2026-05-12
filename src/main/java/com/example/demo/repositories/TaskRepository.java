package com.example.demo.repositories;

import org.springframework.data.repository.CrudRepository;
import com.example.demo.entities.Task;

public interface TaskRepository extends CrudRepository<Task, Integer> {
  public Iterable<Task> findByUserId (Integer userId); 
}
