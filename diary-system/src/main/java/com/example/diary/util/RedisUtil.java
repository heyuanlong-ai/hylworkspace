package com.example.diary.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 封装Redis常用操作，提供类型安全的访问方法
 *
 * @author diary-system
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 设置键值对
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("Redis set异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 设置键值对并指定过期时间
     *
     * @param key     键
     * @param value   值
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.error("Redis set with expire异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 获取值
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 删除键
     *
     * @param key 键
     * @return true-成功 false-失败
     */
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Redis delete异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 批量删除键
     *
     * @param keys 键集合
     * @return 删除的数量
     */
    public Long delete(Collection<String> keys) {
        try {
            return redisTemplate.delete(keys);
        } catch (Exception e) {
            log.error("Redis batch delete异常", e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 设置过期时间
     *
     * @param key     键
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return true-成功 false-失败
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            return redisTemplate.expire(key, timeout, unit);
        } catch (Exception e) {
            log.error("Redis expire异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 获取过期时间
     *
     * @param key  键
     * @param unit 时间单位
     * @return 过期时间
     */
    public Long getExpire(String key, TimeUnit unit) {
        try {
            return redisTemplate.getExpire(key, unit);
        } catch (Exception e) {
            log.error("Redis getExpire异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 判断键是否存在
     *
     * @param key 键
     * @return true-存在 false-不存在
     */
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("Redis hasKey异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 哈希设置值
     *
     * @param key   键
     * @param hashKey 哈希键
     * @param value 值
     */
    public void hSet(String key, String hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
        } catch (Exception e) {
            log.error("Redis hSet异常，key：{}, hashKey：{}", key, hashKey, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 哈希获取值
     *
     * @param key     键
     * @param hashKey 哈希键
     * @return 值
     */
    public Object hGet(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (Exception e) {
            log.error("Redis hGet异常，key：{}, hashKey：{}", key, hashKey, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 哈希删除
     *
     * @param key      键
     * @param hashKeys 哈希键数组
     * @return 删除的数量
     */
    public Long hDelete(String key, Object... hashKeys) {
        try {
            return redisTemplate.opsForHash().delete(key, hashKeys);
        } catch (Exception e) {
            log.error("Redis hDelete异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 哈希获取所有键值对
     *
     * @param key 键
     * @return 键值对Map
     */
    public Map<Object, Object> hGetAll(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Redis hGetAll异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 根据模式匹配获取键集合
     *
     * @param pattern 模式
     * @return 键集合
     */
    public Set<String> keys(String pattern) {
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception e) {
            log.error("Redis keys异常，pattern：{}", pattern, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 列表左侧添加元素
     *
     * @param key   键
     * @param value 值
     * @return 列表长度
     */
    public Long lPush(String key, Object value) {
        try {
            return redisTemplate.opsForList().leftPush(key, value);
        } catch (Exception e) {
            log.error("Redis lPush异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 列表右侧弹出元素
     *
     * @param key 键
     * @return 元素
     */
    public Object rPop(String key) {
        try {
            return redisTemplate.opsForList().rightPop(key);
        } catch (Exception e) {
            log.error("Redis rPop异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 获取列表长度
     *
     * @param key 键
     * @return 列表长度
     */
    public Long lSize(String key) {
        try {
            return redisTemplate.opsForList().size(key);
        } catch (Exception e) {
            log.error("Redis lSize异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 获取列表指定范围的元素
     *
     * @param key   键
     * @param start 起始索引
     * @param end   结束索引
     * @return 元素列表
     */
    public List<Object> lRange(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.error("Redis lRange异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 集合添加元素
     *
     * @param key    键
     * @param values 值数组
     * @return 添加的数量
     */
    public Long sAdd(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("Redis sAdd异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 集合移除元素
     *
     * @param key    键
     * @param values 值数组
     * @return 移除的数量
     */
    public Long sRemove(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            log.error("Redis sRemove异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 集合获取所有成员
     *
     * @param key 键
     * @return 成员集合
     */
    public Set<Object> sMembers(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("Redis sMembers异常，key：{}", key, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }

    /**
     * 判断元素是否在集合中
     *
     * @param key   键
     * @param value 值
     * @return true-存在 false-不存在
     */
    public Boolean sIsMember(String key, Object value) {
        try {
            return redisTemplate.opsForSet().isMember(key, value);
        } catch (Exception e) {
            log.error("Redis sIsMember异常，key：{}, value：{}", key, value, e);
            throw new RuntimeException("Redis操作失败", e);
        }
    }
}
