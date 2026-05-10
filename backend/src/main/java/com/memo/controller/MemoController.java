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
    
    @GetMapping
    public ResponseEntity<List<Memo>> getAllMemos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String keyword) {
        List<Memo> memos = memoService.getMemos(completed, keyword);
        return ResponseEntity.ok(memos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Memo> getMemoById(@PathVariable Long id) {
        return memoService.getMemoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Memo> createMemo(@Validated @RequestBody MemoDTO dto) {
        Memo memo = memoService.createMemo(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(memo);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Memo> updateMemo(
            @PathVariable Long id,
            @RequestBody MemoDTO dto) {
        return memoService.updateMemo(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemo(@PathVariable Long id) {
        if (memoService.deleteMemo(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Memo> toggleCompleted(@PathVariable Long id) {
        return memoService.toggleCompleted(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
