package org.example.md05_session16_homework.controller;

import org.example.md05_session16_homework.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static net.logstash.logback.argument.StructuredArguments.kv;

@RestController
@RequestMapping("/api/demo")
public class LogDemoController {

    private static final Logger log = LoggerFactory.getLogger(LogDemoController.class);

    /** Request bình thường -> 1 dòng log INFO dạng JSON, kèm field riêng user_id. */
    @GetMapping("/hello/{userId}")
    public Map<String, String> hello(@PathVariable String userId) {
        log.info("Say hello to user", kv("user_id", userId));
        return Map.of("message", "Hello " + userId);
    }

    /** Lỗi không lường trước (Exception nhiều dòng) -> GlobalExceptionHandler log ERROR + stack_trace. */
    @GetMapping("/error")
    public Map<String, String> error() {
        log.info("About to divide by zero");
        int result = 10 / 0;
        return Map.of("result", String.valueOf(result));
    }

    /** Lỗi nghiệp vụ -> GlobalExceptionHandler log WARN, trả 404. */
    @GetMapping("/users/{id}")
    public Map<String, String> findUser(@PathVariable Long id) {
        throw new ResourceNotFoundException("User " + id + " not found");
    }
}
