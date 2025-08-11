package com.jojo.boot.graalvmwebtest.utils;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Component
public class TotpUtil {

    private static final Logger logger = LoggerFactory.getLogger(TotpUtil.class);

    public static final int TIME_STEP = 60 * 5;
    private static final int PASSWORD_LENGTH = 6;
    private KeyGenerator keyGenerator;
    private TimeBasedOneTimePasswordGenerator totpGenerator;
    private String algorithm;

    {
        try {
            totpGenerator = new TimeBasedOneTimePasswordGenerator(Duration.ofSeconds(TIME_STEP), PASSWORD_LENGTH, TimeBasedOneTimePasswordGenerator.TOTP_ALGORITHM_HMAC_SHA512);
            algorithm = totpGenerator.getAlgorithm();
            keyGenerator = KeyGenerator.getInstance(algorithm);
            keyGenerator.init(1024);
        } catch (NoSuchAlgorithmException e) {
            logger.error("没有找到算法{}", algorithm, e);
        }
    }

    public Optional<String> createTotp(String keyStr) {
        try {
            return Optional.of(createTotp(decodeKeyFromString(keyStr), Instant.now()));
        } catch (InvalidKeyException e) {
            logger.error("获取totp失败", e);
            return Optional.empty();
        }
    }

    public String createTotp(Key key, Instant time) throws InvalidKeyException {
        int password = totpGenerator.generateOneTimePassword(key, time);
        String fmtStr = "%0" + PASSWORD_LENGTH + "d";
        return String.format(fmtStr, password);
    }

    public boolean verify(String code, Key key) throws InvalidKeyException {
        Instant now = Instant.now();
        return StringUtils.equals(code, createTotp(key, now));
    }

    public String encodeKey2String() {
        return encodeKey2String(generateKey());
    }

    public Key decodeKeyFromString(String keyStr) {
        return new SecretKeySpec(Base64.getDecoder().decode(keyStr), algorithm);
    }

    private Key generateKey() {
        return keyGenerator.generateKey();
    }

    private String encodeKey2String(Key key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public static void main(String[] args) {
        var totp = new TotpUtil();
        String key = totp.encodeKey2String();
        System.out.println(key);
    }

}
