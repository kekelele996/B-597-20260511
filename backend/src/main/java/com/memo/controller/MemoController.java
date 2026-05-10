package com.memo.controller;

import com.memo.dto.MemoDTO;
import com.memo.entity.Memo;
import com.memo.service.MemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class MemoController {
    
    private final MemoService memoService;
    
    /**
     * 获取所有备忘录
     */
    @GetMapping
    public ResponseEntity<List<Memo>> getAllMemos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String keyword) {
        
        List<Memo> memos;
        if (keyword != null && !keyword.trim().isEmpty()) {
            memos = memoService.searchMemos(keyword.trim());
        } else if (completed != null) {
            memos = memoService.getMemosByCompleted(completed);
        } else {
            memos = memoService.getAllMemos();
        }
        return ResponseEntity.ok(memos);
    }
    
    /**
     * 根据ID获取备忘录
     */
    @GetMapping("/{id}")
    public ResponseEntity<Memo> getMemoById(@PathVariable Long id) {
        return memoService.getMemoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 创建备忘录
     */
    @PostMapping
    public ResponseEntity<Memo> createMemo(@Validated @RequestBody MemoDTO dto) {
        Memo memo = memoService.createMemo(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(memo);
    }
    
    /**
     * 更新备忘录
     */
    @PutMapping("/{id}")
    public ResponseEntity<Memo> updateMemo(
            @PathVariable Long id,
            @RequestBody MemoDTO dto) {
        return memoService.updateMemo(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 删除备忘录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemo(@PathVariable Long id) {
        if (memoService.deleteMemo(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 切换完成状态
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Memo> toggleCompleted(@PathVariable Long id) {
        return memoService.toggleCompleted(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
