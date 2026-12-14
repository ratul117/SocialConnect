
package com.socialconnect.socialconnect_api.filter;

import com.socialconnect.socialconnect_api.service.JwtService;
import com.socialconnect.socialconnect_api.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader =
                request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);

        try {
            String email = jwtService.extractEmail(jwt);

            if (email != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                var userOptional = userRepository.findByEmail(email);

                if (userOptional.isPresent() &&
                        jwtService.isTokenValid(jwt, email)) {

                    var appUser = userOptional.get();

                    // Blocked users cannot use existing JWT tokens
                    if (appUser.isBlocked()) {
                        SecurityContextHolder.clearContext();
                    } else {

                        String role = appUser.getRole();

                        if (role == null || role.isBlank()) {
                            role = "USER";
                        }

                        role = role.trim().toUpperCase();

                        if (!role.equals("USER") && !role.equals("ADMIN")) {
                            role = "USER";
                        }

                        UserDetails userDetails =
                                org.springframework.security.core.userdetails.User
                                        .withUsername(email)
                                        .password("")
                                        .authorities("ROLE_" + role)
                                        .build();

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );

                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request)
                        );

                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);
                    }
                }
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
