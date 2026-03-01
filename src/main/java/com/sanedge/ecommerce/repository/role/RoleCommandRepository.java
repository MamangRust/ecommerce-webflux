package com.sanedge.ecommerce.repository.role;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Role;

@Repository
public interface RoleCommandRepository extends R2dbcRepository<Role, Long>, RoleCommandRepositoryCustom {
}
