package com.sanedge.ecommerce.service.impl;

import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.security.UserDetailsImpl;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Service
public class UserDetailImplService implements ReactiveUserDetailsService {

    private final UserQueryRepository userRepository;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(
                        new UsernameNotFoundException("User Not Found with username: " + username)))
                .map(UserDetailsImpl::build);
    }
}