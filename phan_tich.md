# Phân tích: Tại sao chỉ in log trong @Before Advice không thể ngăn chặn phương thức gốc thực thi?

## 1. Cơ chế hoạt động của @Before Advice trong AOP

Trong Spring AOP, `@Before` là một loại **Advice** (lời khuyên) chạy **trước** khi phương thức mục tiêu (target method) được thực thi. Tuy nhiên, bản thân `@Before` **không có cơ chế kiểm soát luồng** — nó chỉ đơn giản là chèn thêm logic chạy trước, sau đó **luồng thực thi tự động tiếp tục** xuống phương thức gốc.

## 2. Vấn đề của đoạn code gốc

```java
@Before("execution(* com.example.aopdemo.service.ProductService.add*(..))")
public void verifyUser(JoinPoint joinPoint) {
    if (!"ADMIN".equals(currentUserRole)) {
        System.out.println("!! TRUY CẬP BỊ TỪ CHỐI !! User không có quyền.");
        // Chỉ in log → không có gì dừng luồng lại!
    }
}
```

Khi `@Before` Advice hoàn thành (dù có in log hay không), Spring AOP **không nhận được bất kỳ tín hiệu nào** yêu cầu dừng lại. Vì vậy, nó tiếp tục gọi phương thức gốc `addProduct(...)` một cách bình thường.

## 3. Nguyên nhân gốc rễ

| Hành động trong Advice | Kết quả |
|---|---|
| `System.out.println(...)` | In ra màn hình, luồng vẫn tiếp tục |
| `return;` (thoát sớm khỏi advice) | Advice kết thúc sớm, nhưng luồng **vẫn** tiếp tục gọi phương thức gốc |
| `throw new RuntimeException(...)` | Ném ngoại lệ, **ngắt hoàn toàn** luồng thực thi |

Lý do là `@Before` Advice và phương thức gốc là hai bước **độc lập** trong chuỗi thực thi của AOP proxy. Việc `return` sớm trong Advice chỉ kết thúc Advice đó, không hủy bỏ lời gọi phương thức gốc đã được lên lịch.

## 4. Giải pháp đúng: Ném ngoại lệ

Cách duy nhất để `@Before` Advice **thực sự ngăn chặn** phương thức gốc là ném ra một **ngoại lệ (Exception)**. Khi một ngoại lệ được ném ra, stack call bị phá vỡ, và phương thức gốc sẽ không bao giờ được gọi.

```java
@Before("execution(* com.session07_bai2.service.ProductService.add*(..))")
public void verifyUser(JoinPoint joinPoint) {
    if (!"ADMIN".equals(currentUserRole)) {
        throw new RuntimeException("TRUY CAP BI TU CHOI: User khong co quyen thuc hien hanh dong nay.");
    }
}
```

Với `throw`, luồng thực thi bị ngắt ngay lập tức tại dòng đó, exception lan truyền lên call stack, và `addProduct(...)` sẽ **không bao giờ chạy**.

## 5. Tóm tắt

- `System.out.println` → chỉ in thông báo, **không ngăn chặn** được gì.
- `return` trong `@Before` Advice → Advice kết thúc, phương thức gốc **vẫn chạy**.
- `throw new RuntimeException(...)` → ngắt luồng ngay lập tức, phương thức gốc **bị chặn hoàn toàn**.
