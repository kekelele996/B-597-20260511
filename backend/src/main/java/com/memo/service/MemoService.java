package com.memo.service;

import com.memo.dto.MemoDTO;
import com.memo.entity.Memo;
import com.memo.repository.MemoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemoService {
    
    private final MemoRepository memoRepository;
    private final EntityManager entityManager;
    
    public List<Memo> getAllMemos() {
        return memoRepository.findAllByOrderByCreatedAtDesc();
    }
    
    public List<Memo> getMemos(Boolean completed, String keyword) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Memo> query = cb.createQuery(Memo.class);
        Root<Memo> root = query.from(Memo.class);
        
        List<Predicate> predicates = new ArrayList<>();
        
        if (completed != null) {
            predicates.add(cb.equal(root.get("completed"), completed));
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            String keywordLower = "%" + keyword.trim().toLowerCase() + "%";
            predicates.add(cb.or(
                cb.like(cb.lower(root.get("title")), keywordLower),
                cb.like(cb.lower(root.get("content")), keywordLower)
            ));
        }
        
        if (!predicates.isEmpty()) {
            query.where(cb.and(predicates.toArray(new Predicate[0])));
        }
        
        query.orderBy(cb.desc(root.get("createdAt")));
        
        return entityManager.createQuery(query).getResultList();
    }
    
    public Optional<Memo> getMemoById(Long id) {
        return memoRepository.findById(id);
    }
    
    public Memo createMemo(MemoDTO dto) {
        Memo memo = Memo.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .color(dto.getColor() != null ? dto.getColor() : "#ffffff")
                .completed(false)
                .build();
        return memoRepository.save(memo);
    }
    
    public Optional<Memo> updateMemo(Long id, MemoDTO dto) {
        return memoRepository.findById(id)
                .map(memo -> {
                    if (dto.getTitle() != null) {
                        memo.setTitle(dto.getTitle());
                    }
                    if (dto.getContent() != null) {
                        memo.setContent(dto.getContent());
                    }
                    if (dto.getColor() != null) {
                        memo.setColor(dto.getColor());
                    }
                    if (dto.getCompleted() != null) {
                        memo.setCompleted(dto.getCompleted());
                    }
                    return memoRepository.save(memo);
                });
    }
    
    public boolean deleteMemo(Long id) {
        if (memoRepository.existsById(id)) {
            memoRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public Optional<Memo> toggleCompleted(Long id) {
        return memoRepository.findById(id)
                .map(memo -> {
                    memo.setCompleted(!memo.getCompleted());
                    return memoRepository.save(memo);
                });
    }
}
