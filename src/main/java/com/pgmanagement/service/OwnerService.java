package com.pgmanagement.service;

import com.pgmanagement.dto.AuthResponse;
import com.pgmanagement.dto.LoginRequest;
import com.pgmanagement.dto.RefreshTokenRequest;
import com.pgmanagement.dto.RegisterRequest;

import com.pgmanagement.entity.Owner;
import com.pgmanagement.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OwnerService {

        private final OwnerRepository ownerRepository;

        private final PasswordEncoder passwordEncoder;

        private final AuthenticationManager authenticationManager;

        private final CustomUserDetailsService userDetailsService;

        private final JwtService jwtService;

        // =====================================================
        // REGISTER OWNER
        // =====================================================

        public AuthResponse register(
                        RegisterRequest request) {

                String email = request.email()
                                .trim()
                                .toLowerCase();

                if (ownerRepository.existsByEmail(email)) {

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Email is already registered");
                }

                Owner owner = Owner.builder()

                                .fullName(
                                                request.fullName().trim())

                                .email(email)

                                .password(
                                                passwordEncoder.encode(
                                                                request.password()))

                                .phone(request.phone())

                                .active(true)

                                .build();

                Owner savedOwner = ownerRepository.save(owner);

                return createAuthResponse(savedOwner);
        }

        // =====================================================
        // LOGIN OWNER
        // =====================================================

        public AuthResponse login(
                        LoginRequest request) {

                String email = request.email()
                                .trim()
                                .toLowerCase();

                authenticationManager.authenticate(

                                new UsernamePasswordAuthenticationToken(
                                                email,
                                                request.password()));

                Owner owner = ownerRepository.findByEmail(email)

                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Invalid credentials"));

                return createAuthResponse(owner);
        }

        // =====================================================
        // REFRESH ACCESS TOKEN
        // =====================================================

        public AuthResponse refreshAccessToken(
                        RefreshTokenRequest request) {

                String refreshToken = request.refreshToken();

                if (!jwtService.isRefreshToken(refreshToken)) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid refresh token");
                }

                String ownerIdString;

                try {

                        ownerIdString = jwtService.extractUsername(
                                        refreshToken);

                } catch (Exception exception) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid or expired refresh token");
                }

                Long ownerId;

                try {

                        ownerId = Long.parseLong(ownerIdString);

                } catch (NumberFormatException exception) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid owner ID in token");
                }

                // Load owner using Owner ID

                Owner owner = ownerRepository.findById(ownerId)

                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Owner not found"));

                if (!Boolean.TRUE.equals(owner.getActive())) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Owner account is inactive");
                }

                // Load UserDetails using Owner ID

                UserDetails userDetails = userDetailsService.loadUserByOwnerId(ownerId);

                // Validate refresh token

                if (!jwtService.isTokenValid(
                                refreshToken,
                                userDetails)) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Refresh token expired or invalid");
                }

                // Generate only a new access token

                String newAccessToken = jwtService.generateAccessToken(userDetails);

                return new AuthResponse(

                                newAccessToken,

                                refreshToken,

                                "Bearer",

                                owner.getId(),

                                owner.getFullName(),

                                owner.getEmail());
        }

        // =====================================================
        // CREATE AUTH RESPONSE
        // =====================================================

        private AuthResponse createAuthResponse(
                        Owner owner) {

                // IMPORTANT:
                // Load UserDetails using Owner ID,
                // not email.

                UserDetails userDetails = userDetailsService.loadUserByOwnerId(
                                owner.getId());

                String accessToken = jwtService.generateAccessToken(
                                userDetails);

                String refreshToken = jwtService.generateRefreshToken(
                                userDetails);

                return new AuthResponse(

                                accessToken,

                                refreshToken,

                                "Bearer",

                                owner.getId(),

                                owner.getFullName(),

                                owner.getEmail());
        }
}