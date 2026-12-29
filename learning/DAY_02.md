# Ngày 02 — Encapsulation và constructor → validation nghiệp vụ

> Rà soát bổ sung 2026-12-28: giữ ID URL khi cập nhật đơn sau mapper; kiểm ngày khuyến mãi trước thay đổi entity. Order-service 5 và promotion-service 4 tests pass. Xem [tổng hợp ngày 1–3](./DAY_03.md) ở cuối tài liệu để đọc diff và kết quả verify mới nhất.

> Kiểm chứng lại 2026-12-24: `java learning/day02/CartLine.java` đạt 16/16 kiểm tra, exit 0. `mvn -o -pl product-service,order-service -am verify -DskipTests=false` BUILD SUCCESS; product-service 7 tests, order-service 4 tests, common-core 7 và common-spring 3 tests đều không fail/error/skip; hai service đóng gói Spring Boot JAR thành công. Đây là build/unit test, chưa khởi động service hoặc kiểm HTTP/DB thật.

## 1. Thông tin và mục tiêu

- Theo [plan 20 ngày](../JAVA_BACKEND_20_DAYS.md). Trạng thái: **Đã chuẩn bị**, chưa hoàn thành.
- Đầu vào: ngày 1 đã đạt bài Java và trao đổi lý thuyết; test guard production đã pass. Ngày 1 chưa tick vì còn xác nhận hiểu diff; không coi chuyển ngày là tự hoàn thành ngày trước.
- Mục tiêu: phân biệt class/object, this, constructor, private/public, static/instance, final; bảo vệ invariant bằng constructor và method; phân biệt DTO/entity và validation HTTP/nghiệp vụ.
- Đúng một bài: CartLine Java thuần. Không viết lại cart production, đổi schema hay học BigDecimal/JPA chuyên sâu.
- Thời gian theo plan: lý thuyết 90 phút; đọc code 30; bài chính 60; review 30; AI giải thích/hoàn thiện 60; kiểm chứng 45; ôn 30; nhật ký 15. Có thể chia buổi.

## 2. Bản đồ khái niệm

Class mô tả dữ liệu và hành vi; object là một instance cụ thể. Constructor tạo trạng thái đầu tiên hợp lệ; method kiểm soát thay đổi sau đó. Encapsulation là giữ dữ liệu cùng hành vi và kiểm soát truy cập để luật luôn đúng, không chỉ đặt field private. Các cơ chế này là Java thuần, không cần Spring hay DB.

## 3. Lý thuyết Java Core

### 3.1. Class, object, constructor và this

Class là bản mô tả; mỗi lần new tạo object riêng. Constructor cùng tên class, không có kiểu trả về, chạy khi tạo object. this chỉ object đang nhận lời gọi, cần khi tên tham số trùng tên field.

```java
class Badge {
    private final String label;
    Badge(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Label required");
        }
        this.label = label;
    }
    String getLabel() { return label; }
}
// Trong main:
Badge a = new Badge("Gold");
Badge b = new Badge("Silver");
System.out.println(a.getLabel()); // Gold
System.out.println(b.getLabel()); // Silver
```

Trace: constructor kiểm tra trước rồi gán field của từng object; a và b khác nhau. `label = label` chỉ gán tham số cho chính nó, không gán field. `void Badge(...)` là method chứ không phải constructor. Không thêm constructor rỗng nếu nó cho phép tạo object trái luật. Trong project, Lombok @NoArgsConstructor/@AllArgsConstructor sinh constructor lúc compile; không tự thêm validation nghiệp vụ.

### 3.2. private/public, invariant và cập nhật an toàn

public cho phép code bên ngoài truy cập; private giới hạn trong class. Invariant là điều kiện phải đúng sau khi tạo và sau mỗi thao tác công khai thành công. Để bảo vệ luật, bên ngoài yêu cầu thay đổi qua method có kiểm tra thay vì gán field trực tiếp.

