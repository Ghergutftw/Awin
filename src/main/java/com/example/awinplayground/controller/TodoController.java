package com.example.awinplayground.controller;

import com.example.awinplayground.dto.TodoItemResponse;
import com.example.awinplayground.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/merchants/{merchantId}/todos")
@RequiredArgsConstructor
@Tag(name = "To-dos", description = "Outstanding work shown in the dashboard's to-do list")
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    @Operation(summary = "List a merchant's to-do items")
    public List<TodoItemResponse> listTodos(@PathVariable Long merchantId) {
        return todoService.findTodos(merchantId);
    }
}
