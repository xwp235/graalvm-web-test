package com.jojo.boot.graalvmwebtest.service;

import com.jojo.boot.graalvmwebtest.entity.User;
import com.jojo.boot.graalvmwebtest.utils.TotpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsServiceImpl;
    private final PasswordEncoder passwordEncoder;
    private final TotpUtil totpUtil;
    private final SecurityContextRepository securityContextRepository;

    public UserService(AuthenticationManager authenticationManager, UserDetailsServiceImpl userDetailsServiceImpl,
                       PasswordEncoder passwordEncoder,
                       TotpUtil totpUtil,
                       SecurityContextRepository securityContextRepository) {
        this.authenticationManager = authenticationManager;
        this.userDetailsServiceImpl = userDetailsServiceImpl;
        this.passwordEncoder = passwordEncoder;
        this.totpUtil = totpUtil;
        this.securityContextRepository = securityContextRepository;
    }

    public void login(String username, String password, HttpServletResponse response, HttpServletRequest request) {
        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(username, password);
        Authentication authentication =
                this.authenticationManager.authenticate(authenticationRequest);
        // 保存到当前线程
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // 显式保存到 session
        securityContextRepository.saveContext(context, request, response);
    }

    public void login(User user,HttpServletResponse response, HttpServletRequest request) {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(user, null,
                user.getAuthorities());
        // 保存到当前线程
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // 显式保存到 session
        securityContextRepository.saveContext(context, request, response);

    }



    public Optional<User> findOptionalByUsernameAndPassword(String username, String password){
        User user = findOptionalByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        String dbPassword = user.getPasswordHash();
        if (passwordEncoder.matches(password, dbPassword)){
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public Optional<User> findOptionalByUsername(String username) {
        return Optional.of((User)userDetailsServiceImpl.loadUserByUsername(username));
    }



    public Optional<String> createTotp(User user) {
        return totpUtil.createTotp(user.getMfaKey());
    }

//    public void upgradePasswordEncodingIfNeeded(User user, String rawPassword) {
//        if (passwordEncoder.upgradeEncoding(user.getPassword())) {
//            userRepo.save(user.withPassword(passwordEncoder.encode(rawPassword)));
//        }
//    }

    public void loginWithTotp(User user,HttpServletRequest request,HttpServletResponse response) {
//        user.setMfaKey(totpUtil.encodeKey2String());
//        val saved = saveUser(toSave);
        login(user,response,request);
    }

}
