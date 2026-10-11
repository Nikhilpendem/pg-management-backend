package com.pgmanagement.service;

import com.pgmanagement.entity.Owner;
import com.pgmanagement.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
                implements UserDetailsService {

        private final OwnerRepository ownerRepository;

        // Used during login with email and password
        @Override
        public UserDetails loadUserByUsername(
                        String email) throws UsernameNotFoundException {

                Owner owner = ownerRepository.findByEmail(
                                email.trim().toLowerCase()).orElseThrow(
                                                () -> new UsernameNotFoundException(
                                                                "Owner not found"));

                return buildUserDetails(owner);
        }

        // Used by JWT filter with Owner ID
        public UserDetails loadUserByOwnerId(
                        Long ownerId) throws UsernameNotFoundException {

                Owner owner = ownerRepository.findById(ownerId)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "Owner not found"));

                return buildUserDetails(owner);
        }

        private UserDetails buildUserDetails(
                        Owner owner) {

                return User.builder()
                                // JWT subject will contain Owner ID
                                .username(String.valueOf(owner.getId()))

                                .password(owner.getPassword())

                                .authorities(
                                                List.of(
                                                                new SimpleGrantedAuthority(
                                                                                "ROLE_OWNER")))

                                .disabled(!Boolean.TRUE.equals(
                                                owner.getActive()))

                                .build();
        }
}