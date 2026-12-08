
package com.techtalks.docchase.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class LoginSessionFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.equals("/accountant-dashboard.html")
                || path.equals("/dashboard")) {

            HttpSession session = request.getSession(false);

            if (session == null ||
                    session.getAttribute("accountantId") == null) {

                response.sendRedirect("/login.html");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
