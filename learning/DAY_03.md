# Ngày 03 — Interface và đa hình → Spring dependency injection

## 1. Thông tin và mục tiêu

- Theo [plan](../JAVA_BACKEND_20_DAYS.md); trạng thái: **Đã chuẩn bị**, chưa hoàn thành.
- Đầu vào: đã thực hành method, constructor, private/final và validation ở hai ngày trước. Build/unit test hai service đã pass; không suy thành DB/HTTP hoạt động hoặc tự tick ngày trước.
- Mục tiêu: phân biệt interface/implementation/abstract class; overload/override; trace dynamic dispatch; hiểu constructor injection và fake dependency.
- Đúng một bài: triển khai FixedDiscountPolicy. Không thêm framework strategy, không viết nhiều kiểu khuyến mãi, không sửa production khi chuẩn bị.
- Khung 360 phút: lý thuyết 90, đọc code 30, bài chính 60, review 30, AI giải thích/hoàn thiện 60, kiểm chứng 45, ôn 30, nhật ký 15. Có thể chia buổi.

## 2. Bản đồ khái niệm

Interface nói caller có thể yêu cầu việc gì; implementation thực hiện việc đó. Caller giữ dependency qua interface và nhận implementation qua constructor. Đây là Java thuần; khi dùng Spring, container quản lý object gọi là bean và cung cấp dependency. Interface không tự tạo object hay tự chọn implementation.

## 3. Lý thuyết Java Core

### 3.1. Interface, implementation và hợp đồng

Interface là kiểu mô tả khả năng; class implements cung cấp hành vi. Hợp đồng gồm chữ ký và ý nghĩa input/output/lỗi, không chỉ tên method. Dùng interface khi muốn tách caller khỏi cách thực hiện; không bắt buộc thêm interface cho mọi class.

```java
interface Greeting { String say(String name); }
class FriendlyGreeting implements Greeting {
    @Override
    public String say(String name) { return "Hi " + name; }
}
Greeting greeting = new FriendlyGreeting();
System.out.println(greeting.say("An")); // Hi An
```

Trace: new tạo FriendlyGreeting; biến có kiểu Greeting giữ tham chiếu đến nó; lời gọi chạy implementation say. Không thể `new Greeting()` nếu không có implementation (anonymous implementation là chủ đề khác). Method interface này public; implementation không được giảm quyền truy cập. @Override giúp compiler kiểm tra bạn thực sự override, không phải cơ chế tự viết logic.

Trong project, [ProductService](../product-service/src/main/java/com/ecommerce/productservice/service/ProductService.java) là interface; [ProductServiceImpl](../product-service/src/main/java/com/ecommerce/productservice/service/impl/ProductServiceImpl.java) implements nó. Giữ chữ ký mà thay luật quantity tùy tiện vẫn có thể vi phạm hợp đồng dù compile được.

### 3.2. Abstract class và composition

Abstract class không tạo instance trực tiếp; có thể giữ state, constructor, method đã triển khai và abstract method. Class chỉ extends một class nhưng implements nhiều interface. Interface có thể có default/static method, nhưng không giữ mutable instance state như class.

```java
abstract class NamedPrinter {
    protected final String prefix;
    NamedPrinter(String prefix) { this.prefix = prefix; }
    abstract String print(String text);
}
class PlainPrinter extends NamedPrinter {
    PlainPrinter() { super("Note: "); }
    @Override String print(String text) { return prefix + text; }
}
System.out.println(new PlainPrinter().print("Hello")); // Note: Hello
```

Trace: constructor con gọi super gán prefix rồi print dùng state chung. Không thể new NamedPrinter trực tiếp. Chọn abstract class khi thật sự cần nền tảng chung và quan hệ kế thừa hợp lý; bài hôm nay không cần nó. Composition là giữ một dependency trong field: controller có ProductService, không phải controller là ProductService. Đừng thêm lớp cha chỉ để luyện cú pháp.

### 3.3. Overload, override và dynamic dispatch

Overload: cùng tên nhưng khác danh sách tham số, compiler chọn theo kiểu khai báo tại vị trí gọi. Chỉ đổi kiểu trả về không tạo overload hợp lệ. Override: class con/implementation cung cấp hành vi cho instance method cùng chữ ký; runtime chọn theo object thật, gọi là dynamic dispatch.

