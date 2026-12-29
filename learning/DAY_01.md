# Ngày 01 — Kiểu dữ liệu và method → đọc luồng API

> Rà soát bổ sung 2026-12-28: chặn DTO sản phẩm null trên ba đường ghi; 8 test product-service pass. Xem [tổng hợp ngày 1–3](./DAY_03.md) ở cuối tài liệu để đọc các thay đổi và kết quả verify mới nhất.

> Kiểm chứng lại 2026-12-24: `java learning/day01/QuantityExercise.java` đạt 9/9 ca, exit 0. `mvn -o -pl product-service,order-service -am verify -DskipTests=false` BUILD SUCCESS; product-service 7 tests, order-service 4 tests, common-core 7 và common-spring 3 tests đều không fail/error/skip; hai service đóng gói Spring Boot JAR thành công. Đây là build/unit test, chưa khởi động service hoặc kiểm HTTP/DB thật.

## 1. Thông tin và mục tiêu

- Theo [plan 20 ngày](../JAVA_BACKEND_20_DAYS.md). Trạng thái: **Đã chuẩn bị, chưa hoàn thành**.
- Điều kiện: biết mở terminal và file Java; chưa cần Spring hay Docker.
- Mục tiêu: phân biệt primitive/reference; trace if/method; giải thích pass-by-value; nhận diện overflow; đọc controller → service → repository.
- Tự viết đúng một hàm phân loại quantity, không viết CRUD.
- Không học hôm nay: JPA chuyên sâu, transaction, concurrency, JWT.
- Khung 360 phút: lý thuyết 90; đọc code 30; bài chính 60; review 30; AI giải thích/hoàn thiện 60; kiểm chứng 45; ôn 30; nhật ký 15. Có thể chia hai phiên.

## 2. Bản đồ khái niệm

HTTP mang dữ liệu vào controller. Java dùng kiểu dữ liệu để biểu diễn, method để xử lý, if để quyết định. Service xử lý nghiệp vụ; repository truy cập dữ liệu. Java thuần chạy không cần Spring; Spring định tuyến HTTP và cung cấp implementation repository qua Spring Data JPA.

## 3. Lý thuyết Java Core

### 3.1. Primitive và reference

Primitive lưu giá trị như `int`, `boolean`, `long`. Reference là giá trị tham chiếu đến object, có thể là `null`. Cần phân biệt để hiểu phép gán và lỗi null.

```java
int a = 7;
int b = a;
b = 9;
int[] first = {7};
int[] second = first;
second[0] = 9;
System.out.println(a);        // 7
System.out.println(first[0]); // 9
```

Trace: b nhận bản sao số 7; gán b không đổi a. Hai biến mảng giữ tham chiếu đến cùng mảng; sửa phần tử qua second làm first thấy thay đổi.

Lỗi thường gặp: tưởng mọi phép gán đều sao chép object. `Integer` là wrapper object, không phải primitive; tự chuyển `Integer null` sang `int` gây NullPointerException. Dùng `int` khi bắt buộc có số; nếu dùng `Integer` để biểu diễn thiếu giá trị phải xử lý null. Trong project, tham số amount của service là Integer và được kiểm tra null.

### 3.2. Method, scope và pass-by-value

Method là khối xử lý có tên, tham số và kiểu kết quả. Scope là phạm vi tên biến có hiệu lực; biến khai báo trong block không dùng được ngoài block. Tách method giúp diễn đạt một việc và kiểm tra riêng.

Java **luôn truyền bản sao giá trị**, kể cả giá trị tham chiếu.

```java
static void change(int count, int[] box) {
    count = 99;
    box[0] = 8;
    box = new int[]{100};
}
// Trong main:
int count = 2;
int[] box = {3};
change(count, box);
System.out.println(count);  // 2
System.out.println(box[0]); // 8
```

Trace: count cục bộ là bản sao 2; box cục bộ ban đầu trỏ cùng mảng nên sửa được phần tử thành 8. Gán box sang mảng mới chỉ đổi bản sao tham chiếu, không đổi box bên main. Phản ví dụ: nói “Java truyền object bằng tham chiếu” sẽ dự đoán sai output 100. Tránh sửa object đầu vào khi hợp đồng chỉ yêu cầu tính kết quả. Trong service, `product.setQuantity(...)` sửa object, khác với gán lại biến product.

### 3.3. Toán tử, if, return và loop

Toán tử so sánh tạo boolean; if chọn nhánh; return kết thúc method ngay. `&&` chỉ xét vế phải nếu vế trái đúng, `||` chỉ xét vế phải nếu vế trái sai. Điều này giúp kiểm tra null trước khi đọc giá trị.

