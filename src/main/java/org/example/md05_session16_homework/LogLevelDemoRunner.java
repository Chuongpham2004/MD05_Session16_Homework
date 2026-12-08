package org.example.md05_session16_homework;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Ghi 1 dòng log ở mỗi level khi ứng dụng khởi động,
 * để quan sát level nào bị lọc theo từng profile.
 */
@Component
public class LogLevelDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LogLevelDemoRunner.class);

    private final Environment env;

    public LogLevelDemoRunner(Environment env) {
        this.env = env;
    }

    @Override
    public void run(String... args) {
        log.info("===== Active profiles: {} =====", Arrays.toString(env.getActiveProfiles()));
        log.trace(">>> TRACE message");
        log.debug(">>> DEBUG message");
        log.info(">>> INFO message");
        log.warn(">>> WARN message");
        log.error(">>> ERROR message");

        // Bài 2: sinh nhiều log để quan sát file bị cuộn (rolling). Mặc định 0 = tắt.
        int spamLines = env.getProperty("app.demo.spam-lines", Integer.class, 0);
        for (int i = 1; i <= spamLines; i++) {
            log.info("Spam log line #{} - dòng log mẫu để làm đầy file và kích hoạt rolling", i);
        }
    }
}
