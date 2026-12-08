package org.example.md05_session16_homework.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

/** Repository giả lập (in-memory) để minh họa log xuyên Controller -> Service -> Repository. */
@Repository
public class OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);

    /** orderId -> số tiền đơn hàng */
    private final Map<Long, Long> orders = Map.of(
            1L, 150_000L,
            2L, 2_500_000L,
            3L, 99_000_000L // vượt hạn mức -> thanh toán lỗi
    );

    public Optional<Long> findAmountById(Long orderId) {
        log.info("Query order from DB: orderId={}", orderId);
        return Optional.ofNullable(orders.get(orderId));
    }
}
