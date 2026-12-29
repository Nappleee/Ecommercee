# Ngày 04 — Equality và immutability → DTO, entity và snapshot

## 1. Thông tin và mục tiêu

- Theo [kế hoạch 20 ngày](../JAVA_BACKEND_20_DAYS.md), mục ngày 04 và [mẫu bài học](./LESSON_TEMPLATE.md).
- Trạng thái: **Chờ review lý thuyết**; bài code đạt 25/25 kiểm tra ngày 2026-12-29, chưa hoàn thành cả ngày. Chuẩn bị ngày 2026-12-28; người học báo làm xong ngày 2026-12-29.
- Đầu vào: biết constructor, private/final, reference và override từ ngày 1–3. Các bài trước có kết quả kiểm chứng trong tài liệu riêng; không tự tick ngày trước hay xác nhận hiểu diff thay bạn.
- Sau buổi này: phân biệt `==/equals/hashCode`; giải thích vì sao key phải ổn định; phân biệt final reference với immutable object; shallow/deep/defensive copy; phân biệt value object, DTO và entity.
- Tự code đúng **một lớp ProductKey** bất biến, equality theo ID, khoảng 45–60 phút.
- Không học sâu collections/generics (ngày 5), không tự cài HashMap, không sửa JPA equality/schema hoặc viết snapshot production hôm nay.
- Khung 360 phút: lý thuyết 90; đọc code 30; bài chính 60; review 30; AI giải thích/hoàn thiện 60; kiểm chứng 45; ôn 30; nhật ký 15. Có thể chia buổi; ưu tiên học bù nếu chưa hiểu.

## 2. Bản đồ khái niệm

Reference trỏ tới object → `==` kiểm cùng object → `equals` diễn tả bằng nhau theo hợp đồng → `hashCode` hỗ trợ tìm nhóm ứng viên trong collection. Nếu dữ liệu quyết định equality đổi khi object đang là key, lookup có thể sai. Immutability giữ dữ liệu ổn định; defensive copy ngăn alias bên ngoài sửa dữ liệu nội bộ. Đây là Java thuần, không cần Spring/MySQL. JPA entity có identity và vòng đời riêng, không tự trở thành value object chỉ vì có equals.

## 3. Lý thuyết Java Core

### 3.1. `==`, `equals` và String

Với primitive, `==` so sánh giá trị; với reference, `==` kiểm có trỏ cùng object không. `equals` là instance method: mặc định Object so sánh identity; class có thể override để diễn tả value equality. Cần biết hợp đồng của kiểu đang dùng, không mặc định mọi equals so sánh dữ liệu.

```java
String a = new String("Hue");
String b = new String("Hue");
String alias = a;
System.out.println(a == b);       // false
System.out.println(a.equals(b));  // true
System.out.println(a == alias);   // true
String changed = a.concat("!");
System.out.println(a);            // Hue
System.out.println(changed);      // Hue!
```

Trace: hai lần new tạo hai object; alias giữ bản sao reference của a. String.equals so nội dung. concat không sửa String gốc mà trả kết quả mới. String immutable không có nghĩa biến a không được gán lại.

Lỗi thường gặp: dùng `==` so String vì thấy hai literal giống nhau trả true. String pool có thể chia sẻ literal; không dựa vào đó cho equality nội dung. `null.equals(x)` ném NullPointerException; `Objects.equals(a, b)` xử lý null rồi dùng equals khi phù hợp. Với Integer, `==` giữa hai reference cũng không phải so ID theo giá trị; đừng dựa vào cache số nhỏ.

Trong [OrderServiceImpl](../order-service/src/main/java/com/ecommerce/orderservice/service/impl/OrderServiceImpl.java), kiểm ownership dùng `Objects.equals` cho user ID. Null-safe equality chỉ là so sánh, không thay thế validation hay authorization.

### 3.2. Hợp đồng equals/hashCode và key ổn định

