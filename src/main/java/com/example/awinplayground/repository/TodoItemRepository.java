package com.example.awinplayground.repository;

import com.example.awinplayground.entity.TodoItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoItemRepository extends JpaRepository<TodoItem, Long> {

    List<TodoItem> findByMerchantIdOrderById(Long merchantId);
}
