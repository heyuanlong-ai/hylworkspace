package com.example.diary.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.diary.common.ResultCode;
import com.example.diary.constant.RedisKeyConstants;
import com.example.diary.dto.request.LoginRequest;
import com.example.diary.dto.request.RegisterRequest;
import com.example.diary.dto.response.LoginResponse;
import com.example.diary.dto.response.UserInfoVO;
import com.example.diary.entity.User;
import com.example.diary.exception.BusinessException;
import com.example.diary.mapper.UserMapper;
import com.example.diary.service.UserService;
import com.example.diary.util.JwtUtil;
import com.example.diary.util.PasswordUtil;
import com.example.diary.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /**
     * 角色常量：学生
     */
    private static final String ROLE_STUDENT = "student";

    /**
     * 角色常量：家长
     */
    private static final String ROLE_PARENT = "parent";

    /**
     * JWT 过期时间（毫秒），与 jwt.expire 保持一致，用于设置 Redis 白名单 TTL
     */
    @Value("${jwt.expire:604800000}")
    private long jwtExpireMs;

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    /**
     * 用户登录
     *
     * @param request 登录请求参数
     * @return 登录响应信息
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        // 参数校验
        if (request == null || StrUtil.isBlank(request.getUsername()) || StrUtil.isBlank(request.getPassword())) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 根据用户名查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        // 用户不存在
        if (user == null) {
            log.warn("登录失败，用户不存在，用户名：{}", request.getUsername());
            throw new BusinessException(ResultCode.USER_LOGIN_FAILED);
        }

        // 校验用户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            log.warn("登录失败，用户已被禁用，用户名：{}", request.getUsername());
            throw new BusinessException(ResultCode.USER_LOGIN_FAILED, "用户已被禁用，请联系管理员");
        }

        // 校验密码
        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            log.warn("登录失败，密码错误，用户名：{}", request.getUsername());
            throw new BusinessException(ResultCode.USER_LOGIN_FAILED);
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 将Token存入Redis，用于登出和Token校验；TTL 与 JWT 过期时间一致
        String redisKey = RedisKeyConstants.USER_TOKEN_PREFIX + user.getId();
        try {
            redisUtil.set(redisKey, token, jwtExpireMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("Redis存储Token失败，用户ID：{}", user.getId(), e);
            // Redis异常不影响登录，仅记录日志
        }

        // 构建返回结果
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setGrade(user.getGrade());

        log.info("用户登录成功，用户名：{}，用户ID：{}", user.getUsername(), user.getId());
        return response;
    }

    /**
     * 用户注册
     *
     * @param request 注册请求参数
     * @return 注册成功的用户ID
     */
    @Override
    public Long register(RegisterRequest request) {
        // 参数校验
        if (request == null) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 校验两次密码是否一致
        if (!StrUtil.equals(request.getPassword(), request.getConfirmPassword())) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR, "两次输入的密码不一致");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        // 构建用户对象
        User user = new User();
        user.setUsername(request.getUsername());
        // 密码加密存储
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setNickname(StrUtil.isNotBlank(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        // 注册不信任前端传入的角色与绑定关系：一律学生身份，家长绑定由家长端后续完成
        user.setRole(ROLE_STUDENT);
        user.setGrade(request.getGrade());
        user.setParentId(null);
        user.setStatus(1); // 默认正常状态

        // 插入用户
        int result = userMapper.insert(user);
        if (result <= 0) {
            log.error("用户注册失败，用户名：{}", request.getUsername());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "注册失败，请稍后重试");
        }

        log.info("用户注册成功，用户名：{}，用户ID：{}", user.getUsername(), user.getId());
        return user.getId();
    }

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public UserInfoVO getUserInfo(Long userId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 构建返回结果，不包含密码与Token等敏感信息
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setGrade(user.getGrade());
        vo.setParentId(user.getParentId());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());

        return vo;
    }

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    @Override
    public void logout(Long userId) {
        // 参数校验
        if (userId == null || userId <= 0) {
            return;
        }

        // 删除Redis中的Token
        String redisKey = RedisKeyConstants.USER_TOKEN_PREFIX + userId;
        try {
            redisUtil.delete(redisKey);
            log.info("用户登出成功，用户ID：{}", userId);
        } catch (Exception e) {
            log.error("Redis删除Token失败，用户ID：{}", userId, e);
            // Redis异常不影响登出，仅记录日志
        }
    }

    /**
     * 查询家长名下的孩子列表
     *
     * @param parentId 家长用户ID
     * @return 孩子信息列表
     */
    @Override
    public List<UserInfoVO> listChildren(Long parentId) {
        if (parentId == null || parentId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getParentId, parentId)
                .orderByAsc(User::getId);
        List<User> children = userMapper.selectList(queryWrapper);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        List<UserInfoVO> voList = new ArrayList<>(children.size());
        for (User child : children) {
            UserInfoVO vo = new UserInfoVO();
            vo.setUserId(child.getId());
            vo.setUsername(child.getUsername());
            vo.setNickname(child.getNickname());
            vo.setEmail(child.getEmail());
            vo.setAvatar(child.getAvatar());
            vo.setRole(child.getRole());
            vo.setGrade(child.getGrade());
            vo.setParentId(child.getParentId());
            vo.setStatus(child.getStatus());
            vo.setCreateTime(child.getCreateTime());
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 解析数据查看目标用户
     *
     * @param currentUserId 当前登录用户ID
     * @param targetUserId  目标用户ID，为空表示查看自己
     * @return 实际要查询的用户ID
     */
    @Override
    public Long resolveViewUserId(Long currentUserId, Long targetUserId) {
        if (currentUserId == null || currentUserId <= 0) {
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }
        // 未指定目标用户，查看自己
        if (targetUserId == null || targetUserId <= 0 || targetUserId.equals(currentUserId)) {
            return currentUserId;
        }

        User current = userMapper.selectById(currentUserId);
        if (current == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 仅家长账号可以查看孩子数据
        if (!ROLE_PARENT.equals(current.getRole())) {
            log.warn("非家长账号尝试查看他人数据，用户ID：{}，目标用户ID：{}", currentUserId, targetUserId);
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }

        User target = userMapper.selectById(targetUserId);
        if (target == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 校验绑定关系，防止越权查看
        if (!currentUserId.equals(target.getParentId())) {
            log.warn("家长尝试查看未绑定的用户数据，家长ID：{}，目标用户ID：{}", currentUserId, targetUserId);
            throw new BusinessException(ResultCode.USER_PARAM_ERROR);
        }
        return targetUserId;
    }
}