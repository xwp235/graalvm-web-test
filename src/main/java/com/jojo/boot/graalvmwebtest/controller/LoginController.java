package com.jojo.boot.graalvmwebtest.controller;

import com.jojo.boot.graalvmwebtest.dto.SendTotpDto;
import com.jojo.boot.graalvmwebtest.dto.TotpVerificationDto;
import com.jojo.boot.graalvmwebtest.entity.JsonResp;
import com.jojo.boot.graalvmwebtest.enums.MfaType;
import com.jojo.boot.graalvmwebtest.service.EmailService;
import com.jojo.boot.graalvmwebtest.service.SmsService;
import com.jojo.boot.graalvmwebtest.service.UserCacheService;
import com.jojo.boot.graalvmwebtest.service.UserService;
import com.jojo.boot.graalvmwebtest.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.naming.AuthenticationException;
import java.security.InvalidKeyException;

@RestController
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final UserService userService;
   private final UserCacheService userCacheService;
   private final SmsService smsService;
   private final EmailService emailService;

    public LoginController(UserService userService,UserCacheService userCacheService, SmsService smsService,EmailService emailService) {
        this.userService = userService;
        this.userCacheService = userCacheService;
        this.smsService = smsService;
        this.emailService =emailService;
    }

    @PostMapping("login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request,
                                   HttpServletResponse response) {
        return userService.findOptionalByUsernameAndPassword(loginRequest.username, loginRequest.password)
                .map(user -> {
                      // 1. 升级密码编码
//                    userService.upgradePasswordEncodingIfNeeded(user, loginDTO.getPassword());
                      // 2. 验证
//                    if (!user.isEnabled()) {
//                        throw new UserNotEnabledProblem();
//                    }
//                    if (!user.isAccountNonLocked()) {
//                        throw new UserAccountLockedProblem();
//                    }
//                    if (!user.isAccountNonExpired()) {
//                        throw new UserAccountExpiredProblem();
//                    }
                    // 不使用多因子认证
                    if (!user.isUsingMfa()) {
                        userService.login(loginRequest.username,loginRequest.password,response,request);
                        return ResponseEntity.ok().body(JsonResp.ok());
                    }
                    // 使用多因子认证
                    String mfaId = userCacheService.cacheUser(user);
                    return ResponseEntity
                            .status(HttpStatus.UNAUTHORIZED)
                            .header("X-Authenticate", "mfa", "realm=" + mfaId)
                            .body(JsonResp.error("进入TOTP认证"));
                })
                .orElseThrow(() -> new BadCredentialsException("password error"));
    }

    @PutMapping("totp")
    public void sendTotp( @RequestBody SendTotpDto sendTotpDto) {
        userCacheService.retrieveUser(sendTotpDto.getMfaId())
                .flatMap(user -> userService.createTotp(user).map(code -> Pair.of(user, code)))
                .ifPresentOrElse(pair -> {
                    logger.debug("totp: {}", pair.getSecond());
                    if (sendTotpDto.getMfaType() == MfaType.SMS) {
                        smsService.send(pair.getFirst().getMobile(), pair.getSecond());
                    } else {
                        emailService.send(pair.getFirst().getEmail(), pair.getSecond());
                    }
                }, () -> {
                    throw new AuthenticationServiceException("TOTP发送失败");
                });
    }

    public record LoginRequest(String username, String password) {
    }

    @PostMapping("totp")
    public void verifyTotp(@RequestBody TotpVerificationDto totpVerificationDto, HttpServletRequest request,
                           HttpServletResponse response) {
        User user = userCacheService.verifyTotp(totpVerificationDto.getMfaId(), totpVerificationDto.getCode())
                .map(User::getUsername)
                .flatMap(userService::findOptionalByUsername).orElseThrow(() -> new AuthenticationServiceException(
                        "校验TOTP失败"));
        userService.loginWithTotp(user, request,response);
    }

}
