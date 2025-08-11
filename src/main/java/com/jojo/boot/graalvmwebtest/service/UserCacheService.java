package com.jojo.boot.graalvmwebtest.service;

import com.jojo.boot.graalvmwebtest.entity.User;
import com.jojo.boot.graalvmwebtest.utils.TotpUtil;
import org.apache.commons.lang3.RandomStringUtils;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.InvalidKeyException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class UserCacheService {

    public static final String CACHE_MFA = "cacheMfa";

    private static final Logger logger = LoggerFactory.getLogger(UserCacheService.class);

    public UserCacheService(RedissonClient redissonClient, TotpUtil totpUtil) {
        this.redissonClient = redissonClient;
        this.totpUtil = totpUtil;
    }

    private final RedissonClient redissonClient;
    private final TotpUtil totpUtil;

    public String cacheUser(User user) {
        String mfaId = RandomStringUtils.secure().nextAlphanumeric(12);
        logger.debug("生成 mfaId: {}", mfaId);
        RMapCache<String, User> cache = redissonClient.getMapCache(CACHE_MFA);
        if (!cache.containsKey(mfaId)) {
            cache.put(mfaId, user, TotpUtil.TIME_STEP, TimeUnit.SECONDS);
        }
        return mfaId;
    }

    public Optional<User> retrieveUser(String mfaId) {
        logger.debug("输入参数 mfaId: {}", mfaId);
        RMapCache<String, User> cache = redissonClient.getMapCache(CACHE_MFA);
        if (cache.containsKey(mfaId)) {
            logger.debug("找到 mfaId {}", mfaId);
            return Optional.of(cache.get(mfaId));
        }
        return Optional.empty();
    }

    public Optional<User> verifyTotp(String mfaId, String code) {
        logger.debug("输入参数 mfaId: {}, code: {}", mfaId, code);
        RMapCache<String, User> cache = redissonClient.getMapCache(CACHE_MFA);
        if (!cache.containsKey(mfaId) || cache.get(mfaId) == null) {
            return Optional.empty();
        }
        User cachedUser = cache.get(mfaId);
        logger.debug("找到用户 {}", cachedUser);
        try {
            boolean isValid = totpUtil.verify(code,totpUtil.decodeKeyFromString(cachedUser.getMfaKey()));
            logger.debug("code {} 的验证结果为 {}", code, isValid);
            if (!isValid) {
                return Optional.empty();
            }
            cache.remove(mfaId);
            logger.debug("移除 mfaId: {}", mfaId);
            return Optional.of(cachedUser);
        } catch (InvalidKeyException e) {
            logger.error("Key is invalid {}", e.getLocalizedMessage());
        }
        return Optional.empty();
    }
}
