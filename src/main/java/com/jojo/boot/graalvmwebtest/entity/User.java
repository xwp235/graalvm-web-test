package com.jojo.boot.graalvmwebtest.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

public class User implements UserDetails {
    /**
     * 自增长 ID，唯一标识
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 姓名
     */
    private String name;

    /**
     * 是否激活，默认激活
     */
    private Boolean enabled = true;

    /**
     * 账户是否未过期，默认未过期
     */
    private Boolean accountNonExpired = true;

    /**
     * 账户是否未锁定，默认未锁定
     */
    private Boolean accountNonLocked = true;

    /**
     * 密码是否未过期，默认未过期
     */
    private Boolean credentialsNonExpired = true;

    /**
     * 密码哈希
     */
    private String password;

    private String passwordHash;

    /**
     * 电邮地址
     */
    private String email;

    /**
     * 是否启用两步验证
     */
    private boolean usingMfa = false;

    /**
     * 两步验证的key
     */
    @JsonIgnore
    private String mfaKey;

    /**
     * 角色列表，使用 Set 确保不重复
     */
    private Set<Role> authorities;

    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public boolean isUsingMfa() {
        return usingMfa;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    public Long getId() {
        return id;
    }

    public String getMobile() {
        return mobile;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMfaKey() {
        return mfaKey;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setMfaKey(String mfaKey) {
        this.mfaKey = mfaKey;
    }
}