```java
int age = 16;
if (age < 0) {
    System.out.println("Sai dữ liệu");
} else if (age < 18) {
    System.out.println("Chưa đủ tuổi");
} else {
    System.out.println("Đủ tuổi");
}
for (int i = 0; i < 2; i++) {
    System.out.println(i);
}
```

Output: Chưa đủ tuổi, rồi 0, rồi 1 trên các dòng riêng. Trace: điều kiện đầu sai, điều kiện thứ hai đúng; vòng lặp tăng i sau mỗi lượt rồi dừng ở 2. i chỉ tồn tại trong vòng for. Lỗi: dùng nhiều if độc lập khi chỉ muốn đúng một kết quả, hoặc vòng lặp không cập nhật biến. Bài chính không cần loop; loop chỉ hữu ích để chạy danh sách ca thử. Guard là điều kiện chặn input sai sớm; xem guard amount trong service.

### 3.4. Ép kiểu và overflow

Ép kiểu chuyển giá trị sang kiểu khác. Chuyển sang kiểu hẹp có thể mất dữ liệu; overflow là kết quả số nguyên vượt miền biểu diễn và quay vòng, không tự báo lỗi.

```java
int max = Integer.MAX_VALUE;
System.out.println(max + 1);        // -2147483648
long wrong = max + 1;
long right = (long) max + 1;
System.out.println(wrong);          // -2147483648
System.out.println(right);          // 2147483648
System.out.println((int) 3.9);      // 3
```

Trace: phép cộng int xảy ra trước khi gán long nên wrong đã bị overflow; ép một toán hạng thành long trước phép cộng làm right đúng. Ép double sang int ở ví dụ bỏ phần thập phân, không làm tròn. Không dùng phép trừ thay cho so sánh thứ tự: input cực trị có thể đảo dấu kết quả. Trong project, phép cộng quantity ở incrementQuantity là vị trí cần rà soát sau review, chưa kết luận mọi đường đi đều lỗi.

## 4. Áp dụng backend

Đọc lần lượt:

1. [ProductController](../product-service/src/main/java/com/ecommerce/productservice/controller/ProductController.java), method findById: mapping GET `/api/products/{productId}`, nhận String và dùng Integer.parseInt.
2. [ProductServiceImpl](../product-service/src/main/java/com/ecommerce/productservice/service/impl/ProductServiceImpl.java), method findById: gọi repository, map entity sang DTO, ném ProductNotFoundException khi không tìm thấy.
3. [ProductRepository](../product-service/src/main/java/com/ecommerce/productservice/repository/ProductRepository.java): interface kế thừa JpaRepository; Spring Data cung cấp implementation lúc chạy.

Trace dự kiến: request có id hợp lệ → controller → service → repository → DB → entity → DTO → response. Đọc code chứng minh luồng dự kiến, không chứng minh máy đang chạy được API. Chuỗi không phải số có thể làm parseInt ném NumberFormatException; chưa suy đoán HTTP status nếu chưa kiểm tra xử lý exception.

Build xanh chỉ chứng minh build; startup còn phụ thuộc cấu hình và DB; frontend trả HTML 200 không chứng minh endpoint sản phẩm hoạt động. Khi kiểm API phải xem đúng URL, response body, content-type và dữ liệu. Chưa cần khởi động DB cho bài Java hôm nay.

## 5. Kiểm tra hiểu nhanh

1. Vì sao ví dụ primitive/reference in 7 và 9?
2. Vì sao ví dụ change in 2 và 8, không phải 99 và 100?
3. Vì sao gán biểu thức vào long chưa chắc tránh overflow?
4. Nếu bỏ else trong ví dụ age và dùng các if độc lập thì có thể in nhiều thông báo không?
5. Build thành công và trang chủ trả HTML 200 có đủ kết luận API truy vấn được DB không? Thiếu bằng chứng gì?

Hãy tự trả lời trước; chưa có câu trả lời của người học.

## 6. Đúng một bài code chính — classifyQuantity

### 6.1. Bài toán và hợp đồng

Viết hàm phân loại yêu cầu mua theo tồn kho. Invariant là điều luôn đúng: hàm không đổi dữ liệu, trả đúng một trong ba chuỗi và không chấp nhận mua quá tồn.

