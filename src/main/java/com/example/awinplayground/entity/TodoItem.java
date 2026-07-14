package com.example.awinplayground.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One entry in a merchant's to-do list, e.g. "Remove 246 expired offers". */
@Entity
@Table(name = "todo_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"merchant_id", "type"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TodoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TodoType type;

    /** How many objects need attention (offers to remove, applications to review, ...). */
    @Column(name = "item_count", nullable = false)
    private int count;

    public TodoItem(Long merchantId, TodoType type, int count) {
        this.merchantId = merchantId;
        this.type = type;
        this.count = count;
    }
}
