package com.jojo.boot.graalvmwebtest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.*;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity(debug = true)
public class SecurityConfig {

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    AuthenticationManager authenticationManager(
            PasswordEncoder passwordEncoder,
            AuthenticationEventPublisher authenticationEventPublisher,
            UserDetailsService userDetailsServiceImpl
    ) {
        var authenticationProvider = new DaoAuthenticationProvider(userDetailsServiceImpl);
//        authenticationProvider.setAuthoritiesMapper(authoritiesMapper);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        var providerManager = new ProviderManager(authenticationProvider);
        providerManager.setEraseCredentialsAfterAuthentication(true);
        providerManager.setAuthenticationEventPublisher(authenticationEventPublisher);
        return providerManager;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity,
                                    SecurityContextRepository securityContextRepository,
                                    AuthenticationManager authenticationManager) throws Exception {
        return httpSecurity
                // 禁止匿名用户登录
                .csrf(CsrfConfigurer::disable)  // 关闭 CSRF
                .anonymous(AnonymousConfigurer::disable)
                .securityContext((securityContext) -> securityContext
                        // 指定了 SecurityContext 的存储库
                        .securityContextRepository(securityContextRepository)
                        // 设置 requireExplicitSave(true) 后，SecurityContext 的更改不会自动保存到 SecurityContextRepository 中，只有显式调用保存方法时才会生效
                        .requireExplicitSave(true)
                )
                .requestCache(Customizer.withDefaults())
                .cors(Customizer.withDefaults())
                .headers(headers ->
                        headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable)
                )
                // http-basic配置,配置为不开启
                .httpBasic(HttpBasicConfigurer::disable)
                .formLogin(FormLoginConfigurer::disable)
                .authenticationManager(authenticationManager)
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth->auth.requestMatchers("/login","/totp").permitAll().anyRequest().authenticated())
                .build();
    }

}
