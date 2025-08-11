package com.jojo.boot.graalvmwebtest.entity;

import org.springframework.security.core.GrantedAuthority;

public class Role implements GrantedAuthority {

    /**
     * 自增长 ID，唯一标识
     */
    private Long id;

    /**
     * 角色名称，有唯一约束，不能重复
     */
    private String authority;

    @Override
    public String getAuthority() {
        return authority;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAuthority(String authority) {
        this.authority = authority;
    }
}
