package com.sanedge.ecommerce.models;

import java.time.LocalDateTime;

import org.springframework.data.relational.core.mapping.Column;

import lombok.Data;

@Data
public class BaseModel {
    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Column("deleted_at")
    private LocalDateTime deletedAt;
}