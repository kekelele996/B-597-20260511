package com.memo.repository;

import com.memo.entity.Memo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemoRepository extends JpaRepository<Memo, Long> {
    
    List<Memo> findAllByOrderByCreatedAtDesc();
    
    List<Memo> findByCompletedOrderByCreatedAtDesc(Boolean completed);
    
    List<Memo> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
}
