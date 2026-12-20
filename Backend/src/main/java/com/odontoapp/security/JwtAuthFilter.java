
package com.odontoapp.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Si no hay token, continúa la cadena.
        // SecurityConfig decidirá si la ruta es pública o protegida.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // El subject del token contiene el documento.
            String documento = jwtService.extractUsername(token);
            String rolToken = jwtService.extractRole(token);

            if (documento == null || documento.isBlank()
                    || rolToken == null || rolToken.isBlank()) {
                filterChain.doFilter(request, response);
                return;
            }

            // Evitar sobrescribir una autenticación existente.
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // Recuperar el usuario y sus autoridades actuales.
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(documento);

                // Comprobar que el rol del token coincida
                // con el rol que actualmente tiene el usuario.
                boolean rolCoincide = userDetails.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_" + rolToken));

                if (userDetails.isEnabled()
                        && userDetails.getUsername().equals(documento)
                        && rolCoincide) {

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

        } catch (JwtException | UsernameNotFoundException
                 | IllegalArgumentException e) {

            // Token inválido, vencido o usuario inexistente.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
