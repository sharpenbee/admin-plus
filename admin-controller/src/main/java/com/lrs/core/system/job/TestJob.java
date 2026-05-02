package com.lrs.core.system.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class TestJob {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void execute() {
        String time = LocalDateTime.now().format(FORMATTER);
        log.info("【定时任务测试】执行时间: {}", time);
        System.out.println("【定时任务测试】TestJob 执行了，时间: " + time);
    }

    public void executeWithParam(String param) {
        String time = LocalDateTime.now().format(FORMATTER);
        log.info("【定时任务测试】带参数执行，参数: {}, 时间: {}", param, time);
        System.out.println("【定时任务测试】TestJob 带参数执行了，参数: " + param + ", 时间: " + time);
    }
}
