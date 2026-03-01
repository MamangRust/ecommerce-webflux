package com.sanedge.ecommerce.repository.user_role;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.UserRole;

@Repository
public interface UserRoleRepository extends R2dbcRepository<UserRole, Long> {

}
