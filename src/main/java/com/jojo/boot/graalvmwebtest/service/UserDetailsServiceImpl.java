package com.jojo.boot.graalvmwebtest.service;

import com.jojo.boot.graalvmwebtest.entity.User;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final JdbcClient jdbcClient;

    public UserDetailsServiceImpl(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String sql = "select * from mooc_users where username = ?" ;
        Optional<User> opUser = this.jdbcClient.sql(sql)
                .param(username)
                .query(User.class).optional() ;
        return opUser.orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
