package com.example.diary.interceptor;

import cn.hutool.core.util.StrUtil;
import com.example.diary.common.ResultCode;
import com.example.diary.exception.BusinessException;
import com.example.diary.util.JwtUtil;
import com.example.diary.util.RedisUtil;
import com.example.diary.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器
 * 校验请求中的JWT Token，验证用户登录状态
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * Token请求头名称
     */
    private static final String TOKEN_HEADER = "Authorization";

    /**
     * Token前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Redis中用户Token的Key前缀（与UserServiceImpl保持一致）
     */
    private static final String USER_TOKEN_KEY = "diary:user:token:";

    private final JwtUtil jwtUtil;

    private final RedisUtil redisUtil;

    /**
     * 请求处理前的拦截
     *
     * @param request  请求对象
     * @param response 响应对象
     * @param handler  处理器
     * @return true-继续执行 false-中断执行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 从请求头获取Token
        String token = request.getHeader(TOKEN_HEADER);

        // Token为空
        if (StrUtil.isBlank(token)) {
            log.warn("请求未携带Token，请求路径：{}", request.getRequestURI());
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }

        // 去除Bearer前缀
        if (token.startsWith(TOKEN_PREFIX)) {
            token = token.substring(TOKEN_PREFIX.length());
        }

        // 再次校验Token是否为空
        if (StrUtil.isBlank(token)) {
            log.warn("Token为空，请求路径：{}", request.getRequestURI());
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }

        // 验证Token
        Long userId;
        try {
            userId = jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("Token验证失败，请求路径：{}，原因：{}", request.getRequestURI(), e.getMessage());
            throw new BusinessException(ResultCode.USER_NOT_LOGIN, "登录已过期，请重新登录");
        }

        // Token无效
        if (userId == null || userId <= 0) {
            log.warn("Token无效，请求路径：{}", request.getRequestURI());
            throw new BusinessException(ResultCode.USER_NOT_LOGIN, "登录已过期，请重新登录");
        }

        // 校验Redis中缓存的Token，保证登出后旧Token立即失效
        // 注意：key不存在同样视为登录失效（登出会删除该key），仅当Redis自身不可用时降级为只校验JWT
        try {
            Object cachedToken = redisUtil.get(USER_TOKEN_KEY + userId);
            if (cachedToken == null || !cachedToken.toString().equals(token)) {
                log.warn("Token已失效（已登出或已在别处登录），用户ID：{}，请求路径：{}",
                        userId, request.getRequestURI());
                throw new BusinessException(ResultCode.USER_NOT_LOGIN, "登录已过期，请重新登录");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            // Redis不可用时降级为仅校验JWT签名，避免缓存故障导致全部接口不可用
            log.warn("校验Redis Token异常，降级为仅校验JWT，用户ID：{}，原因：{}", userId, e.getMessage());
        }

        // 将用户ID存入ThreadLocal，供后续业务使用
        UserContext.setUserId(userId);

        return true;
    }

    /**
     * 请求完成后的处理
     *
     * @param request  请求对象
     * @param response 响应对象
     * @param handler  处理器
     * @param ex       异常
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清除ThreadLocal中的用户信息，防止内存泄漏
        UserContext.clear();
    }
}