Equals đúng cần: phản xạ (`a.equals(a)`), đối xứng, bắc cầu, nhất quán khi dữ liệu liên quan không đổi, và false với null. So với kiểu không tương thích phải trả false, không ép kiểu vô điều kiện gây ClassCastException.

HashCode là số int hỗ trợ tìm kiếm, **không phải ID duy nhất**. Bắt buộc: nếu a.equals(b) thì hashCode bằng nhau. Chiều ngược lại không đúng: hai object khác giá trị có thể cùng hash (collision). Không cần yêu cầu khác ID thì khác hash.

```java
record ZoneCode(String text) {}
var a = new ZoneCode("NORTH");
var b = new ZoneCode("NORTH");
var labels = new java.util.HashMap<ZoneCode, String>();
labels.put(a, "Khu Bắc");
System.out.println(a.equals(b));                   // true
System.out.println(a.hashCode() == b.hashCode());  // true
System.out.println(labels.get(b));                // Khu Bắc
```

Record ở ví dụ tự sinh equality theo component text; nó chỉ minh họa caller, không phải đáp án ProductKey. Trace: put dùng hash để chọn vùng lưu; get(b) dùng hash và equality nên tìm được value đã lưu bằng a. Chi tiết bucket là cơ chế collection, không cần tự viết hôm nay.

Phản ví dụ cần dự đoán:

```java
var key = new java.util.ArrayList<String>();
key.add("A");
var cache = new java.util.HashMap<java.util.List<String>, String>();
cache.put(key, "saved");
key.add("B");
System.out.println(cache.get(key)); // có thể không tìm được sau khi đổi key
```

List equality/hash phụ thuộc nội dung. Sau add, hash có thể đổi trong khi entry vẫn lưu theo hash cũ; không còn được dựa vào hành vi map với mutable key bị đổi như vậy. Đây không phải HashMap tự theo dõi và di chuyển key. Cũng không chỉ sửa bằng cách override hashCode mà quên equals, hoặc trả hash ngẫu nhiên mỗi lần.

Trong project, [Cart](../order-service/src/main/java/com/ecommerce/orderservice/entity/Cart.java) giữ Set<Order>; [Order](../order-service/src/main/java/com/ecommerce/orderservice/entity/Order.java) có Lombok equality và các field mutable. Đây là nơi cần rà tác động equality khi thực sự dùng collection, chưa phải khẳng định đã tái hiện lỗi mất phần tử trong runtime.

### 3.3. Immutability và final

Immutable object không đổi trạng thái quan sát được sau tạo. Cần kiểm soát field, không cung cấp mutation và không để tham chiếu mutable thoát ra ngoài. `final` field chỉ cấm gán lại field; `final class` chỉ cấm kế thừa.

```java
final StringBuilder note = new StringBuilder("A");
note.append("B");
System.out.println(note); // AB
// note = new StringBuilder("C"); // không compile
String text = "A";
text = text + "B";
System.out.println(text); // AB
```

Trace: StringBuilder bị sửa qua reference final; với String, phép gán đổi biến text sang kết quả, không sửa String cũ. Vì vậy private final List vẫn chưa đủ nếu caller có thể sửa list qua getter hoặc reference truyền vào constructor.

Chọn immutable object cho key/value nhỏ hoặc snapshot cần ổn định; không ép mọi entity nghiệp vụ thành immutable trong bài này. [Product](../product-service/src/main/java/com/ecommerce/productservice/entity/Product.java) là final class nhưng @Data sinh setter cho field, nên không phải immutable.

### 3.4. Shallow copy, deep copy và defensive copy

Aliasing: hai reference cùng trỏ một object. Shallow copy tạo container mới nhưng giữ reference tới phần tử cũ. Deep copy sao chép cả phần mutable bên trong theo mô hình cần bảo vệ. Defensive copy là copy tại ranh giới nhận/trả dữ liệu để code ngoài không sửa trạng thái nội bộ.

