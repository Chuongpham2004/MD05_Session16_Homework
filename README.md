# MD05 Session 16: Logging trong Spring Boot cho môi trường Production

Bài tập module DevOps: cấu hình logging cho một ứng dụng Spring Boot chạy production. Gồm tách log level theo môi trường, cuộn file log, log JSON cho ELK, metadata tùy chỉnh, truy vết request bằng MDC và ghi log bất đồng bộ.

## Công nghệ

| Thành phần | Phiên bản |
|---|---|
| Java (toolchain) | 17 |
| Spring Boot | 4.2.0 (`spring-boot-starter-webmvc`) |
| Logback + SLF4J | theo Spring Boot |
| logstash-logback-encoder | 9.0 (dùng Jackson 3) |
| Build | Gradle wrapper |

## Danh sách bài tập

Mỗi bài là một commit và có một tag riêng. Xem code tại thời điểm làm bài bằng link `tree/<tag>`.

| Tag | Bài | Nội dung chính | File liên quan |
|---|---|---|---|
| [`bai1`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai1) | Log level theo môi trường | Dev dùng `DEBUG`, Prod dùng `INFO`. Không cấu hình log trong `application.yaml` chung | `application-dev.yml`, `application-prod.yml`, `LogLevelDemoRunner` |
| [`bai2`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai2) | RollingFileAppender | `SizeAndTimeBasedRollingPolicy`: mỗi file tối đa 10MB, giữ 30 ngày, tổng tối đa 3GB | `logback-spring.xml` |
| [`bai3`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai3) | Log JSON | `LogstashEncoder`: mỗi event là 1 dòng JSON, exception nằm trong `stack_trace`. Xử lý lỗi tập trung bằng `@RestControllerAdvice` | `logback-spring.xml`, `LogDemoController`, `GlobalExceptionHandler` |
| [`bai4`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai4) | Custom fields | Mọi dòng log có `app_name` và `env`, giá trị lấy theo profile | `logback-spring.xml`, `application*.yml` |
| [`bai5`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai5) | MDC traceId | Gắn `traceId` cho mọi dòng log trong cùng một HTTP request. Hỗ trợ header `X-Trace-Id` | `RequestInterceptor`, `WebMvcConfig`, `order/*` |
| [`bai6`](https://github.com/Chuongpham2004/MD05_Session16_Homework/tree/bai6) | AsyncAppender | Ghi log qua hàng đợi (`queueSize=512`, `discardingThreshold=0`), thread xử lý API không phải chờ IO | `logback-spring.xml` |

## Cấu trúc project

```
src/main/java/org/example/md05_session16_homework/
├── Md05Session16HomeworkApplication.java
├── LogLevelDemoRunner.java          # Lúc khởi động in ra mỗi log level 1 dòng (bài 1, 2)
├── config/WebMvcConfig.java         # Đăng ký interceptor (bài 5)
├── interceptor/RequestInterceptor.java  # Đưa traceId vào MDC (bài 5)
├── controller/LogDemoController.java    # Endpoint demo log và lỗi (bài 3, 6)
├── exception/                       # @RestControllerAdvice và response lỗi (bài 3)
└── order/                           # Luồng Controller -> Service -> Repository (bài 5)

src/main/resources/
├── application.yaml        # Cấu hình chung, profile mặc định là dev
├── application-dev.yml     # root DEBUG, env=development
├── application-prod.yml    # root INFO, env=production, tắt banner
└── logback-spring.xml      # Toàn bộ cấu hình appender
```

## Chạy ứng dụng

```powershell
./gradlew bootJar -x test

# Dev (mặc định): console dạng chữ có [traceId], file logs/app.log dạng JSON
java -jar build/libs/MD05_Session16_Homework-0.0.1-SNAPSHOT.jar

# Prod: console và file đều là JSON, log từ INFO trở lên, ghi async
java -jar build/libs/MD05_Session16_Homework-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

Có thể chạy bằng `./gradlew bootRun --args="--spring.profiles.active=prod"`, hoặc trong IntelliJ đặt **Active profiles** là `prod`.

### Chạy song song nhiều instance

Đường dẫn file log là đường dẫn tương đối `logs/app.log`. Nếu hai process chạy cùng thư mục, chúng sẽ ghi chung một file và log bị lẫn vào nhau. Muốn chạy song song thì đổi thư mục làm việc và port cho từng instance, ví dụ thêm `--server.port=8081`.

## Endpoint

| Method | Path | Mục đích | Kết quả |
|---|---|---|---|
| GET | `/api/demo/hello/{userId}` | Log INFO có field `user_id` | 200 |
| GET | `/api/demo/users/{id}` | Lỗi nghiệp vụ: log WARN, không có stack trace | 404 |
| GET | `/api/demo/error` | Lỗi không lường trước (chia cho 0): log ERROR có `stack_trace` | 500 |
| GET | `/api/demo/burst?lines=N` | Ghi N dòng log, trả về `logging_ms` là thời gian thread bị giữ để ghi log | 200 |
| POST | `/api/orders/{id}/checkout` | Luồng thanh toán 4 bước. `id` = 1, 2 thành công; 3 bị cổng thanh toán từ chối; id khác không tồn tại | 200 / 500 / 404 |

Mọi response dưới `/api/**` đều có header `X-Trace-Id`.

## Property tùy chỉnh

| Property | Mặc định | Ý nghĩa |
|---|---|---|
| `app.log.service-name` | `order-service` | Giá trị field `app_name` trong log JSON |
| `app.log.env` | `development` / `production` | Giá trị field `env`, đặt theo profile |
| `app.log.max-file-size` | `10MB` | Dung lượng tối đa mỗi file log. Hạ xuống để test cuộn file |
| `app.demo.spam-lines` | `0` | Số dòng log sinh thêm lúc khởi động, dùng để test cuộn file |

Có thể ghi đè các property này bằng tham số dòng lệnh (`--app.log.env=staging`) hoặc biến môi trường (`APP_LOG_ENV=staging`).

## Hướng dẫn test từng bài

### Bài 1: Log level theo profile
```powershell
java -jar build/libs/MD05_Session16_Homework-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```
Ở prod, `LogLevelDemoRunner` chỉ in các dòng `>>> INFO`, `>>> WARN`, `>>> ERROR`, không có dòng `>>> DEBUG`. Chạy lại không truyền profile (tức dev) sẽ thấy thêm dòng DEBUG và log của Spring.

### Bài 2: Cuộn file
```powershell
java -jar build/libs/MD05_Session16_Homework-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod --app.log.max-file-size=50KB --app.demo.spam-lines=5000
ls logs
```
Kết quả là các file `app-<ngày>.0.log`, `app-<ngày>.1.log`, ... mỗi file khoảng 50KB, và `app.log` là file đang được ghi.

### Bài 3 và 4: Log JSON và custom fields
Chạy với profile prod, rồi gọi:
```powershell
curl.exe localhost:8080/api/demo/error
```
Console in một dòng JSON có `"level":"ERROR"`, `"stack_trace":"java.lang.ArithmeticException: / by zero\r\n\tat ..."`, `"app_name":"order-service"`, `"env":"production"`. Client chỉ nhận response lỗi gọn, không thấy stack trace.

### Bài 5: traceId
Chạy profile dev, rồi gửi nhiều request cùng lúc:
```powershell
curl.exe -X POST --parallel localhost:8080/api/orders/1/checkout localhost:8080/api/orders/2/checkout localhost:8080/api/orders/3/checkout localhost:8080/api/orders/99/checkout
curl.exe -i -X POST -H "X-Trace-Id: my-trace-1" localhost:8080/api/orders/1/checkout
```
Log của các request đan xen vào nhau, nhưng mỗi dòng có `[traceId]` riêng nên lọc ra được từng luồng. Request gửi kèm header `X-Trace-Id` sẽ dùng lại đúng mã đó.

### Bài 6: AsyncAppender
```powershell
curl.exe "localhost:8080/api/demo/burst?lines=20"
```
Field `logging_ms` trong response cho biết thời gian thread xử lý request bị giữ lại để ghi log. Kết quả đo trên máy làm bài (profile prod, 20 dòng/request, 4 request đồng thời):

| Kiểu ghi | Throughput | `logging_ms` trung bình |
|---|---|---|
| Đồng bộ (`root` → `FILE`) | ~136 req/s | ~6 ms |
| Async (`root` → `ASYNC_FILE`) | ~169 req/s | ~0,06 ms |

Khi log sinh ra liên tục nhanh hơn tốc độ ghi đĩa, hàng đợi 512 chỗ sẽ đầy. Vì `neverBlock=false`, thread API lại phải chờ như khi ghi đồng bộ. Async giúp hấp thụ những đợt log tăng đột biến, nhưng không làm đĩa ghi nhanh hơn.

## Ghi chú

- Thư mục `logs/` nằm trong `.gitignore`.
- Khi tắt app bình thường, Spring Boot cho Logback thời gian ghi nốt hàng đợi (tối đa `maxFlushTime` = 5 giây). Nếu process bị kill đột ngột (`kill -9`), log còn trong hàng đợi sẽ mất.
- `RequestInterceptor` chỉ chạy quanh controller. Log sinh ra trước đó (Servlet Filter, khởi tạo `DispatcherServlet`) sẽ không có traceId.
