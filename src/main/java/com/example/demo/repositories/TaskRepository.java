package com.example.demo.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.example.demo.constants.TaskStatus;
import com.example.demo.entities.Task;

public interface TaskRepository extends CrudRepository<Task, Integer> {

  public Iterable<Task> findByUserId(Integer userId);

  public Optional<Task> findByIdAndUserId(Integer id, Integer userId);

  public long countByUserIdAndTaskStatus(Integer userId, TaskStatus taskStatus);

  @Query("""
      SELECT COUNT(t)
      FROM Task t
      WHERE
        t.userId = :userId
      AND
        t.taskStatus <> com.example.demo.constants.TaskStatus.DONE
      AND
        t.dueTime < :now
      """)
  
  public long countOverdueTasks(
      @Param("userId") Integer userId,
      @Param("now") LocalDateTime now);

  public List<Task> findTop5ByUserIdOrderByUpdatedAtDesc(Integer userId);

  @Query("""
      SELECT t
      FROM Task t
      WHERE
        t.userId = :userId
      AND
        (:keyword IS NULL OR :keyword = '' OR t.title LIKE %:keyword%)
      AND
        (:taskStatus IS NULL OR t.taskStatus = :taskStatus)
      AND
        (:assigneeId IS NULL OR t.assigneeId = :assigneeId)
      ORDER BY t.id DESC
      """)
  
  public Page<Task> searchTasks(
      @Param("userId") Integer userId,
      @Param("keyword") String keyword,
      @Param("taskStatus") TaskStatus taskStatus,
      @Param("assigneeId") Integer assigneeId,
      Pageable pageable);

  @Query("""
      SELECT t
      FROM Task t
      WHERE
        t.dueTime < :now
      AND
        t.taskStatus <> com.example.demo.constants.TaskStatus.DONE
      AND
        t.taskStatus <> com.example.demo.constants.TaskStatus.OVERDUE
      """)
  
  public List<Task> findTasksToUpdateOverdue(
      @Param("now") LocalDateTime now);
}