```java
var name = new StringBuilder("Old");
var original = new java.util.ArrayList<StringBuilder>();
original.add(name);
var shallow = new java.util.ArrayList<>(original);
var readonly = java.util.List.copyOf(original);
original.clear();
System.out.println(shallow.size()); // 1
name.append("!");
System.out.println(shallow.get(0));  // Old!
System.out.println(readonly.get(0)); // Old!
```

Trace: ba list giữ cùng phần tử name; clear chỉ đổi cấu trúc original, append đổi phần tử được chia sẻ. List.copyOf tạo list không cho sửa cấu trúc, không deep-copy phần tử; lệnh readonly.add(...) sẽ ném UnsupportedOperationException. Với String bất biến, chia sẻ phần tử String thường đủ; với StringBuilder cần copy dữ liệu nếu muốn snapshot độc lập.

`Collections.unmodifiableList(original)` là view: thay cấu trúc original vẫn phản ánh qua view. Khác với list cấu trúc độc lập từ List.copyOf. Cả hai đều không tự clone phần tử mutable.

```java
record Names(java.util.List<String> values) {}
var input = new java.util.ArrayList<String>();
input.add("An");
var names = new Names(input);
input.add("Binh");
System.out.println(names.values().size()); // 2
```

Record có component final, accessor và equality sinh sẵn nhưng không tự defensive-copy. Trace: component vẫn trỏ input; thêm phần tử qua input làm dữ liệu names quan sát được đổi. Nếu component chứa list mutable, hash của record cũng có thể đổi. Với List<String>, copyOf ở đầu vào có thể bảo vệ cả cấu trúc và giá trị phần tử; với phần tử mutable phải thiết kế sâu hơn. Không dùng serialization/clone máy móc để thay việc xác định phần nào cần copy.

## 4. Áp dụng backend và ranh giới trách nhiệm

