package com.sanedge.ecommerce.models;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Table(name = "refresh_tokens")
public class RefreshToken extends BaseModel {
    @Id
    @Column("refresh_token_id")
    private Long refreshTokenId;

    @Column("user_id")
    private Long userId; 
    
    @Column
    private String token;

    @Column
    private LocalDateTime expiration;
}