- Input: hai số int requested (muốn mua), available (tồn hiện có).
- Nếu requested <= 0 hoặc available < 0: trả `INVALID`, ưu tiên hơn các trường hợp khác.
- Nếu input hợp lệ nhưng yêu cầu vượt tồn: `INSUFFICIENT`.
- Còn lại: `ACCEPTED`. Tồn bằng 0 hợp lệ nhưng không đủ cho yêu cầu mua dương.
- Không nhận null vì dùng int; không dùng DB/HTTP, không ném exception cho input sai trong bài này.
- Không so sánh thông qua phép trừ; không tự tích hợp vào production.

### 6.2. Phần bạn tự làm

AI đã tạo [QuantityExercise.java](./day01/QuantityExercise.java) theo yêu cầu của bạn, không khai báo package để chạy đơn giản. Bạn chỉ thay dòng ném UnsupportedOperationException trong classifyQuantity bằng phần triển khai của mình; main và check là bộ kiểm tra AI cung cấp, không tính là phần bạn tự viết:

```java
public class QuantityExercise {
    static String classifyQuantity(int requested, int available) {
        // TODO: bạn viết thân hàm
    }
    public static void main(String[] args) {
        // Gọi cùng hàm với các ca bên dưới và in kết quả.
    }
}
```

Chỉ thân hàm là bài nghiệp vụ chính; main là chỗ kiểm chứng cùng bài. Thời lượng 45–60 phút. Không cần viết controller, repository, enum hay bộ CRUD khác.

### 6.3. Ca kiểm tra

| requested | available | Kết quả |
| ---: | ---: | --- |
| 2 | 5 | ACCEPTED |
| 0 | 5 | INVALID |
| -1 | 5 | INVALID |
| 1 | -1 | INVALID |
| 6 | 5 | INSUFFICIENT |
| 5 | 5 | ACCEPTED |
| 1 | 0 | INSUFFICIENT |
| 2147483647 | 2147483647 | ACCEPTED |
| -2147483648 | 1 | INVALID |

### 6.4. Gợi ý tăng dần

1. Viết ra ba nhóm kết quả bằng lời trước khi code.
2. Xử lý input sai trước; sau đó mới xét đủ hàng hay thiếu hàng.
3. Dùng so sánh trực tiếp và return sớm; nhánh cuối chỉ chứa trường hợp còn lại. Không cần vòng lặp trong hàm.

### 6.5. Chạy và nộp

Từ thư mục gốc project, sau khi tự tạo file, với JDK 21 đã có:

```powershell
java -version
java learning/day01/QuantityExercise.java
```

Đây là chạy source Java trực tiếp; không cần Maven, Docker hoặc MySQL. Chưa chạy các lệnh này trong bước chuẩn bị. Nếu thiếu Java hãy gửi lỗi, không tự sửa môi trường Windows.

Nộp đường dẫn file, output các ca thử và câu trả lời mục 5. Nêu vì sao thứ tự kiểm tra quan trọng và vì sao không dùng phép trừ.

## 7. AI làm tiếp sau khi bài đạt

- [ ] Review hàm và bằng chứng hiểu, giải thích mọi sửa đổi.
- [ ] Trace request sản phẩm theo code thật, phân biệt đọc code với kiểm chứng HTTP.
- [ ] Rà decrementQuantity/incrementQuantity và nơi nhận quantity tương ứng; chỉ chuẩn hóa guard cần thiết theo hợp đồng hiện hành.
- [ ] Giữ luật stock=0 hợp lệ; không đem luật số lượng mua dương áp vào tồn kho. Nếu gặp luật mới hoặc overflow khi cộng tồn, giải thích riêng trước khi coi là phần tương đương.
- [ ] Kiểm chứng phù hợp hoặc xác nhận không cần sửa. Chưa thực hiện các mục trên khi chuẩn bị; không làm trước ngày 2, không commit/push/deploy.

## 8. Tiêu chí hoàn thành

- [ ] Tự giải thích primitive/reference, pass-by-value, if/return, scope và overflow.
- [ ] Hàm trả đúng toàn bộ ca thử, không sửa input và không so sánh bằng phép trừ.
- [ ] Đọc được ba lớp của luồng API và phân biệt Java test/build/startup/HTTP.
- [ ] Hiểu phần AI sửa nếu có; phần tương tự cần thiết đã xong hoặc xác nhận không cần.
- [ ] Kiểm tra cần thiết có bằng chứng; blocker bắt buộc đã giải quyết.

Chưa tick ngày 01 trong plan. Bài Core đạt không tự đồng nghĩa tích hợp DB/HTTP đạt.

## 9. Nhật ký người học

- File bài tự làm:
- Cách nghĩ và lý do:
- Output:
- Trả lời mục 5:
- Điều còn vướng:
- Việc học bù:
- Commit/push do tôi làm hoặc yêu cầu:

## 10. Review và mở rộng

### Bằng chứng đã xem

Đã đọc plan, template, controller, service và repository khi chuẩn bị. Chưa có bài nộp hoặc output người học.

### Nhận xét bài và lý thuyết

Review ngày 2026-12-23: người học đã tự triển khai classifyQuantity bằng guard input sai, so sánh trực tiếp requested > available rồi trả ACCEPTED. Đúng hợp đồng, không sửa input, không dùng phép trừ; không cần sửa bài Java.

Đã chạy `java learning/day01/QuantityExercise.java`, exit code 0, output `All 9 cases passed.` Bao gồm stock=0, mua bằng tồn và hai cực trị int trong bộ ca đã giao.

Lý thuyết trong chat: hiểu primitive và overflow; ban đầu nhầm gán lại tham chiếu với sửa object, sau giải thích đã dự đoán đúng ví dụ hai mảng là 7 và 12. Câu hỏi về build/HTML 200 chưa đủ ý; AI đã giải thích cần bằng chứng endpoint và DB. Còn chờ giải thích bằng lời người học về ưu tiên guard input sai và bằng chứng backend hoạt động. Chưa đánh dấu toàn bộ lý thuyết đạt.

### AI đã thay đổi gì

Ban đầu chỉ tạo tài liệu ngày 01. Sau đó theo yêu cầu người học, tạo scaffold QuantityExercise.java với thân hàm chưa triển khai và 9 ca kiểm tra. Chưa sửa Java production hoặc triển khai guard. Scaffold chưa chạy; chạy lúc này sẽ dừng ở UnsupportedOperationException có chủ ý.

### Kết quả kiểm chứng và kết luận

- Bài code Core: đạt 9/9 ca đã giao. Người học đã giải thích tồn -1 không hợp lý và cần kiểm tra dữ liệu trả về; AI cụ thể hóa bằng chứng endpoint/DB. Hai ý củng cố đã được trao đổi.
- Tích hợp backend: chưa kiểm chứng, không cần để bắt đầu bài Java thuần.
- Cả ngày: chưa hoàn thành. Checkbox plan giữ nguyên.
- Việc tiếp theo: đọc mục 3.1 và trả lời câu 1 trước; sau đó tiếp tục theo thứ tự.

### Tích hợp sau review — 2026-12-23

- Phần người học: classifyQuantity giữ nguyên, không chép lớp bài tập vào production.
- Phần AI: ProductServiceImpl.save và cả hai update kiểm tra quantity không null/âm trước khi ghi hoặc sửa entity; stock=0 vẫn được chấp nhận. DTO không có quantity nay bị từ chối thay vì ghi null — đây là thay đổi validation chủ ý, không phải cập nhật từng phần PATCH.
- decrementQuantity kiểm tra amount dương trước truy vấn, rồi kiểm tra tồn hợp lệ trước so sánh thiếu hàng; giữ nguyên luật mua bằng tồn được phép và thiếu hàng ném IllegalArgumentException.
- incrementQuantity dùng cùng guard amount/stock. Luật bổ sung: tổng tồn không vượt Integer.MAX_VALUE. Ép sang long trước cộng, kiểm tra giới hạn rồi mới ép về int, không thay đổi entity nếu bị từ chối.
- Hai helper validateAmount/validateStock tránh lặp; khác nhau vì amount phải >0 còn stock được bằng 0. Không thay schema, controller hay cơ chế đồng thời/transaction.
- Trace áp dụng: PATCH /api/products/{id}/decrement → ProductController.decrementQuantity → ProductServiceImpl.decrementQuantity → repository.findById → guard → setQuantity → repository.save. Luồng đọc GET được mô tả ở mục 4; chưa gọi HTTP thật.
- Thêm ProductQuantityTest: 7 test kiểm tra mua hết tồn, thiếu hàng không ghi, amount null/0/âm, tồn null/âm, tăng từ 0, overflow không ghi và input DTO sai ở cả ba đường ghi.
- Kiểm chứng: `mvn -o -pl product-service -am test -DskipTests=false` chạy ngoài sandbox sau lỗi cache trong sandbox; BUILD SUCCESS, product-service 7 tests và common-core 7 tests, failures/errors/skipped đều 0. Unit test dùng repository mock, không chứng minh DB hoặc HTTP hoạt động. `git diff --check` không báo lỗi whitespace.
- Chưa chạy API/DB thật. Chưa tick cả ngày: người học cần đọc và hiểu diff AI; kiểm chứng runtime không được suy từ unit test. Chưa làm ngày 2, commit/push/deploy.