Ví dụ khác bài chính: phòng có giới hạn số người.

```java
class Room {
    private int capacity = 10;
    private int occupants = 2;
    void configure(int capacity, int occupants) {
        if (capacity < 1 || occupants < 0 || occupants > capacity) {
            throw new IllegalArgumentException("Invalid room");
        }
        this.capacity = capacity;
        this.occupants = occupants;
    }
}
```

Gọi configure(3, 4) ném exception; trạng thái vẫn là 10 và 2. Trace: tất cả điều kiện được kiểm trước mọi phép gán. Nếu gán capacity=3 trước rồi mới kiểm occupants, thao tác thất bại vẫn để object bị thay đổi một phần. Đây là bảo toàn trạng thái khi validation thất bại, không phải transaction DB hay bảo đảm thread-safe.

Getter chỉ đọc; setter là method đổi dữ liệu. Getter/setter tự sinh không tự bảo vệ invariant: setter nhận mọi số âm vẫn sai dù field private. Dùng method theo ý nghĩa nghiệp vụ thay vì mở tất cả setter. Trong project, @Data trên Cart/Order sinh setter; service vẫn phải bảo vệ luật.

### 3.3. static/instance và final

Field instance thuộc từng object; static thuộc class và dùng chung. final field chỉ được gán một lần, không có nghĩa object được trỏ tới không thể thay đổi.

```java
class Counter {
    static int total;
    int own;
    void hit() { own++; total++; }
}
Counter a = new Counter();
Counter b = new Counter();
a.hit(); a.hit(); b.hit();
System.out.println(a.own);         // 2
System.out.println(b.own);         // 1
System.out.println(Counter.total); // 3
```

Trace: own của a và b độc lập, total được tăng chung cả ba lần. Nếu quantity của mỗi dòng giỏ là static, đổi dòng này sẽ ảnh hưởng dòng khác — sai mô hình.

```java
final int[] numbers = {1};
numbers[0] = 9; // hợp lệ: sửa object
// numbers = new int[]{2}; // không compile: gán lại final reference
System.out.println(numbers[0]); // 9
```

final class cấm kế thừa, không tự làm field bất biến. Product/Cart trong repo là final class nhưng vẫn có setter. Trong bài, final cho productId và unitPriceVnd thể hiện không được gán lại sau tạo; quantity là instance field có thể đổi qua method.

### 3.4. Composition

Composition là một object chứa/sử dụng object khác: quan hệ “có một”, không phải “là một”. Giúp mô hình trách nhiệm rõ mà không lạm dụng kế thừa.

```java
class Address {
    final String city;
    Address(String city) { this.city = city; }
}
class Customer {
    final Address address;
    Customer(Address address) { this.address = address; }
}
Customer c = new Customer(new Address("Hue"));
System.out.println(c.address.city); // Hue
```

Trace: Customer giữ tham chiếu đến Address; không sao chép Address. Phản ví dụ: Customer extends Address sai ý nghĩa “khách hàng là địa chỉ”. Ví dụ rút gọn chưa validation null; không coi là model production hoàn chỉnh. Cart chứa Set<Order> trong project; quan hệ Java này không tự giải thích đầy đủ lifecycle/cascade của JPA.

## 4. Áp dụng backend và trách nhiệm

Đọc code hiện có, không mặc định các lớp đã sai:

- [CartController](../order-service/src/main/java/com/ecommerce/orderservice/controller/CartController.java): nhận request, có @Valid. Bean Validation chỉ kiểm các constraint được khai báo khi cơ chế validation được kích hoạt, không tự biết mọi luật nghiệp vụ.
- [CartServiceImpl](../order-service/src/main/java/com/ecommerce/orderservice/service/impl/CartServiceImpl.java): save/update kiểm ownership rồi mapping và repository.save. Luật service vẫn cần đúng khi gọi ngoài HTTP; @Valid ở controller không tự chạy khi gọi trực tiếp service.
- [CartMappingHelper](../order-service/src/main/java/com/ecommerce/orderservice/helper/CartMappingHelper.java): chuyển CartDto ↔ Cart; mapping không mặc nhiên validation.
- [Cart](../order-service/src/main/java/com/ecommerce/orderservice/entity/Cart.java): cartId, userId, Set<Order>; [Order](../order-service/src/main/java/com/ecommerce/orderservice/entity/Order.java) hiện giữ productId/quantity. Không có CartLine production tương đương cần tạo thêm.