```java
class Parent {
    String describe(Object value) { return "object"; }
    String describe(String value) { return "string"; }
    String kind() { return "parent"; }
}
class Child extends Parent {
    @Override String kind() { return "child"; }
}
Parent p = new Child();
Object text = "hello";
System.out.println(p.describe(text)); // object
System.out.println(p.kind());         // child
```

Trace: text khai báo Object nên compiler chọn describe(Object), dù object là String. kind() đã được chọn chữ ký rồi runtime chạy Child.kind. Static method không dynamic dispatch như instance method. Trong ProductService, hai update có tham số khác nhau là overload; ProductServiceImpl triển khai chúng là override. Đừng nhầm hai bước chọn method này.

### 3.4. Constructor injection, Spring bean và fake

Dependency là object một class cần để làm việc. Injection nghĩa là truyền dependency từ bên ngoài, thay vì class tự new implementation cố định. Constructor làm dependency bắt buộc rõ ràng, dễ thay bằng fake (implementation giả đơn giản) khi test.

```java
interface ClockText { String now(); }
class Banner {
    private final ClockText clock;
    Banner(ClockText clock) { this.clock = clock; }
    String show() { return "Time " + clock.now(); }
}
ClockText fake = new ClockText() {
    public String now() { return "08:00"; }
};
System.out.println(new Banner(fake).show()); // Time 08:00
```

Trace: Banner nhận fake qua constructor; show gọi interface, implementation giả trả giờ cố định. Không cần đồng hồ thật hay Spring. Fake không chứng minh tích hợp hạ tầng thật hoạt động.

Trong [ProductController](../product-service/src/main/java/com/ecommerce/productservice/controller/ProductController.java), field final ProductService cùng @RequiredArgsConstructor tạo constructor qua Lombok lúc compile. Spring nhận diện bean controller/service rồi cung cấp dependency. `new Banner(fake)` là Java tự tạo, không được Spring tự quản lý chỉ vì có annotation. Nếu có nhiều bean cùng interface, cần lựa chọn rõ như @Qualifier/@Primary; bài này chỉ một implementation nên chưa thêm cấu hình đó. Không có interface nào tự động mang nghĩa “mock được DB thành công”.

## 4. Áp dụng backend

Trace đọc code: HTTP → ProductController → ProductService (kiểu dependency) → ProductServiceImpl (implementation bean) → ProductRepository. Constructor injection cho phép unit test tự new service với repository mock; kiểm HTTP, wiring Spring và DB là các lớp bằng chứng khác.

DiscountPolicy hôm nay là hợp đồng Java thuần, chưa gắn promotion-service. Không thêm bean/caller production nếu không có nhu cầu thật; không giả định logic giảm tiền nguyên long tương đương giá Double/decimal hiện có.

## 5. Kiểm tra hiểu nhanh

1. ProductService là interface thì object xử lý thực tế nằm ở đâu? Interface có tự tạo instance không?
2. Vì sao ví dụ describe(text) in object nhưng kind() in child?
3. Hai update trong ProductService là overload hay override? Còn implementation trong ProductServiceImpl?
4. Tại sao truyền repository giả vào constructor test được service mà chưa cần DB? Điều gì vẫn chưa được chứng minh?
5. Nếu thêm implementation thứ hai cho cùng interface, Java new và Spring chọn bean khác nhau thế nào?

## 6. Đúng một bài code chính

### Hợp đồng

- Interface DiscountPolicy có `long apply(long subtotalVnd)`: trả tiền còn phải trả sau giảm, không phải số tiền giảm.
- FixedDiscountPolicy nhận `long discountVnd` qua constructor, phải >=0; giữ private final, không setter.
- subtotalVnd phải >=0; input âm ném IllegalArgumentException.
- Giảm cố định nhưng không vượt tổng: kết quả trong [0, subtotalVnd]. Tổng 100000, giảm 20000 → 80000; tổng 10000, giảm 20000 → 0.
- Không sửa input/state; dùng long VND nguyên. Không phần trăm, DB, HTTP, Spring, enum hoặc thuật toán mới.

### Phần bạn làm

