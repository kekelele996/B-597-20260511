package com.memo.repository;

import com.memo.entity.Memo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemoRepository extends JpaRepository<Memo, Long> {
    
    List<Memo> findAllByOrderByCreatedAtDesc();
    
    List<Memo> findByCompletedOrderByCreatedAtDesc(Boolean completed);
    
    List<Memo> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
    
    @Query("SELECT m FROM Memo m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY m.createdAt DESC")
    List<Memo> findByTitleOrContentContainingIgnoreCaseOrderByCreatedAtDesc(@Param("keyword") String keyword);
    
    @Query("SELECT m FROM Memo m WHERE m.completed = :completed AND (LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY m.createdAt DESC")
    List<Memo> findByCompletedAndKeywordOrderByCreatedAtDesc(@Param("completed") Boolean completed, @Param("keyword") String keyword);
}
