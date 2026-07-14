package com.example.awinplayground.dto;

import com.example.awinplayground.entity.TodoType;

/** One to-do entry; title is pre-rendered so the frontend can display it as-is. */
public record TodoItemResponse(Long id, TodoType type, int count, String title) {
}
