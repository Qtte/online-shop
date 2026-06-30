package com.sky.interceptor;

import com.sky.annotation.Idempotent;
import com.sky.context.BaseContext;
import com.sky.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class IdempotentInterceptor implements HandlerInterceptor {

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        Idempotent annotation = method.getAnnotation(Idempotent.class);

        if (annotation == null) {
            return true;
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return true;
        }

        String requestURI = request.getRequestURI();
        String idempotentKey = buildIdempotentKey(request, annotation.keyPrefix());
        String lockKey = "idempotent_lock:" + idempotentKey;

        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(0, annotation.expireSeconds(), TimeUnit.SECONDS)) {
                log.warn("用户 {} 重复请求: {}", userId, requestURI);
                throw new BaseException(annotation.message());
            }

            log.info("用户 {} 请求: {}, 幂等锁获取成功", userId, requestURI);
            request.setAttribute("idempotentLock", lock);
            return true;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BaseException("请求处理中断");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        RLock lock = (RLock) request.getAttribute("idempotentLock");
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.info("释放幂等锁");
        }
    }

    private String buildIdempotentKey(HttpServletRequest request, String keyPrefix) {
        String userId = String.valueOf(BaseContext.getCurrentId());
        String uri = request.getRequestURI();
        String method = request.getMethod();

        return keyPrefix + ":" + userId + ":" + method + ":" + uri;
    }
}
