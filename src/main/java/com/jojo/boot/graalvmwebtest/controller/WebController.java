package com.jojo.boot.graalvmwebtest.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebController {

    @GetMapping
    public String index() {
        return "GraalVM生成本地可执行文件";
    }

}
