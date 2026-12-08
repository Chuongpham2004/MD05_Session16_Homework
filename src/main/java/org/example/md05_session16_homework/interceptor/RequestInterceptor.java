package org.example.md05_session16_homework.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * Gắn traceId vào MDC cho mỗi HTTP request.
 * MDC lưu theo ThreadLocal: mọi dòng log chạy trên cùng thread xử lý request
 * (Controller -> Service -> Repository -> ExceptionHandler) đều tự có traceId.
 */
@Component
public class RequestInterceptor implements HandlerInterceptor {

    public static final String TRACE_ID = "traceId";
    public static final String TRACE_HEADER = "X-Trace-Id";
    private static final String START_TIME = RequestInterceptor.class.getName() + ".startTime";

    private static final Logger log = LoggerFactory.getLogger(RequestInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Nếu service phía trước (gateway, service khác) đã gửi traceId thì dùng lại -> trace xuyên nhiều service
        String traceId = request.getHeader(TRACE_HEADER);
        if (!StringUtils.hasText(traceId)) {
            traceId = UUID.randomUUID().toString();
        }
        MDC.put(TRACE_ID, traceId);
        // Trả traceId về cho client: user báo lỗi kèm mã này -> dev search ngay trên Kibana
        response.setHeader(TRACE_HEADER, traceId);

        request.setAttribute(START_TIME, System.currentTimeMillis());
        log.info("Request started: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        try {
            long start = (long) request.getAttribute(START_TIME);
            log.info("Request completed: {} {} -> {} in {} ms",
                    request.getMethod(), request.getRequestURI(), response.getStatus(),
                    System.currentTimeMillis() - start);
        } finally {
            // BẮT BUỘC: thread của Tomcat được tái sử dụng (thread pool).
            // Không remove -> request sau chạy trên thread này sẽ dính traceId cũ.
            MDC.remove(TRACE_ID);
        }
    }
}
