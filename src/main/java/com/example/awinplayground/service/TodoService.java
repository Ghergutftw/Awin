package com.example.awinplayground.service;

import com.example.awinplayground.dto.TodoItemResponse;
import com.example.awinplayground.repository.TodoItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoService {

    private final TodoItemRepository todoItemRepository;
    private final MerchantService merchantService;

    public List<TodoItemResponse> findTodos(Long merchantId) {
        merchantService.ensureExists(merchantId);
        return todoItemRepository.findByMerchantIdOrderById(merchantId).stream()
                .map(item -> new TodoItemResponse(
                        item.getId(),
                        item.getType(),
                        item.getCount(),
                        item.getType().title(item.getCount())))
                .toList();
    }
}
