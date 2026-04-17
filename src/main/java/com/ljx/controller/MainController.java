package com.ljx.controller;

import com.ljx.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class MainController {

    @GetMapping("/hea")
    public Result hello() {
        return Result.success("hello world");
    }

}
