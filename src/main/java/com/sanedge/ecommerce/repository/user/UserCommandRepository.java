package com.sanedge.ecommerce.repository.user;

import com.sanedge.ecommerce.models.User;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCommandRepository extends R2dbcRepository<User, Long>, UserCommandRepositoryCustom {

}