Đã tạo [DiscountExercise.java](./day03/DiscountExercise.java). Interface và caller/test do AI cung cấp. Bạn chỉ triển khai field, constructor và apply trong FixedDiscountPolicy; không đổi interface/main/check. Dừng ở một implementation, 45–60 phút.

### Ca kiểm tra

| Tổng | Giảm | Tiền còn lại |
| ---: | ---: | ---: |
| 100000 | 20000 | 80000 |
| 20000 | 20000 | 0 |
| 10000 | 20000 | 0 |
| 0 | 20000 | 0 |
| 100000 | 0 | 100000 |
| Long.MAX_VALUE | 1 | Long.MAX_VALUE - 1 |

Giảm -1: constructor ném IllegalArgumentException. Tổng -1: apply ném IllegalArgumentException, kể cả giảm=0. Gọi lại cùng object với tổng khác không được đổi mức giảm. Caller phải khai báo biến DiscountPolicy để quan sát dispatch.

### Gợi ý tăng dần

1. Tách luật lúc tạo policy khỏi luật mỗi lần áp dụng.
2. Kiểm số âm trước; nghĩ tình huống giảm lớn hơn tổng để không trả tiền âm.
3. Chỉ trừ khi đã xác định mức giảm không vượt tổng; không cộng các số tiền rồi mới kiểm overflow. Method triển khai interface phải public, dùng @Override.

### Chạy và nộp

Từ gốc project với JDK 21:

```powershell
java learning/day03/DiscountExercise.java
```

Hiện scaffold cố ý ném UnsupportedOperationException cho đến khi bạn làm TODO. Không cần Maven/Docker/MySQL. Nộp file, output và câu trả lời mục 5; giải thích implementation nào chạy khi biến khai báo DiscountPolicy. Chưa chạy bài trong bước chuẩn bị.

## 7. AI làm tiếp sau khi bài đạt

- [ ] Review implementation và lý thuyết, giải thích diff nếu sửa.
- [ ] Đọc caller/DI hiện có trong phạm vi tương ứng; chỉ thêm implementation/caller nếu có nhu cầu và hợp đồng tương đương thật.
- [ ] Nếu DI hiện tại đã đúng và bài giảm tiền chưa có caller production tương đương, xác nhận không cần thêm lớp/bean chỉ để dùng bài tập.
- [ ] Test thay dependency phù hợp nếu có thay đổi; không xây framework khuyến mãi, đổi tiền tệ/schema hoặc tự làm các chiến lược khác.

Không thực hiện phần này lúc chuẩn bị; không làm ngày 4, commit/push/deploy.

## 8. Tiêu chí hoàn thành

- [ ] Phân biệt interface/abstract class, overload/override và trace dispatch.
- [ ] Một implementation đúng hợp đồng, immutable mức giảm; ca thường/biên/lỗi đều đúng.
- [ ] Giải thích constructor injection, fake và giới hạn bằng chứng unit test.
- [ ] Hiểu diff AI; phần tương tự cần thiết hoàn tất hoặc xác nhận không cần.
- [ ] Có kết quả kiểm chứng, không còn blocker bắt buộc; chưa tự tick plan.

## 9. Nhật ký người học

- File bài làm:
- Cách nghĩ:
- Output:
- Trả lời lý thuyết:
- Điều còn vướng/học bù:
- Commit/push do tôi làm hoặc yêu cầu:

## 10. Review và mở rộng

- Đã đối chiếu mục ngày 3 trong plan và ProductService/interface; constructor injection controller/service dựa trên code đã đọc ở các ngày trước.
- Bài nộp: chưa có. Lý thuyết: chưa đánh giá.
- AI: chỉ tạo bài học, interface/caller/test và TODO implementation; không sửa production.
- Kết quả chạy: chưa chạy scaffold; Core/tích hợp chưa kiểm chứng, cả ngày chưa hoàn thành. Checkbox giữ nguyên.

### Review bài nộp — 2026-12-28

