package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 是否是用户token
        String token = request.getHeader(jwtProperties.getUserTokenName());
        if (!StringUtils.hasText(token)) {
            // 不是则换成管理员token
            token = request.getHeader(jwtProperties.getAdminTokenName());
        }

        if (!StringUtils.hasText(token)) {
            // 如果都不是，则返回未认证
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        Claims claims = parseClaims(token);
        if (claims == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        if (claims.get(JwtClaimsConstant.USER_ID) != null) {
            BaseContext.setCurrentId(getLongClaim(claims, JwtClaimsConstant.USER_ID));
            BaseContext.setCurrentRole("user");
            return true;
        }

        if (claims.get(JwtClaimsConstant.EMP_ID) != null) {
            BaseContext.setCurrentId(getLongClaim(claims, JwtClaimsConstant.EMP_ID));
            BaseContext.setCurrentRole("admin");
            return true;
        }

        log.warn("token parsed successfully but missing identity claim");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.removeCurrentId();
        BaseContext.removeCurrentRole();
    }

    private Claims parseClaims(String token) {
        try {
            return JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
        } catch (Exception userEx) {
            try {
                return JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            } catch (Exception adminEx) {
                log.warn("failed to parse jwt token", adminEx);
                return null;
            }
        }
    }

    private Long getLongClaim(Claims claims, String claimKey) {
        /**
         * JWT 中的 claims 值在解析后可能是不同的类型：Integer、Long、Double 等
         * 这些类型都实现了 Number 接口，但直接强转可能会出问题
         * ✅ 正确做法：通过 Number 接口统一处理
         */
        Object value = claims.get(claimKey);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        // 如果值不是 Number 类型，先转成字符串，再解析成 Long
        return Long.valueOf(String.valueOf(value));
    }
}