- **Value object**: equality dựa trên giá trị đã chọn, thường bất biến. ProductKey bài này định nghĩa bằng ID sản phẩm dương; nó không phải entity và không quản lý dữ liệu sản phẩm.
- **DTO**: phục vụ hợp đồng trao đổi; không mặc định mutable/immutable. [ProductDto](../product-service/src/main/java/com/ecommerce/productservice/Dto/ProductDto.java) hiện có setter và categoryDto: gán reference DTO sang biến khác không tạo snapshot; copy container chưa chắc tách nested DTO.
- **Entity**: phục vụ lưu trữ, có vòng đời mới tạo/được cấp ID/tải/cập nhật. Product có ID tự sinh và field mutable. Equality cho entity cần xét ID chưa có, proxy, kế thừa và collection; không chép quy tắc bài ProductKey sang tất cả entity hoặc bỏ setter tùy tiện.
- [OrderItemId](../shipping-service/src/main/java/com/ecommerce/shippingservice/domain/id/OrderItemId.java) là ví dụ ID ghép productId/orderId; có @Data và constructor rỗng. Không thay nó bằng ProductKey: khác hợp đồng và yêu cầu persistence.
- **Snapshot**: chụp dữ liệu tại thời điểm xác định, ví dụ tên/giá lúc mua không đổi theo catalog sau đó. Copy Java không tự tạo snapshot DB nhất quán giữa các service; cần xác định thời điểm đọc, dữ liệu server tin cậy và cách lưu. Không triển khai luật giá/snapshot trong bài ngày 4.
- Đã đọc các file local nói trên; chưa đọc lại source remote của [repo mẫu](https://github.com/hoangtien2k3/ecommerce-microservices) tương ứng ngày 4, không khẳng định đã so sánh upstream. Không đồng bộ source/đổi stack.

## 5. Kiểm tra hiểu nhanh — không phải bài code thứ hai

1. Vì sao hai new String cùng nội dung có `== false` nhưng equals true? Nếu một bên null, gọi equals trực tiếp có gì khác Objects.equals?
2. Hai object có cùng hash có bắt buộc equals không? Vì sao chỉ override equals mà không override hashCode có thể làm lookup bằng instance khác thất bại?
3. Trace ví dụ mutable key trước/sau add("B"): dữ liệu nào đổi và vì sao map không tự sửa entry?
4. Trong ví dụ shallow/readonly, vì sao clear không đổi size shallow nhưng append lại hiện ở cả hai list? Record Names có immutable sâu không?
5. ProductKey khác Product entity và ProductDto ở đâu? Vì sao final class Product không đủ chứng minh bất biến hoặc làm snapshot giá?

Trả lời bằng lời của bạn; chưa có đáp án người học, không ghi nhận đạt lý thuyết trước.

## 6. Đúng một bài code chính: ProductKey

### 6.1. Bài toán và hợp đồng

Tạo key sản phẩm bất biến để caller dùng HashMap/HashSet mà không phụ thuộc cùng reference.

- Constructor nhận Integer productId: khác null và >0. Null, 0, số âm đều ném **IllegalArgumentException**, không để lỗi unboxing thành NullPointerException.
- Lưu đúng một instance field `private final int productId`; class final; getter `public int getProductId()`. Không setter hoặc method đổi ID. Field primitive không cần defensive copy.
- equals(Object) true cho cùng instance và hai ProductKey cùng ID; false cho khác ID, null, Integer/String hoặc kiểu khác. Không ép kiểu trước khi kiểm kiểu.
- hashCode ổn định và dựa cùng ID; hai key bằng nhau có cùng hash. Không bắt buộc ID khác có hash khác.
- Không dùng record/Lombok để sinh lời giải; mục tiêu là tự override. Không thêm tên/giá/category, không truy DB/HTTP; không sửa input hoặc trạng thái trong equals/hashCode.

### 6.2. Bạn tự làm phần nào

File: [ProductKey.java](./day04/ProductKey.java), không package. Bạn chỉ thêm field và làm bốn TODO: constructor, getter, equals, hashCode. Class/header, imports, main và helper kiểm tra đã được AI cung cấp; không tính là phần bạn tự viết, không sửa để bỏ ca lỗi.

Chữ ký đã có trong scaffold:

```java
public ProductKey(Integer productId);
public int getProductId();
public boolean equals(Object other);
public int hashCode();
```

Không cần tự viết Map/Set, reflection hay một bài defensive-copy khác. Caller có sẵn chỉ minh họa hành vi collection; sẽ học collections sâu ở ngày 5. Bộ kiểm tra có dùng reflection để xác nhận field private/final, bạn chưa cần học hoặc sửa phần đó.

### 6.3. Ca kiểm tra

| Input/thao tác | Kết quả mong đợi |
| --- | --- |
| a và b là hai new ProductKey(1000) | a != b; a.equals(b), b.equals(a); cùng hash |
| Thêm c cùng ID | a=b và b=c kéo theo a=c |
| So key 1000 với key 1001 | equals false |
| a.equals(null), a.equals(1000), a.equals("1000") | false, không exception |
| Map put(a,"Keyboard"), get(b) | "Keyboard" |
| Map put tiếp b với value mới | size vẫn 1, value mới được đọc qua a |
| Map có key 1000/1001, tra 2000 | size 2; lookup 2000 trả null |
| Set thêm a,b,key1001 | size 2 |
| Constructor nhận null, 0, -1, Integer.MIN_VALUE | IllegalArgumentException mỗi ca |
| Constructor nhận 1 hoặc Integer.MAX_VALUE | hợp lệ, getter trả đúng |
| Gọi equals/hashCode, dùng map nhiều lần | ID và hash không đổi |

Bộ kiểm tra có **25 checks**; không có ca bắt buộc hash của ID khác phải khác nhau. Kiểm tra cấu trúc hỗ trợ invariant, không thay review khả năng mutation qua method bạn tự thêm.

### 6.4. Gợi ý tăng dần

1. Viết bằng lời: hai key được xem bằng nhau khi nào? Dữ liệu đó có được đổi sau tạo không?
2. Constructor kiểm null trước unbox rồi kiểm số dương. Equals nghĩ ba tình huống: cùng reference, null/sai kiểu, đúng kiểu để so ID.
3. Tra `instanceof` hoặc getClass để kiểm kiểu trước cast; primitive ID so bằng giá trị. Tra `Integer.hashCode(int)` để tạo hash từ ID. Không gọi lại chính equals/hashCode trong body gây đệ quy.

### 6.5. Chạy và nộp

Từ gốc project với JDK 21, không cần Maven/Spring/Docker/MySQL:

```powershell
java learning/day04/ProductKey.java
```

Scaffold cố ý ném UnsupportedOperationException ở constructor đến khi làm TODO; đó không phải lỗi môi trường hay bằng chứng bài đạt. Sau khi làm đúng, mong đợi `All 25 checks passed.` và exit 0.

Nộp chính file này, output text, câu trả lời mục 5 và giải thích vì sao get bằng key mới cùng ID đọc được value. Không cần screenshot. Có thể nhắn: “Tôi hoàn thành bài ngày 4, hãy review theo learning/DAY_04.md”.

## 7. AI làm tiếp sau khi bài đạt

- [ ] Review lớp, câu trả lời và các ca kiểm tra; nếu sửa phải giải thích và giữ rõ phần bạn tự làm.
- [ ] Rà việc dùng key/value trong ProductDto, Cart/Order và OrderItemId đã nêu; chỉ bổ sung equality/defensive copy nếu có nhu cầu thực và hợp đồng tương đương. Nếu không có thì xác nhận **không cần mở rộng**.
- [ ] Không tự thay entity equality, ID sinh tự động, JPA constructor/lifecycle hoặc snapshot giá; đó không phải bản sao bài key một ID.
- [ ] Chạy bài Java; nếu sửa production hợp lệ trong phạm vi, chạy test liên quan và ghi rõ unit test không chứng minh DB/HTTP.

Chưa thực hiện mục này trong bước chuẩn bị. Không tự làm ngày 5, commit/push/deploy.

## 8. Tiêu chí hoàn thành

- [ ] Giải thích được reference/value equality, hợp đồng equals/hashCode và trace mutable-key failure.
- [ ] Lớp tự làm đúng validation, equality, immutability; 25 checks pass và hiểu lý do từng nhóm.
- [ ] Phân biệt shallow/deep/defensive copy và giới hạn record/final; phân biệt value object/DTO/entity/snapshot.
- [ ] Hiểu diff nếu AI sửa; phần tương tự cần thiết xong hoặc có kết luận không cần.
- [ ] Có bằng chứng kiểm chứng phù hợp, không còn blocker bắt buộc; chỉ lúc đó mới cập nhật checkbox plan.

## 9. Nhật ký người học — bạn điền khi học

- Bài tôi tự làm / file:
- Cách tôi nghĩ và lý do chọn:
- Kết quả chạy:
- Câu lý thuyết tôi đã trả lời:
- Điều còn vướng:
- Việc học bù:
- Commit/push do tôi làm hoặc đã yêu cầu:

## 10. Review và mở rộng — chờ bài nộp

### 10.1. Bằng chứng đã xem

Đã đọc mục ngày 04, mẫu bài, tài liệu ngày 2–3, Product, ProductDto, Cart, Order, OrderItemId và vị trí Objects.equals trong OrderServiceImpl ở local. Chưa đối chiếu remote ngày 4; không suy từ bằng chứng ngày 3 sang equality ngày 4.

### 10.2. Nhận xét bài tự làm

Chưa có bài nộp ngày 4; chưa đánh giá correctness. Bốn body TODO và field là phần người học sẽ viết.

### 10.3. Kiểm tra lý thuyết

Chưa nhận câu trả lời mục 5; không ghi đạt thay người học.

### 10.4. AI đã thay đổi gì

Chỉ tạo tài liệu ngày 4 và scaffold/caller/bộ kiểm tra. Không viết lời giải, sửa production hoặc thay bài/ghi chú ngày trước.

### 10.5. Kết quả kiểm chứng

Đã chạy `java learning/day04/ProductKey.java` với JDK 21: source compile được, tiến vào main rồi dừng đúng ở `UnsupportedOperationException: TODO: constructor`, exit 1. Đây là trạng thái cố ý của khung chưa làm, **không phải 25 checks đã pass**. Không chạy backend/DB vì không thuộc phạm vi chuẩn bị bài Java này.

### 10.6. Kết luận

- Bài Core: chưa làm/chưa kiểm chứng đạt.
- Tích hợp: chưa thực hiện; review sau bài đạt sẽ xác định có cần hay không.
- Cả ngày: **chưa hoàn thành**; checkbox plan giữ nguyên.
- Tiếp theo: đọc mục 3, tự làm TODO ở ProductKey rồi chạy lệnh và trả lời mục 5.

### Review bài nộp — 2026-12-29 (kết quả hiện tại)

- Đã đọc bài thực tế trong [ProductKey.java](./day04/ProductKey.java). Người học tự triển khai field, constructor, getter, equals và hashCode; main/helper là bộ kiểm tra AI cung cấp từ bước chuẩn bị. Các ghi nhận chưa làm ở trên là lịch sử chuẩn bị, được thay thế bởi kết quả review này.
- **Không phát hiện lỗi correctness trong phạm vi hợp đồng đã giao.** Constructor dùng short-circuit `productId == null || productId <= 0`, nên null được chặn trước unboxing; kiểm hợp lệ trước gán. Getter trả đúng ID.
- Class final, instance field private final int, không setter/method mutation: trạng thái key bất biến. Static checks thuộc bộ kiểm tra, không tham gia trạng thái/equality của từng key.
- Equals xử lý cùng reference trước; instanceof trả false với null/sai kiểu nên cast an toàn; ID primitive được so bằng giá trị. Class final loại trừ vấn đề subclass mở rộng hợp đồng equality ở bài này.
- HashCode trả productId là hợp lệ: với một int, kết quả này tương đương Integer.hashCode(productId). Cùng ID có cùng hash, hash ổn định; không cần thêm Objects.hash hoặc công thức nhân 31 chỉ để giống mẫu.
- Các comment TODO còn lại là ghi chú cũ, không phải chức năng còn thiếu. Có thể dọn sau; AI không sửa bài chỉ vì style.
- Đã chạy `java learning/day04/ProductKey.java`: exit 0, **All 25 checks passed.** Kiểm tra cả null/ID biên, equality, lookup bằng instance mới, thay value cùng key, Set loại trùng và cấu trúc field. Đây là Java thuần, không phải bằng chứng HTTP/DB/JPA runtime.
- AI chỉ cập nhật tài liệu review, không sửa code người học, production hoặc bài ngày khác. Chưa làm phần mở rộng mục 7 vì chưa nhận bằng chứng hiểu lý thuyết; không có lỗi code bắt buộc cần sửa lúc này.
- Cần người học giải thích ngắn: (1) hai key cùng ID: == và equals khác nhau thế nào, cùng hash có bắt buộc equals không; (2) đổi dữ liệu tham gia hash sau khi insert có thể làm lookup sai vì sao; (3) final List, List.copyOf với phần tử mutable và record khác deep immutability thế nào; (4) ProductKey khác DTO/entity/snapshot thế nào.
- Kết luận: **bài code đạt**, lý thuyết và phần tương tự cần thiết còn chờ review. Giữ nguyên checkbox ngày 04 trong plan; không commit/push/deploy hoặc làm ngày 5.

### Review câu trả lời lý thuyết — 2026-12-29

- Câu 1: người học phân biệt đúng == so tham chiếu với equals so giá trị trong hợp đồng ProductKey. Cụm “cùng hash bắt buộc equals” bị viết ngược, trong khi lý do tiếp theo “có thể có những giá trị khác nhau nhưng được chia vào cùng hash code” đã mô tả collision đúng. Củng cố: equals true kéo theo cùng hash; cùng hash không bắt buộc equals. Equals nói chung phụ thuộc implementation, không mặc định so mọi field.
- Câu 2: người học nhận ra việc đổi key gây lookup sai, nhưng “không thể kiểm tra được nữa” chưa chính xác về cơ chế. Entry giữ hash tính lúc insert; lookup tính hash hiện tại để tìm entry, nên nếu hash đổi có thể không khớp entry cũ ngay cả khi truyền cùng reference. Không kết luận mọi mutation đều làm mất lookup, vì hash có thể không đổi; không dựa vào hành vi map khi thay dữ liệu ảnh hưởng equality của key đang lưu. Entry không tự biến mất hoặc tự chuyển chỗ.
- Câu 3: đúng — final reference không ngăn mutation nội dung; List.copyOf không cho đổi cấu trúc nhưng chia sẻ phần tử; record không tự deep-immutable. Chính xác hơn: component field giữ nguyên reference, object được tham chiếu vẫn có thể bị sửa.
- Câu 4: đúng — phân biệt ProductKey value object theo ID, DTO trao đổi, entity có identity/trạng thái/vòng đời và snapshot độc lập với thay đổi sau đó của nguồn. Không áp equality bài tập máy móc sang entity.
- Đã phản hồi và giải thích lại câu 1–2; chờ một câu xác nhận ngắn bằng lời người học về chiều suy luận equals/hash và cơ chế lookup sau đổi hash. Không giao thêm bài code.
- Bài code vẫn đạt 25/25 theo lần chạy trước; không thay source nên không chạy lại. Lý thuyết: cần củng cố nhẹ câu 1–2, chưa tự tick cả ngày hoặc thực hiện phần mở rộng production.

### Đối chiếu project mẫu và bổ sung project local — 2026-12-29

Người học yêu cầu trực tiếp kiểm tra project mẫu và bổ sung theo bài hôm nay; đây là yêu cầu mở rộng mới, không phải bằng chứng tự động đã đạt các câu lý thuyết còn chờ.

#### Source remote đã đọc qua GitHub connector

Đọc nhánh mặc định của hoangtien2k3/ecommerce-microservices, không chỉ README:

| File nguồn | Blob SHA | Đối chiếu local |
| --- | --- | --- |
| [CartMappingHelper](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/order-service/src/main/java/com/ecommerce/orderservice/helper/CartMappingHelper.java) | 5addb937f3093f6e89ca6d944f10aae12fc612f2 | Cả hai tạo collection và order con mới. Local đã thêm null-collection guard và productId/quantity/status từ ngày trước; giữ nguyên. |
| [ProductMappingHelper](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/product-service/src/main/java/com/ecommerce/productservice/helper/ProductMappingHelper.java) | e8bbf93c3c85cd9fe0501faa2826fe8e8b557aee | Cả hai tạo product và category con mới; upstream dùng package dto, local Dto. Không migrate package. |
| [Order](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/order-service/src/main/java/com/ecommerce/orderservice/entity/Order.java) | 3489d04376e050a676d97b30db626a69620e4f37 | Cùng có Lombok equality gồm state mutable/callSuper, loại cart. Local thêm quantity/status; không chép đè upstream. |
| [OrderItemId](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/shipping-service/src/main/java/com/ecommerce/shippingservice/domain/id/OrderItemId.java) | 504ad7a1037dfe08a1cb8663c80246186e6f393b | Cùng ID ghép productId/orderId, @Data và constructor rỗng; không thay bằng ProductKey. |

#### Đã bổ sung, không đổi hợp đồng production

- [ProductMappingIsolationTest](../product-service/src/test/java/com/ecommerce/productservice/helper/ProductMappingIsolationTest.java): hai test entity→DTO và DTO→entity. Sửa quantity của nguồn không đổi bản đã map; sửa category nguồn không đổi category copy; sửa bản copy cũng không đổi nguồn. Đây là kiểm tra chia sẻ tham chiếu ở object con mutable, không chỉ kiểm các field được chép đúng.
- [CartMappingHelperTest](../order-service/src/test/java/com/ecommerce/orderservice/helper/CartMappingHelperTest.java): thêm hai test tương tự hai chiều. Clear collection nguồn không làm mất order trong kết quả; đổi quantity order nguồn không đổi order copy; sửa order copy không đổi nguồn.
- Mapper hiện tại đã tách các object mutable thuộc projection này nên **không cần thêm copy lần hai hoặc sửa production để có diff**. String/Integer/Double/LocalDateTime/enum trong projection có thể chia sẻ vì immutable. Không khẳng định đây là deep-copy mọi graph DTO/entity hoặc snapshot nghiệp vụ được lưu DB.
- Không tạo ProductKey production không có caller; không biến mọi DTO thành record hoặc list/set unmodifiable vì chưa có hợp đồng yêu cầu đó. Bài ProductKey của người học giữ nguyên.

#### Phát hiện cần xử lý riêng: mutable entity trong HashSet

Đã tái hiện bằng JShell với class Order local đã compile và classpath từ Surefire, không cần DB:

```java
var order = Order.builder().orderId(3).productId(7).quantity(2).build();
var orders = new java.util.HashSet<Order>();
orders.add(order);
System.out.println(orders.contains(order)); // true
order.setQuantity(9);
System.out.println(orders.size());          // 1
System.out.println(orders.contains(order)); // false trong lần tái hiện
```

Kết quả thực tế: hashBefore=414273839, hashAfter=415711492, size=1, containsAfter=false. Entity vẫn là cùng reference. Lombok hash tính cả state mutable nên đổi quantity làm lệch hash đã lưu. Cart dùng Set<Order>, nên đây là rủi ro liên quan trực tiếp, nhưng chưa chứng minh một luồng HTTP/JPA cụ thể đã mất dữ liệu. Không lưu test yêu cầu giữ hành vi sai này.

Ưu tiên sửa tiếp: thiết kế equality theo identity của Order với hash ổn định qua persist/update; phân biệt hai entity transient chưa có ID, cùng ID từ các lần load và khác ID. Phải xét proxy/kế thừa, audit fields ở superclass và add/contains/remove trước/sau cấp ID, sửa quantity/status/audit; xác minh với JPA thật. Không chỉ đổi sang hashCode(orderId): ID tự sinh cũng đổi từ null sang có giá trị. Không chỉ exclude quantity: status/fee/audit vẫn mutable. Các entity Product/Category/Cart cần rà theo cùng lifecycle, không sinh equality trên mọi field máy móc.

Chưa thay entity equality hoặc schema trong lượt này theo ranh giới mục 7; lỗi HashSet trên **chưa được sửa**. Tách graph DTO để tránh alias không khắc phục mutable entity hash. Snapshot tên/giá tại lúc mua cũng là luật dữ liệu/lưu trữ mới, không được coi mapper copy hiện tại đã triển khai.

#### Kiểm chứng và giới hạn

- `mvn -o -pl product-service,order-service -am verify -DskipTests=false`: **BUILD SUCCESS**, hai service đóng gói JAR thành công. Product-service 10 tests, order-service 7, common-core 7, common-spring 3; tổng 27, failures/errors/skipped đều 0. Bao gồm 4 test isolation mới.
- Lần đầu trong sandbox không truy cập được Maven local repo; chạy lại ngoài sandbox với quyền được cấp, dùng cache offline, đã thành công. Không thay Maven/Windows config.
- `git diff --check -- order-service/src/test` không có lỗi whitespace; Git cảnh báo chuẩn hóa LF→CRLF theo cấu hình hiện tại.
- JShell chạy thành công probe trên; cảnh báo Java preferences registry không chặn kết quả. Không thay registry để xử lý cảnh báo.
- Không kiểm HTTP/DB thật, không audit toàn repo. Không sửa production, không commit/push/deploy, không tự tick ngày 4 hoặc làm ngày 5. Phần test/copy hiện có đã kiểm chứng; lỗi entity hash và snapshot nghiệp vụ vẫn là việc riêng chưa hoàn thành.
