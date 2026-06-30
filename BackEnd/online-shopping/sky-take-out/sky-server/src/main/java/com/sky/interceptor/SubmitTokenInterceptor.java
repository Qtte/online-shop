package com.sky.interceptor;

import com.sky.annotation.PreventDuplicateSubmit;
import com.sky.context.BaseContext;
import com.sky.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SubmitTokenInterceptor implements HandlerInterceptor {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)){
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        PreventDuplicateSubmit annotation = method.getAnnotation(PreventDuplicateSubmit.class);

        if (annotation == null){
            return true;
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null){
            return true;
        }

        // 生成唯一key：用户ID + 请求URI + 参数MD5
        String requestURI = request.getRequestURI();
        String paramKey = generateParamKey(request);
        String redisKey = "duplicate_submit" + userId + ":" + requestURI + ":" + paramKey;

        // setIfAbsent 原子操作，返回false表示已经存在
        Boolean isFirstSubmit = redisTemplate.opsForValue().setIfAbsent(
                redisKey,
                "1",
                annotation.expireSeconds(),
                TimeUnit.SECONDS
        );

        if (Boolean.FALSE.equals(isFirstSubmit)){
            log.warn("用户 {} 重复提交请求：{}", userId, requestURI);
            throw new BaseException("请勿重复提交");
        }

        log.info("用户 {} 提交请求: {}", userId, requestURI);
        return true;
    }

    /**
     * 根据请求参数生成唯一标识
     */
    private String generateParamKey(HttpServletRequest request){
         // 简化版：使用请求参数的hash值
        String queryString = request.getQueryString();
        return queryString != null ? String.valueOf(queryString.hashCode()) : "empty";
    }
}
