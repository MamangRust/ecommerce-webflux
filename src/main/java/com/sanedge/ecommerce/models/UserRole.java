package com.sanedge.ecommerce.models;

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
@Table(name = "user_roles")
public class UserRole extends BaseModel {
    @Id
    @Column("user_role_id")
    private Long userRoleId;

    @Column("user_id")
    private Long userId;

    @Column("role_id")
    private Long roleId;
}