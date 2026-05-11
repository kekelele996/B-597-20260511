package com.memo.service;

import com.memo.dto.MemoDTO;
import com.memo.entity.Memo;
import com.memo.repository.MemoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemoService {
    
    private final MemoRepository memoRepository;
    
    public List<Memo> getAllMemos() {
        return memoRepository.findAllByOrderByCreatedAtDesc();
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
    
    public List<Memo> getMemosByCompleted(Boolean completed) {
        return memoRepository.findByCompletedOrderByCreatedAtDesc(completed);
    }
    
    public List<Memo> searchMemos(String keyword) {
        return memoRepository.findByTitleOrContentContainingIgnoreCaseOrderByCreatedAtDesc(keyword);
    }
    
    public List<Memo> getMemosByFilter(Boolean completed, String keyword) {
        if (completed != null && keyword != null && !keyword.trim().isEmpty()) {
            return memoRepository.findByCompletedAndKeywordOrderByCreatedAtDesc(completed, keyword.trim());
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            return memoRepository.findByTitleOrContentContainingIgnoreCaseOrderByCreatedAtDesc(keyword.trim());
        } else if (completed != null) {
            return memoRepository.findByCompletedOrderByCreatedAtDesc(completed);
        } else {
            return memoRepository.findAllByOrderByCreatedAtDesc();
        }
    }
}
