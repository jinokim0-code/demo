package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.domain.TestDB;
import com.example.demo.model.service.TestService;

@Controller
public class DemoController {

    @Autowired
    TestService testService;

    @GetMapping("/hello")
    public String hello(Model model) {
        model.addAttribute("data", "반갑습니다.");
        return "hello";
    }

    @GetMapping("/hello2") // [2주차 연습] 속성 5개를 화면에 전달
    public String hello2(Model model) {
        model.addAttribute("data1", "안녕하세요!");
        model.addAttribute("data2", "두 번째 헬로 페이지입니다.");
        model.addAttribute("data3", "스프링 부트를 공부하고 있습니다.");
        model.addAttribute("data4", "타임리프로 값을 출력합니다.");
        model.addAttribute("data5", "감사합니다.");
        return "hello2"; // templates/hello2.html
    }

    @GetMapping("/testdb")
    public String getAllTestDBs(Model model) {
        // TestDB test = testService.findByName("홍길동");
        // model.addAttribute("data4", test);
        // System.out.println("데이터 출력 디버그 : " + test);
        List<TestDB> users = testService.findAll();
        model.addAttribute("users", users);
        return "testdb";
    }
}