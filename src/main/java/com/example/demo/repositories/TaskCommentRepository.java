package com.example.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entities.TaskComment;


public interface TaskCommentRepository
        extends JpaRepository<TaskComment, Long> {

    // コメントを登録日時の古い順に取得
    List<TaskComment> findByTaskIdOrderByCreatedAtAsc(Integer taskId);

    // コメントIDとタスクIDの両方が一致するコメントを取得
    Optional<TaskComment> findByIdAndTaskId(Long id, Integer taskId);
    
    @Query("""
            SELECT tc.task.id, COUNT(tc)
            FROM TaskComment tc
            WHERE tc.task.id IN :taskIds
            GROUP BY tc.task.id
            """)
    List<Object[]> countByTaskIds(@Param("taskIds") List<Integer> taskIds);
}