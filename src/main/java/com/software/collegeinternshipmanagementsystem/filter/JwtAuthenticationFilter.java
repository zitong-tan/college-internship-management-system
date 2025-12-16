package com.software.collegeinternshipmanagementsystem.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.software.collegeinternshipmanagementsystem.common.Result;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.service.CacheService;
import com.software.collegeinternshipmanagementsystem.util.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 * 拦截请求验证 JWT token
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CacheService cacheService;
    private final ObjectMapper objectMapper;

    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String HEADER_NAME = "Authorization";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // 获取请求路径
        String path = request.getRequestURI();
        
        // 放行登录和公开接口
        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 从请求头获取 token
            String token = getTokenFromRequest(request);
            
            if (!StringUtils.hasText(token)) {
                sendErrorResponse(response, ErrorCode.UNAUTHORIZED);
                return;
            }

            // 验证 token
            if (!jwtTokenProvider.validateToken(token)) {
                sendErrorResponse(response, ErrorCode.TOKEN_EXPIRED);
                return;
            }

            // 检查 token 是否在 Redis 中(已登出的 token 会被移除)
            String username = jwtTokenProvider.getUsernameFromToken(token);
            
            if (!cacheService.isTokenValid(username, token)) {
                sendErrorResponse(response, ErrorCode.TOKEN_EXPIRED);
                return;
            }

            // 将用户信息存入请求属性
            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);
            
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("role", role);

            // 继续过滤链
            filterChain.doFilter(request, response);
            
        } catch (Exception e) {
            log.error("JWT authentication failed: {}", e.getMessage());
            sendErrorResponse(response, ErrorCode.UNAUTHORIZED);
        }
    }

    /**
     * 从请求中获取 token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(HEADER_NAME);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 判断是否为公开路径
     */
    private boolean isPublicPath(String path) {
        // 登录接口
        if (path.endsWith("/auth/login")) {
            return true;
        }
        // Swagger 文档
        if (path.contains("/doc.html") || 
            path.contains("/swagger") || 
            path.contains("/v3/api-docs") ||
            path.contains("/webjars/")) {
            return true;
        }
        return false;
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        
        Result<Void> result = Result.error(errorCode.getCode(), errorCode.getMessage());
        String jsonResponse = objectMapper.writeValueAsString(result);
        
        response.getWriter().write(jsonResponse);
    }
}
