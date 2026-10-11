package com.pgmanagement.security;

import com.pgmanagement.service.CustomUserDetailsService;
import com.pgmanagement.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
                extends OncePerRequestFilter {

        private final JwtService jwtService;

        private final CustomUserDetailsService userDetailsService;

        @Override
        protected void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain)
                        throws ServletException, IOException {

                String authHeader = request.getHeader(
                                "Authorization");

                if (authHeader == null ||
                                !authHeader.startsWith("Bearer ")) {

                        filterChain.doFilter(request, response);
                        return;
                }

                String token = authHeader.substring(7);

                try {

                        // Only access tokens can authenticate requests
                        if (!jwtService.isAccessToken(token)) {

                                filterChain.doFilter(request, response);
                                return;
                        }

                        String ownerIdString = jwtService.extractUsername(token);

                        if (ownerIdString == null ||
                                        SecurityContextHolder
                                                        .getContext()
                                                        .getAuthentication() != null) {

                                filterChain.doFilter(request, response);
                                return;
                        }

                        Long ownerId = Long.parseLong(ownerIdString);

                        UserDetails userDetails = userDetailsService.loadUserByOwnerId(
                                        ownerId);

                        if (jwtService.isTokenValid(
                                        token,
                                        userDetails)) {

                                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                                userDetails,
                                                null,
                                                userDetails.getAuthorities());

                                authentication.setDetails(
                                                new WebAuthenticationDetailsSource()
                                                                .buildDetails(request));

                                SecurityContextHolder
                                                .getContext()
                                                .setAuthentication(authentication);
                        }

                } catch (Exception exception) {

                        // Invalid, expired, or malformed token.
                        SecurityContextHolder
                                        .clearContext();
                }

                filterChain.doFilter(request, response);
        }
}