DTO là cấu trúc trao đổi dữ liệu; entity ánh xạ dữ liệu lưu trữ. Object bài tập là model học Java thuần, không gắn @Entity. Giá client gửi không được mặc định là giá tin cậy: production cần lấy/xác nhận giá phía server. Bài hôm nay nhận unitPriceVnd từ caller giả lập đáng tin cậy để luyện invariant; không mở API cho client đổi giá.

## 5. Kiểm tra hiểu nhanh

1. Vì sao private field cộng setter không kiểm tra vẫn chưa bảo vệ dữ liệu?
2. Trong ví dụ Room, gán một field trước khi kiểm toàn bộ input gây vấn đề gì?
3. Vì sao quantity không được static? final reference có làm mảng bất biến không?
4. Vì sao gọi service trực tiếp không được dựa hoàn toàn vào @Valid ở controller?
5. Trong CartLine, người dùng có thể yêu cầu đổi field nào? Ai phải quyết định giá thực tế?

Chưa có câu trả lời của người học; không yêu cầu thêm bài code thứ hai.

## 6. Đúng một bài code chính: CartLine

### 6.1. Hợp đồng input/output/invariant

Tự viết một lớp mô tả một dòng giỏ hàng:

- productId: Integer bắt buộc khác null và >0, cố định sau tạo.
- unitPriceVnd: long >=0, cố định sau tạo; dùng VND nguyên, giá 0 hợp lệ.
- quantity: int >0, được đổi qua changeQuantity.
- Constructor input sai ném IllegalArgumentException, không tạo được object hợp lệ để caller dùng.
- changeQuantity input sai ném IllegalArgumentException và quantity cũ giữ nguyên.
- Getter trả đúng dữ liệu; không có setter productId/giá, không có setter quantity bỏ qua validation.
- Không tính tổng tiền hôm nay, không DB, HTTP, null cho primitive hoặc sửa input bên ngoài.

### 6.2. Phần bạn làm

Đã tạo [khung CartLine.java](./day02/CartLine.java) theo yêu cầu người học. Có TODO cho field, constructor, getter và changeQuantity; main/check/expectInvalid là bộ kiểm tra do AI cung cấp, không tính là phần bạn tự viết. Từ bài sau mặc định chuẩn bị khung tương tự, không ghi đè bài đã làm. Đây là đúng một lớp, 45–60 phút, không viết thêm API/cart model production.

API cần có (chữ ký, chưa phải code compile hoàn chỉnh):

```java
public CartLine(Integer productId, long unitPriceVnd, int quantity);
public Integer getProductId();
public long getUnitPriceVnd();
public int getQuantity();
public void changeQuantity(int newQuantity);
```

Bạn tự chọn field private, final phù hợp, triển khai constructor/getter/changeQuantity. Nếu đã học Lombok, vẫn viết Java thuần ở bài này để thấy rõ cơ chế.

### 6.3. Ca kiểm tra của cùng bài

| Thao tác | Kết quả mong đợi |
| --- | --- |
| new CartLine(1, 100000L, 2) | getter trả 1, 100000, 2 |
| new CartLine(null, 100000L, 2); thử thêm productId=0 | IllegalArgumentException |
| new CartLine(1, -1L, 2) | IllegalArgumentException |
| new CartLine(1, 100000L, 0); thử thêm quantity=-1 | IllegalArgumentException |
| new CartLine(1, 0L, 1), rồi changeQuantity(3) | giá vẫn 0, quantity=3 |
| Dòng có quantity=2, gọi changeQuantity(0), bắt exception rồi đọc getter | exception; quantity vẫn 2 |
| Tạo hai dòng riêng, đổi quantity dòng thứ nhất | dòng thứ hai không đổi |

