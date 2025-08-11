package com.jojo.boot.graalvmwebtest.service;

public interface SmsService {

    default void send(String mobile, String msg) {
        System.out.println("手机号:"+mobile+",msg:"+msg);
    }

}