- Đã đọc DiscountExercise.java và chạy `java learning/day03/DiscountExercise.java`: exit 0, `All 11 checks passed.`
- Người học tự viết private final discountVnd, constructor từ chối giảm âm và apply public có @Override, từ chối tổng âm rồi trả Math.max(0, subtotalVnd - discountVnd). Caller gọi qua DiscountPolicy. Đúng hợp đồng, không sửa state.
- Phép trừ ở đây an toàn: sau validation, hai toán hạng thuộc [0, Long.MAX_VALUE], hiệu thuộc [-Long.MAX_VALUE, Long.MAX_VALUE], không overflow. Không cần đổi thành cách gợi ý so sánh trước trừ chỉ để khớp mẫu.
- Constructor hiện gán field trước kiểm tra. Không phải lỗi kết quả trong class này: constructor ném exception không trả object cho caller và this không thoát ra ngoài. Có thể chuyển validation lên trước gán cho nhất quán với thói quen ngày 2; AI chưa sửa bài người học.
- Các comment TODO đã triển khai còn lại chỉ là vệ sinh code, không ảnh hưởng kết quả.
- Bài code: đạt bộ ca đã giao. Lý thuyết ngày 3: chưa nhận câu trả lời; cần kiểm tra dispatch, overload/override và constructor injection trước khi xác nhận cả ngày đạt hoặc làm phần tương tự production. Chưa sửa production, chưa tick plan.

### Áp dụng sau review — 2026-12-28

- Người học trả lời apply là override và implementation cung cấp thân hàm; hiểu test có thể không cần DB. AI làm rõ dynamic dispatch dựa vào object thật và mock/fake thay hành vi dependency, không chỉ dữ liệu. Ghi nhận câu trả lời thực tế, không giả định đã trả lời các câu khác.
- Đã xem README repo nền https://github.com/hoangtien2k3/ecommerce-microservices: upstream hiện dùng PostgreSQL/Keycloak/APISIX. Không chuyển stack local MySQL/JWT. Không đọc được các file PromotionService/ProductService remote qua công cụ web, nên đây không phải đối chiếu diff từng dòng upstream; quyết định triển khai dựa trên source local đã đọc.
- Catalog product-service đã có ProductService interface + ProductServiceImpl + constructor injection; không thêm lớp thay thế ở đó.
- promotion-service có PromotionService phụ thuộc trực tiếp vào concrete ProductService (HTTP adapter). Thêm ProductCatalogGateway interface gồm ba operation getProductByIds/getCategoryByIds/getBrandByIds đúng API hiện hữu. ProductService implements interface và giữ nguyên bean, URL, JWT, retry/circuit breaker và thân method; PromotionService nhận interface qua constructor do Lombok sinh.
- Liên hệ bài tập: DiscountPolicy ↔ ProductCatalogGateway; FixedDiscountPolicy ↔ ProductService; caller dùng interface ↔ PromotionService. Object thật quyết định implementation được gọi. Đây là áp dụng interface/DI, không phải tích hợp thuật toán giảm tiền.
- Chưa nối FixedDiscountPolicy vào checkout: code promotion hiện quản lý/hiển thị khuyến mãi, chưa có caller tính tiền cùng hợp đồng apply(long). Không tạo policy production không ai gọi, không thay giá, schema hay logic thanh toán.
- Thêm PromotionCatalogInjectionTest: fake catalog Java thuần kiểm routing ID và output của cả PRODUCT/CATEGORY/BRAND; Spring context tối thiểu kiểm bean HTTP hiện có inject được qua interface. Repository mock, không HTTP/DB thật. Context tối thiểu không xác minh proxy transaction/resilience hoặc auth runtime.
- Kiểm chứng: `mvn -o -pl promotion-service -am verify -DskipTests=false` BUILD SUCCESS, promotion-service 2 tests / common-core 7 / common-spring 3, không fail/error/skip; đóng gói Spring Boot JAR thành công. `git diff --check -- promotion-service` không báo lỗi whitespace. Chưa thử HTTP/DB thật.
- Bài người học giữ nguyên. Chưa commit/push/deploy hoặc làm ngày 4; chưa tick ngày chỉ vì thêm interface, còn cần hiểu diff mới.

### Đối chiếu source repo mẫu qua GitHub connector — 2026-12-28

Đã khắc phục giới hạn đọc source remote ở lần trước: dùng GitHub fetch_file đọc trực tiếp bốn file ở nhánh mặc định của hoangtien2k3/ecommerce-microservices, không chỉ README.