Bắt exception trong phần kiểm tra để tiếp tục đọc trạng thái và thử ca khác; không nuốt exception trong class nghiệp vụ. Test là bằng chứng cùng một bài, không phải tính năng mới.

### 6.4. Gợi ý ba mức

1. Viết invariant bằng lời, xác định field nào được đổi sau constructor.
2. Kiểm toàn bộ input trước khi gán; trong changeQuantity kiểm trước rồi mới đổi field.
3. Dùng this để phân biệt field và tham số; constructor không có kiểu trả về. Dùng final cho field cố định, không áp final cho quantity cần cập nhật.

### 6.5. Cách chạy và nộp

JDK 21, không package. Thêm main kiểm tra trong chính lớp bài tập hoặc dùng JShell; không cần Maven/Spring/Docker. Nếu chọn main, từ gốc project:

```powershell
java learning/day02/CartLine.java
```

File/main đã có; hiện chạy sẽ dừng ở UnsupportedOperationException vì TODO chưa triển khai. Sau khi làm, nộp file, output các ca thử, câu trả lời mục 5 và giải thích vì sao cập nhật thất bại không đổi quantity. Không cần sửa main/check/expectInvalid.

## 7. AI làm tiếp sau khi bài đạt

- [ ] Review một lớp của bạn, sửa lỗi nếu cần và giải thích rõ diff.
- [ ] Đối chiếu guard quantity từ ngày 1 và các đường ghi liên quan trong OrderServiceImpl/CartServiceImpl/CartMappingHelper; chỉ sửa mapping/guard tương đương thực sự thiếu, kiểm tra caller trước khi đổi hợp đồng.
- [ ] Giữ giá/ownership do server quản lý; không mặc định copy trường client gửi là đáng tin cậy.
- [ ] Không tạo CartLine entity mới, đổi Order/Cart schema hay viết lại giỏ hàng. Nếu không thiếu phần tương đương, ghi rõ không cần sửa production.
- [ ] Chạy test thích hợp khi có thay đổi, phân biệt unit test với HTTP/DB thật.

Chưa thực hiện danh sách này; không làm ngày 3, commit/push/deploy.

## 8. Tiêu chí hoàn thành

- [ ] Giải thích constructor, this, encapsulation, instance/static, final và composition.
- [ ] Một lớp đúng invariant lúc tạo và cập nhật; cập nhật sai không đổi trạng thái.
- [ ] Qua các ca kiểm tra, giải thích được kết quả và hiểu diff AI nếu có.
- [ ] Phần production tương tự cần thiết hoàn tất hoặc xác nhận không cần; kiểm chứng có bằng chứng, không còn blocker bắt buộc.
- [ ] Phân biệt DTO/entity, HTTP validation/service validation; không tick ngày chỉ vì tạo file.

## 9. Nhật ký người học

- File tự làm:
- Cách nghĩ và lý do:
- Output:
- Trả lời lý thuyết:
- Điều còn vướng/học bù:
- Commit/push do tôi làm hoặc yêu cầu:

## 10. Review và mở rộng

