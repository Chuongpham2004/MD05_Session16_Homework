package org.example.md05_session16_homework.order;

import org.example.md05_session16_homework.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final long PAYMENT_LIMIT = 50_000_000L;

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public String checkout(Long orderId) {
        log.info("Step 1 - validate order {}", orderId);
        long amount = orderRepository.findAmountById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " not found"));

        log.info("Step 2 - reserve stock for order {}", orderId);
        simulateWork();

        log.info("Step 3 - charge payment {} VND for order {}", amount, orderId);
        simulateWork();
        if (amount > PAYMENT_LIMIT) {
            throw new IllegalStateException("Payment gateway rejected: amount " + amount + " exceeds limit");
        }

        log.info("Step 4 - order {} paid successfully", orderId);
        return "PAID";
    }

    /** Giả lập xử lý mất thời gian để các request chạy đồng thời đan xen log vào nhau. */
    private void simulateWork() {
        try {
            Thread.sleep(20 + (long) (Math.random() * 50));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