- PromotionService upstream blob `2c432e3639f5578c0bb047af7885552cd4d89dcc`, ProductService của promotion upstream blob `1aa1bdcd7ec695ed60034163ce81bffb4f3b5c1e`: trùng chính xác blob HEAD local trước các sửa đổi đang có. Upstream vẫn inject concrete ProductService, chưa có ProductCatalogGateway. Không có cập nhật mới cần chép về trong hai file này; giữ cải tiến DI local cùng các test đã pass.
- ProductService interface của product-service upstream blob `0dd2139682e6512c99e2db3613adf5de26b5376a`: dùng package dto viết thường, tham số final, chỉ CRUD; không có increment/decrement. ProductServiceImpl upstream blob `003064f75f761d1e3a525e7eade63b75543224f3`: constructor injection đã tương tự local nhưng không có guard quantity và tăng/giảm tồn local.
- Không chép interface/implementation upstream đè lên local: sẽ mất operation tồn kho đang có caller và các guard ngày 1. final trên tham số không tạo thêm bảo đảm nghiệp vụ; đổi Dto thành dto là migration package riêng, không cần cho ngày 3.
- Kết luận phạm vi bốn file ngày 3: chưa cần sửa production thêm từ upstream. Chỉ cập nhật bằng chứng so sánh; không chạy lại build/test vì không có thay đổi source sau lần verify thành công. Đây không phải review toàn bộ repository.

### Rà soát tổng hợp ngày 1–3 — 2026-12-28

Sau yêu cầu mở rộng phạm vi, đã đọc thêm OrderServiceImpl và CartMappingHelper của repo mẫu qua GitHub connector (blob lần lượt `28549a5c8cc29903af97e7e7ad942aa53600683f` và `5addb937f3093f6e89ca6d944f10aae12fc612f2`). Repo mẫu còn cập nhật qua modelMapper không khóa ID và mapping cart chưa có guard collection null/trường dòng đơn như local. Giữ các sửa local, không chép đè upstream.

Các thay đổi bổ sung dựa trên validation/invariant/method và DI đã học:

1. ProductServiceImpl: validateProduct chặn DTO null trước đọc quantity ở save và cả hai update. Gọi service trực tiếp nay nhận IllegalArgumentException thay vì NPE; giữ stock=0 hợp lệ.
2. OrderServiceImpl: bỏ guard quantity lặp trong save; update theo ID chặn body null và khôi phục orderId của entity đã tải sau mapper, tránh body đổi đích lưu. Không thay ownership, giá hay tồn kho khi sửa đơn. Regression test kiểm input quantity sai không sửa entity/không save, body ID=99 với URL ID=1 vẫn trả/lưu ID=1.
3. PromotionService: dùng chung validatePromotionDates cho create/update trước truy vấn hoặc sửa entity. Từ chối ngày null và end trước start; ngày bằng nhau vẫn hợp lệ theo luật cũ. Đây là kiểm tra nghiệp vụ ở service, không dựa riêng @Valid controller. Test kiểm không truy cập repository khi input sai, object cũ không đổi, và ngày bằng nhau vẫn cập nhật được.
4. Giữ ProductCatalogGateway và implementation HTTP ở lần trước; test fake và Spring wiring vẫn pass. Không nối policy bài tập vào checkout không tương đương hợp đồng.

Kiểm chứng sau sửa:

- Bài Java người học không sửa: ngày 1 9/9, ngày 2 16/16, ngày 3 11/11 pass.
- `mvn -o -pl product-service,order-service,promotion-service -am verify -DskipTests=false`: BUILD SUCCESS; product-service 8, order-service 5, promotion-service 4 tests; common-core 7/common-spring 3; failures/errors/skipped đều 0. Ba service đóng gói JAR thành công.
- `git diff --check -- product-service/src order-service/src promotion-service/src` không báo lỗi whitespace. Không kiểm HTTP/DB thật hoặc proxy resilience đầy đủ.
- Giới hạn: không coi đây là audit toàn repo. Giá phía server, đồng bộ tồn khi sửa đơn, lifecycle cancel và cascade order trong cart cần phạm vi nghiệp vụ riêng; chưa sửa hoặc tuyên bố an toàn những phần đó. Không đổi stack/schema, không commit/push/deploy. Chưa tự đánh dấu hiểu diff mới thay người học.