- Bằng chứng đã xem: mục ngày 2 trong plan; CartController, CartServiceImpl, CartMappingHelper, Cart và Order hiện tại.
- Review 2026-12-24: đã đọc bài người học trong CartLine.java. Ba field private; productId/unitPriceVnd final; quantity thuộc instance. Constructor kiểm hết input trước gán, chấp nhận giá 0; changeQuantity từ chối input sai trước gán. Getter đúng. Không cần sửa code bài làm; comment TODO cũ còn lại không ảnh hưởng hành vi.
- Đã chạy `java learning/day02/CartLine.java`: exit code 0, 16 dòng PASS và `All checks passed.` Kiểm cả trạng thái giữ nguyên sau cập nhật sai và độc lập giữa hai instance. Bộ kiểm tra là AI cung cấp; phần triển khai là người học tự viết.
- Lý thuyết: người học giải thích đúng static thuộc class và cập nhật -1 phải bị chặn, quantity cũ giữ 2. Đã được sửa hiểu nhầm String/int (lỗi kiểu khi compile khác luật nghiệp vụ), final biến khác final class và exception không tự rollback. Còn cần xác nhận lại final và validation ngoài controller bằng hai câu ngắn, không thêm bài code.
- Đọc đối chiếu production: OrderServiceImpl.save đã có guard quantity nhưng update cần rà sâu theo hợp đồng tồn kho; CartMappingHelper map Order chưa mang productId/quantity/status. Đây là phát hiện cần kiểm tra caller/test trước khi đổi, chưa sửa production hoặc kết luận đã tích hợp. Không đưa CartLine vào entity production trùng.
- AI thay đổi: tạo tài liệu và sau đó tạo scaffold CartLine cùng bộ kiểm tra theo yêu cầu; chưa viết lời giải hoặc sửa Java production.
- Kết quả chạy: bài Java thuần đạt 16 kiểm tra; chưa chạy kiểm chứng production ngày 2.
- Core: chưa kiểm chứng. Tích hợp: chưa thực hiện. Cả ngày: chưa hoàn thành; checkbox plan giữ nguyên.
- Tiếp theo: đọc mục 3.1–3.2, trả lời câu 1–2 hoặc bắt đầu lớp CartLine; không tự coi ngày trước đã hoàn thành.

### Hoàn thiện phần tương tự — 2026-12-24

- Người học đã xác nhận gọi trực tiếp service không chạy validation tại controller; phân biệt đúng final class cấm kế thừa. AI nhắc lại final reference chỉ cấm gán lại tham chiếu, không cấm sửa object.
- Giữ nguyên bài CartLine người học viết, không đưa lớp bài tập vào production.
- OrderServiceImpl: thêm validateOrderLine kiểm productId khác null/>0 và quantity khác null/>0 ở save, update DTO và dữ liệu sau merge trong update theo ID. Kiểm trước lưu; update theo ID map sang DTO tách biệt nên validation fail không sửa entity đang tải. Guard quantity cũ ở save vẫn đúng (hiện còn kiểm lặp), không thay ownership.
- CartMappingHelper: bổ sung productId, quantity và status ở cả hai chiều cho Order con; trước đó mapping bỏ mất các trường này. Không đổi schema hoặc tạo model mới.
- Chưa thay cơ chế giá: Order hiện dùng Double orderFee, không tương đương unitPriceVnd trong bài, nên không áp quy tắc final/giá VND nguyên vào entity. Chưa thay đồng bộ tồn kho khi sửa đơn, cancellation hay cascade của giỏ: đây là luật/lifecycle khác, không phải bản sao validation ngày 2.
- Thêm OrderLineValidationTest: 15 tổ hợp input sai kiểm cả save/update DTO đều bị từ chối trước repository/API. Thêm test round-trip nested order giữ productId/quantity/status trong CartMappingHelperTest. Chưa có test trực tiếp cho đường update theo ID.
- Lệnh `mvn -o -pl order-service -am test -DskipTests=false`: BUILD SUCCESS, order-service 4 tests, failures/errors/skipped=0. Unit test dùng mock, không xác nhận DB/HTTP thật. `git diff --check -- order-service` không báo lỗi whitespace.
- Phần code tự làm đạt; phần tương tự trong phạm vi validation/mapping đã triển khai và test như trên. Chưa tick cả ngày tự động: chưa có xác nhận hiểu diff mới của người học; không suy unit test thành runtime. Không commit/push/deploy, không làm ngày 3.
