package com.jojo.boot.graalvmwebtest.service;

public interface EmailService {
    default void send(String email, String msg) {
        System.out.println("邮箱:"+email+",msg:"+msg);
    }
}
