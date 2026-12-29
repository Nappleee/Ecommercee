# Ngày 05 — List/Set/Map và generics → gộp giỏ hàng

## 1. Thông tin và mục tiêu

- Theo [kế hoạch 20 ngày](../JAVA_BACKEND_20_DAYS.md), mục ngày 05 và [mẫu bài học](./LESSON_TEMPLATE.md).
- Trạng thái: **Hoàn thành ngày 2026-12-30** theo review bài code và 3 câu hỏi lý thuyết trong phiên; bài code đạt 31/31 kiểm tra. Chuẩn bị ngày 2026-12-29. Chi tiết bằng chứng và giới hạn ở mục 10.8.
- Đầu vào: biết vòng lặp, method, validation, reference và equality từ ngày 1–4. [Ngày 04](./DAY_04.md) còn chờ review lý thuyết; chuẩn bị bài này không xác nhận bạn đã hoàn thành ngày trước. Ôn `equals/hashCode`, immutable key và defensive copy nếu chưa chắc.
- Sau buổi này tự giải thích được: array khác List; Set loại trùng theo gì; Map lưu key/value và thay value ra sao; generics ngăn lỗi kiểu; LinkedHashMap giữ thứ tự nào; O(n) thời gian và O(k) bộ nhớ nghĩa là gì.
- Tự code đúng **một hàm `mergeQuantities`**, dùng vòng lặp và Map, khoảng 45–60 phút.
- Liên hệ code thật: [CartDto](../order-service/src/main/java/com/ecommerce/orderservice/dto/order/CartDto.java), [CartMappingHelper](../order-service/src/main/java/com/ecommerce/orderservice/helper/CartMappingHelper.java), [CartServiceImpl](../order-service/src/main/java/com/ecommerce/orderservice/service/impl/CartServiceImpl.java).
- Không học Stream/Collector, wildcard nâng cao, sort/phân trang ngày 6; không tự cài hash table; không sửa API/schema hay luồng checkout.
- Khung 360 phút theo plan: lý thuyết 90; đọc code 30; bài chính 60; review 30; AI giải thích/hoàn thiện 60; kiểm chứng 45; ôn 30; nhật ký 15. Có thể chia buổi; dành phần mở rộng để học bù khi cần.

## 2. Bản đồ khái niệm

List giữ từng dòng và thứ tự đầu vào → key `productId` xác định nhóm → Map giữ một tổng cho mỗi key → LinkedHashMap giữ thứ tự key xuất hiện đầu → tạo List kết quả mới. Generics cho compiler biết key/value/phần tử có kiểu gì. Equality ngày 4 quyết định hai key có được coi là cùng một nhóm hay không.

Đây là chuẩn hóa dữ liệu **trong bộ nhớ Java**, chưa phải ghi DB, kiểm tồn, tính giá hay xác thực quyền sở hữu. Bộ kiểm tra Java thuần không chứng minh HTTP/JPA chạy đúng.

## 3. Lý thuyết Java Core — nội dung chính

### 3.1. Array và List: dãy có vị trí

Array (mảng) có độ dài cố định sau khi tạo; phần tử tại một index có thể được thay. Index bắt đầu từ 0. List là interface cho dãy phần tử có thứ tự vị trí, cho phép phần tử trùng; khả năng thêm/xóa phụ thuộc implementation. ArrayList là một implementation có thể tăng kích thước, không phải danh sách liên kết.

```java
String[] fixed = {"Hue", "Da Nang"};
fixed[0] = "Ha Noi";
var cities = new java.util.ArrayList<String>();
cities.add("Hue");
cities.add("Hue");
cities.add("Da Nang");
System.out.println(fixed.length);   // 2
System.out.println(cities.size());  // 3
System.out.println(cities.get(1));  // Hue
```

Trace: thay phần tử fixed không đổi độ dài; mỗi add vào cities thêm một vị trí, dù giá trị đã có. `get(1)` trả phần tử thứ hai, không phải tìm key bằng 1.

Lỗi thường gặp: `fixed[2]` vượt giới hạn; `List.of(...)` tạo list không cho sửa cấu trúc/phần tử bằng set; `Arrays.asList(...)` có kích thước cố định và được backed bởi array, không phải ArrayList tự do thêm/xóa. `new ArrayList<>(source)` tạo container độc lập nhưng là shallow copy.

Dùng array khi độ dài cố định; List khi cần giữ mọi dòng, thứ tự hoặc truy cập theo vị trí. Không chọn List rồi mỗi lần quét lại toàn bộ để tìm nhóm nếu Map đáp ứng hợp đồng tốt hơn. Trong project, `CartServiceImpl.findAll()` trả `List<CartDto>`: đây là danh sách giỏ, không phải map theo productId.

### 3.2. Set: tập phần tử không trùng, không phải phép cộng

Set là collection không chứa hai phần tử được coi là bằng nhau. HashSet dùng hashCode và equals để kiểm tra; hash giống nhau chưa đủ để kết luận bằng nhau. Nó không biết nghiệp vụ cộng quantity. HashSet không cam kết thứ tự duyệt; LinkedHashSet giữ thứ tự chèn.

```java
record Label(String code, int priority) {}
var labels = new java.util.HashSet<Label>();
System.out.println(labels.add(new Label("A", 1))); // true
System.out.println(labels.add(new Label("A", 1))); // false
System.out.println(labels.add(new Label("A", 2))); // true
System.out.println(labels.size());                // 2
```

Trace: record equality xét cả code lẫn priority. Lần hai trùng toàn bộ nên không thêm; lần ba cùng code nhưng khác priority nên vẫn thêm. Không có bước cộng priority. Kể cả đổi equality chỉ theo code, Set cũng chỉ giữ một phần tử, không tự tổng hợp.

Lỗi thường gặp: bỏ List vào Set và tin rằng đã gộp giỏ. Hai dòng cùng productId nhưng quantity khác có thể vẫn là hai object không bằng nhau. Key/phần tử bị sửa field tham gia hash sau insert còn gây lỗi lookup như ngày 4.

Trong project, `CartDto.orderDtos` là `Set<OrderDto>`; `CartMappingHelper` dùng `Collectors.toSet()`. Đây không phải bảo đảm một dòng/productId hoặc giữ thứ tự request. Không sửa equality entity/DTO để ép ra phép cộng.

### 3.3. Map: mỗi key ánh xạ tới một value

Map<K,V> lưu cặp key/value; key không trùng theo equality của map. Map không phải subtype của Collection. Value có thể trùng ở nhiều key. `put(key,value)` chèn key mới hoặc **thay** value cũ; nó không tự cộng số. `get` tra theo key, không theo index.

```java
java.util.Map<String, Integer> roomSeats = new java.util.HashMap<>();
roomSeats.put("R2", 8);
roomSeats.put("R1", 8);
Integer old = roomSeats.put("R2", 12);
System.out.println(old);                      // 8
System.out.println(roomSeats.get("R2"));      // 12
System.out.println(roomSeats.size());         // 2
System.out.println(roomSeats.get("missing")); // null
```

Trace: put thứ ba tìm lại key R2 bằng hash/equality và thay 8 bằng 12, trả value cũ 8; không tạo key thứ ba, không ra 20. Key R1 vẫn có value 8.

Các API cần tra cho bài: `get`, `getOrDefault`, `containsKey`, `put`, `entrySet`, `Map.Entry.getKey/getValue`. `getOrDefault(key,0)` trả 0 khi key vắng, **không tự thêm entry**. Nếu key có mapping null, nó trả null chứ không thay bằng default; bài này phải giữ value trong map luôn là tổng hợp lệ, không null.

Lỗi thường gặp: tự unbox `int count = map.get("missing")` gây NullPointerException. Hoặc dùng `==` cho hai Integer productId, phụ thuộc cache số nhỏ. Dùng key Integer trong Map giúp tận dụng equality theo giá trị; không cần lấy lại ProductKey từ bài ngày 4.

Map phù hợp khi cần lookup hoặc gom theo ID. Nhưng một map trong một lần gọi không phải cache dùng chung hay nguồn dữ liệu DB; bài này không cần static map hoặc repository.

### 3.4. LinkedHashMap và thứ tự xuất hiện đầu

HashMap không cam kết thứ tự, kể cả khi chạy vài lần thấy giống nhau. LinkedHashMap mặc định vừa lookup theo hash vừa duy trì thứ tự chèn key. Cập nhật value của key đã có không đưa key xuống cuối. Đây không phải thứ tự tăng dần theo key và không phải access-order mode.

```java
var rooms = new java.util.LinkedHashMap<String, Integer>();
rooms.put("R3", 3);
rooms.put("R1", 1);
rooms.put("R3", 9);
for (java.util.Map.Entry<String, Integer> entry : rooms.entrySet()) {
    System.out.println(entry.getKey() + "=" + entry.getValue());
}
// R3=9
// R1=1
```

Trace: thứ tự key sau hai insert là R3,R1; lần put cuối chỉ đổi value R3. Nếu remove R3 rồi put lại, đó là insert mới và có thể đổi vị trí; bài gộp không cần remove/insert lại.

Lỗi thường gặp: dùng HashMap rồi so sánh `Map.equals` để chứng minh đúng thứ tự. Map.equals xét mapping, không xét thứ tự duyệt. Bộ kiểm tra bài này so `List.equals`, kiểm cả thứ tự và nội dung. Nếu muốn sort theo ID thì cần hợp đồng khác, không tự thêm sort.

Trong project, collect vào Set hiện tại không giữ được thông tin thứ tự đầu của request một cách có cam kết. LinkedHashMap trong bài độc lập không tự thay đổi hợp đồng JSON/JPA đang có.

### 3.5. Generics, wrapper và type safety

Generics là tham số hóa kiểu: `List<String>` chỉ chứa String ở compile time; `Map<Integer,Integer>` chỉ rõ kiểu key và tổng. K và V không nhất thiết khác kiểu dù ý nghĩa khác nhau. Interface khai báo hợp đồng, implementation chọn cơ chế lưu; dấu `<>` cho compiler suy ra kiểu bên phải.

```java
java.util.List<String> names = new java.util.ArrayList<>();
names.add("Lan");
String name = names.get(0); // không cần cast
System.out.println(name.length()); // 3
// names.add(123); // lỗi compile: Integer không phải String
java.util.Map<Integer, String> labels = new java.util.HashMap<>();
labels.put(1000, "Book");
System.out.println(labels.get(1000)); // Book
```

Trace: compiler kiểm kiểu add/get; literal int 1000 được boxing thành Integer khi dùng làm key, lookup dùng value equality. Generic không dùng primitive `Map<int,int>`; dùng wrapper Integer. Unboxing Integer null sang int gây NPE, vì vậy validate null **trước** phép `<=` hoặc cộng.

Raw type `List items = new ArrayList()` bỏ kiểm tra kiểu cần thiết: có thể trộn String/Integer rồi cast sai thành ClassCastException. `List<Object>` cũng không phải `List<String>`; không cần cast để né lỗi. Generics kiểm kiểu chứ không kiểm luật productId > 0 hoặc quantity <= giới hạn.

Trong project, `Set<OrderDto>` và `List<CartDto>` thể hiện type safety. Bài này dùng `List<CartLine>`, `Map<Integer,Integer>`; không cần wildcard, generic method nâng cao hoặc Stream.

### 3.6. Độ phức tạp và quyền sở hữu dữ liệu

Gọi n là số dòng input, k là số productId khác nhau. Một vòng duyệt input, mỗi dòng tra/cập nhật map với chi phí trung bình O(1); một vòng tạo kết quả k dòng: tổng thời gian kỳ vọng O(n+k), thường viết O(n) vì k <= n. Map và output dùng O(k) bộ nhớ. Không tính list input có sẵn là bộ nhớ phụ mới cấp phát.

Ví dụ độc lập: 100 lượt quét thẻ của 4 người → n=100, k=4. Map chỉ cần giữ tối đa 4 key; vẫn phải đọc cả 100 lượt. Nếu mỗi lượt quét lại danh sách các người đã thấy, trường hợp mọi người khác nhau có thể thành O(n²).

O(1) của HashMap/LinkedHashMap là trung bình theo điều kiện hash phù hợp, không phải cam kết mọi lookup có chi phí hằng số trong mọi trường hợp. Collision, resize và đặc tính key ảnh hưởng thực tế. Không đánh đồng giảm vòng lặp Java với giảm số query DB hoặc transaction an toàn.

Không sửa input: dùng container kết quả mới và trạng thái tích lũy cục bộ, không sort/clear/set trên list truyền vào. `final List` chỉ cấm gán lại reference; `List.copyOf` không deep-copy object mutable. Model CartLine được cung cấp là record chứa Integer immutable nên không có setter; container output độc lập vẫn là trách nhiệm của hàm.

Trong `CartServiceImpl`, repository save mới là ranh giới persistence. Không gọi DB/HTTP trong vòng lặp bài tập và không thêm state static giữa các lần gọi.

## 4. Áp dụng backend và ranh giới trách nhiệm

- Code local đã đọc: CartDto chứa Set<OrderDto>; CartMappingHelper chuyển Set giữa DTO/entity, không có thuật toán tổng quantity theo productId; CartServiceImpl gọi mapper rồi repository.save ở save/update.
- Các OrderDto còn có orderId, status, giá và thông tin đơn. Không được cộng hai đơn đã lưu chỉ vì trùng sản phẩm: có thể khác lifecycle, snapshot hoặc nghiệp vụ.
- Vì thế bài ngày 5 là **hàm chuẩn hóa input mới trong learning**, dùng List<CartLine> riêng để giữ đầy đủ dòng trùng/thứ tự. Không khẳng định production đã có endpoint nhận đúng hợp đồng này, không tự đổi Set thành List hoặc sửa mapper.
- Luồng áp dụng về mặt khái niệm: request dòng giỏ → validation/chuẩn hóa → kiểm sản phẩm, quyền, giá/tồn phía server theo nghiệp vụ → lưu trong transaction phù hợp. Bài này chỉ làm bước chuẩn hóa Java thuần.
- Gộp quantity không chứng minh productId tồn tại, không giữ hàng, không chống race/retry và không được tin giá từ client. Không cần triển khai các luật đó hôm nay.
- Giới hạn 9.999 là **quy ước riêng của bài tập**, không phải xác nhận giới hạn hiện hữu trong service.
- Liên hệ dựa trên source local đã đọc; chưa đối chiếu source remote của repo mẫu trong lần chuẩn bị này, không tuyên bố đã đồng bộ upstream.

## 5. Kiểm tra hiểu nhanh — không phải bài code thứ hai

1. Với record Label ở mục 3.2, tại sao size là 2? Nếu dùng Set<CartLine> thì hai dòng (10,2) và (10,3) có thành (10,5) không?
2. Trace ví dụ rooms ở mục 3.4. Nếu dùng HashMap hoặc remove R3 rồi put lại, điều gì không còn được bảo đảm? Map.equals có kiểm thứ tự không?
3. `int q = new HashMap<Integer,Integer>().get(10)` sai lúc compile hay runtime? Vì sao generics không ngăn lỗi này? Trả lời bằng lời, không cần viết chương trình khác.
4. 1.000 dòng chỉ có 3 productId: n và k bằng bao nhiêu, thời gian/bộ nhớ kỳ vọng là gì? Vì sao lookup không luôn được hứa O(1)?
5. Bài gộp chạy đúng có đồng nghĩa cart đã được lưu, còn đủ tồn và không trùng do retry không? Đổi `final List` có ngăn caller sửa phần tử không?

## 6. Đúng một bài code chính

### 6.1. Bài toán

Tự viết `mergeQuantities` trong [CartMergeExercise.java](./day05/CartMergeExercise.java). Nhận các dòng giỏ; cộng quantity theo productId; trả một dòng/key và **giữ thứ tự productId xuất hiện đầu tiên**. Dùng vòng lặp và Map có kiểu; chưa dùng Stream.

### 6.2. Input / output / invariant

- Input: `List<CartLine>`, record `CartLine(Integer productId, Integer quantity)` đã cung cấp. Wrapper cho phép biểu diễn null để kiểm validation, không bắt bạn viết model mới.
- List, từng dòng và hai field đều không null. ID > 0; quantity mỗi dòng trong [1, 9.999]. List rỗng hợp lệ.
- Tổng của **từng productId** không vượt 9.999; không phải tổng tất cả sản phẩm. Không kiểm productId tồn tại ở DB trong bài.
- Output: List mới, không null; mỗi ID đúng một dòng với tổng đúng. Không yêu cầu list mutable hay unmodifiable, nhưng không trả lại chính container input, kể cả input rỗng.
- Invariant: map chỉ chứa key hợp lệ và tổng trong giới hạn; cập nhật key đã có không đổi thứ tự xuất hiện đầu. Không có state dùng chung giữa các lần gọi.
- Bất kỳ input sai/tổng vượt giới hạn: ném `IllegalArgumentException`, không bỏ qua dòng sai, không clamp, không trả một phần kết quả. Không bắt buộc message cụ thể.
- Không sửa input khi thành công **hoặc khi ném lỗi**. Không sửa model/checks để né đề bài.

### 6.3. Bạn tự làm phần nào

```java
public static List<CartLine> mergeQuantities(List<CartLine> lines) {
    // TODO: validation, map tích lũy, tạo output mới
    throw new UnsupportedOperationException("TODO: implement mergeQuantities");
}
```

- Chỉ thay thân hàm này; imports cần thiết được chuẩn bị sẵn, có thể bỏ import thừa sau khi làm.
- AI cung cấp record, hằng MAX_QUANTITY, main, sample data và toàn bộ checks; chúng **không phải bài người học tự viết**.
- Không phải tự tạo controller/service/repository, ProductKey, model thứ hai hoặc bộ test khác. Không chỉnh production hay viết lại các ngày trước.

### 6.4. Ví dụ và ca kiểm tra

Ký hiệu (productId, quantity); output là List có thứ tự:

| Input | Mong đợi |
| --- | --- |
| [(10,2),(20,1),(10,3)] | [(10,5),(20,1)] |
| [(30,2),(10,1),(20,4)] | [(30,2),(10,1),(20,4)], không sort |
| [(10,2),(10,2)] | [(10,4)], không chỉ loại dòng trùng |
| [] | List rỗng mới |
| [(10,9998),(10,1)] | [(10,9999)] |
| [(10,9999),(20,9999)] | Hai dòng giữ nguyên, hợp lệ |
| [(10,9999),(10,1)] | IllegalArgumentException |
| null; [null]; [(null,1)]; [(10,null)] | IllegalArgumentException cho từng trường hợp |
| [(0,1)]; [(-1,1)]; [(10,0)]; [(10,-1)] | IllegalArgumentException cho từng trường hợp |
| [(10,10000)]; [(10,2147483647)] | IllegalArgumentException |
| [(1000,2),(1000,3)] | [(1000,5)], so ID theo giá trị |

Bộ kiểm tra còn kiểm dòng sai nằm cuối, input mutable không đổi khi thành công/thất bại, output không phụ thuộc cấu trúc input và không dùng chung list giữa hai lần gọi. Dùng List.of cho case hợp lệ còn giúp phát hiện code cố sửa input unmodifiable. Không có DB/HTTP test trong bài này.

### 6.5. Gợi ý tăng dần

- **Mức 1:** Cần một nơi nhớ tổng đã gặp của mỗi ID; cần chọn implementation phù hợp thứ tự, không chỉ interface Map.
- **Mức 2:** Tách ba phần: kiểm list; duyệt từng dòng để kiểm dữ liệu và tích lũy; duyệt entry để tạo output mới. Key chưa xuất hiện có tổng cũ là bao nhiêu?
- **Mức 3:** Tra `LinkedHashMap`, `getOrDefault`, `put`, `entrySet`, `new ArrayList<>()`. Chưa cần `Map.merge`/lambda. Kiểm null trước unboxing; kiểm tổng mới trước put. Có thể dùng long cho phép cộng trước so giới hạn rồi mới đổi về int. Nếu dùng int, hãy giải thích cận: hai số đã hợp lệ có tổng tối đa 19.998, nhưng điều này chỉ đúng khi validation và invariant chạy đúng thứ tự.

Không cung cấp thân hàm đáp án trong bước chuẩn bị.

### 6.6. Cách chạy và nộp

Từ gốc project, JDK 21 đã có trên máy:

```powershell
java learning/day05/CartMergeExercise.java
```

- Scaffold cố ý ném UnsupportedOperationException ở case đầu cho đến khi bạn làm TODO; đó không phải lỗi cài môi trường.
- Khi đúng bộ ca cung cấp, dòng cuối là `All 31 checks passed.`; không cần bật `-ea`, các checks tự ném AssertionError.
- Nộp file bài làm, output text và trả lời 5 câu mục 5; giải thích lựa chọn Map/thứ tự, validation và độ phức tạp. Không yêu cầu screenshot, Docker, MySQL, Maven hay thư viện test ngoài.
- Bộ ca hữu hạn là bằng chứng theo hợp đồng, không chứng minh mọi input trên đời. Review còn đọc thuật toán và nghe phần giải thích của bạn.

## 7. AI sẽ làm tiếp sau khi bài đạt

Danh sách dự kiến lúc chuẩn bị; kết quả rà sau review ngày 2026-12-30 ở mục 10.8:

- [ ] Review thân hàm, ca biên, thứ tự, input không đổi và lý thuyết; sửa khi cần và giải thích rõ diff.
- [ ] Chạy bộ kiểm tra cùng bài; bổ sung biến thể còn thiếu của cùng hợp đồng nếu có lý do cụ thể.
- [ ] Rà call site ở CartServiceImpl, mapping ở CartMappingHelper và các test tương ứng. Chỉ nối helper/mapping nếu có caller nhận dòng giỏ mới cùng hợp đồng và không làm mất ID/status/giá của Order hiện hữu.
- [ ] Nếu không có caller tương đương, xác nhận **không cần mở rộng production**; không tạo helper production không ai gọi. Thay Set→List, thêm endpoint hay cộng các đơn đã lưu là thay hợp đồng/luật mới, không coi là sao chép thuật toán.
- [ ] Nếu có sửa production hợp lệ trong phạm vi trên, chạy kiểm tra module bị ảnh hưởng và ghi ranh giới Core/integration; không suy từ unit test sang DB/HTTP.

Không tự làm ngày 6, commit/push/deploy hoặc sửa stack/schema.

## 8. Tiêu chí và rubric

- [ ] Phân biệt array/List/Set/Map, trace được put thay value và thứ tự LinkedHashMap.
- [ ] Dùng generics thay raw type, hiểu wrapper/null và equality của key.
- [ ] Một hàm đúng input/output/invariant, validation và không sửa input; bộ ca kiểm tra đạt.
- [ ] Giải thích đúng n/k, kỳ vọng O(n) thời gian/O(k) bộ nhớ, không hứa lookup luôn O(1).
- [ ] Hiểu diff AI nếu có; phần tương tự cần thiết hoàn tất hoặc xác nhận không cần.
- [ ] Có bằng chứng kiểm chứng đúng phạm vi, không còn blocker bắt buộc; chỉ khi đủ mới tick plan.

Không chấm theo số dòng hoặc đòi thêm bài code lớn. Chưa trả lời lý thuyết thì giữ trạng thái chờ review/cần củng cố dù checks đạt.

## 9. Nhật ký người học — giữ lại qua các lần cập nhật

- Bài tôi tự làm / file:
- Cách tôi nghĩ và lý do chọn collection:
- Kết quả chạy:
- Câu lý thuyết tôi đã trả lời:
- Điều còn vướng:
- Việc học bù:
- Commit/push do tôi làm hoặc đã yêu cầu:

Không điền thay câu trả lời hoặc đánh dấu thành tích chưa có.

## 10. Review và mở rộng — lịch sử chuẩn bị và review

> Mục 10.1–10.6 ghi trạng thái lúc chuẩn bị ngày 2026-12-29; mục 10.7 là review code trước khi nhận câu trả lời lý thuyết. Mục 10.8 chốt bài học; mục 10.9 là đối chiếu upstream và kiểm chứng mở rộng ngày 01–05 theo yêu cầu tiếp theo. Giữ nguyên lịch sử.

### 10.1. Bằng chứng đã xem

Đã đọc mục ngày 05 và quy trình trong plan, mẫu bài học, trạng thái ngày 04; source local CartDto/Cart/OrderDto/CartMappingHelper/CartServiceImpl. Chưa nhận bài nộp; chưa đánh giá lý thuyết.

### 10.2. Nhận xét bài tự làm

Chưa có implementation của người học; không coi scaffold AI là bài đã đạt.

### 10.3. Kiểm tra lý thuyết

Chưa nhận câu trả lời mục 5; giữ chỗ để ghi câu trả lời thực tế sau review.

### 10.4. AI đã thay đổi gì

Chỉ tạo tài liệu ngày 05 và một scaffold Java có model/checks, để TODO thân mergeQuantities. Không sửa bài/ghi chú ngày trước, plan checkbox hoặc source production.

### 10.5. Kết quả kiểm chứng

- Kiểm tra chuẩn bị ngày 2026-12-29: JDK Temurin 21.0.13.1; `javac -Xlint:all -d <thư mục tạm> learning/day05/CartMergeExercise.java` biên dịch thành công, không báo warning Java. Lần đầu sandbox không ghi được class vào thư mục tạm; chạy lại ngoài sandbox thành công. Class chỉ sinh trong thư mục tạm, không vào thư mục bài học.
- Chạy `java -cp <thư mục tạm> CartMergeExercise`: exit 1, dừng ở case đầu với `UnsupportedOperationException: TODO: implement mergeQuantities`, đúng trạng thái scaffold chưa làm. **Chưa có 31 checks pass**, không coi compile thành công là bài đã đạt.
- Đã kiểm 7 liên kết local trong tài liệu đều tồn tại. `git diff --no-index --check` cho hai file mới không báo lỗi whitespace; Git chỉ nhắc chuẩn hóa LF/CRLF.
- Không kiểm DB/HTTP, không sửa source production, không thay checkbox plan.

### 10.6. Kết luận

- Bài Core: chưa nộp, chưa đạt.
- Tích hợp: chưa thực hiện; quyết định nhu cầu sau review caller.
- Cả ngày: **chưa hoàn thành**, checkbox plan giữ nguyên.
- Việc tiếp theo: đọc mục 3–5, tự làm đúng một hàm ở mục 6, chạy và gửi output/câu trả lời để review.

### 10.7. Review bài nộp — 2026-12-30

**Bằng chứng:** đã đọc toàn bộ [CartMergeExercise.java](./day05/CartMergeExercise.java), gồm thân hàm người học và bộ kiểm tra; chạy `java learning/day05/CartMergeExercise.java` từ gốc project: exit 0, `All 31 checks passed.` Không thay đổi code bài làm hoặc expected results.

**Phần người học đã làm đúng:**

- Từ chối list/dòng/field null; kiểm ID dương và quantity trong [1, 9.999]. Các biểu thức `||` short-circuit nên null được kiểm trước unboxing.
- Dùng `Map<Integer,Integer>` với `LinkedHashMap` để lookup theo giá trị ID, cộng số lượng và giữ thứ tự key xuất hiện đầu; không dùng raw type hay Stream.
- Từ chối tổng theo từng sản phẩm vượt giới hạn; không clamp hoặc bỏ qua input sai.
- Tạo ArrayList và CartLine kết quả mới; không sửa input khi thành công/thất bại. Map và list cục bộ, không dùng chung giữa các lần gọi.
- Đọc thuật toán: thời gian kỳ vọng O(n+k), tương đương O(n) vì k <= n; bộ nhớ phụ O(k), với n là số dòng và k là số ID khác nhau. Đây là nhận xét của AI về code, **không phải câu trả lời lý thuyết đã nhận từ người học**.

**Góp ý nhỏ, không phải lỗi kết quả đã tái hiện:**

- Hiện `mergedMap.put(...)` chạy trước kiểm tổng. Khi tổng vượt 9.999, map cục bộ tạm chứa value không hợp lệ rồi hàm ném IllegalArgumentException. Map không thoát ra ngoài, input không đổi và không trả kết quả một phần nên hợp đồng quan sát được vẫn đúng. Tuy nhiên, chưa giữ invariant “map chỉ chứa tổng hợp lệ” tại mọi thời điểm như mục 6.2; nên tính tổng mới vào biến, kiểm giới hạn rồi mới put để diễn đạt invariant đúng hơn. Chưa sửa thay người học vì đây là review, không cần thay để bộ ca pass.
- Không có overflow int trong phép cộng hiện tại với giới hạn bài này: tổng cũ ở lần lặp tiếp theo tối đa 9.999, quantity vừa được validate tối đa 9.999, nên phép cộng tối đa 19.998. Nếu vượt giới hạn thì thoát ngay. Không cần thêm long chỉ để khớp một cách viết mẫu; đổi giới hạn về sau cần đánh giá lại.
- Comment TODO/gợi ý scaffold còn trong method dù đã có implementation; có thể dọn sau, không ảnh hưởng kết quả.

**Kết luận và phạm vi:**

- Bài code: đạt 31/31 ca được giao, chưa thấy lỗi kết quả theo hợp đồng; có góp ý nhỏ về thời điểm kiểm invariant nêu trên.
- Lý thuyết: chưa nhận câu trả lời mục 5; chưa xác nhận hiểu collection, thứ tự, null/unboxing và n/k thay người học.
- AI chỉ cập nhật review này và trạng thái; giữ nguyên code người học, source production, nhật ký và checkbox plan. Chưa thực hiện danh sách tích hợp mục 7 vì chưa đủ bằng chứng hiểu và yêu cầu hiện tại là kiểm tra bài.
- Không cần chạy Maven/DB/HTTP để review hàm Java thuần này; 31 checks không chứng minh tích hợp backend.
- Cả ngày: **chưa hoàn thành**. Việc tiếp theo: giải thích vì sao chọn LinkedHashMap thay Set/HashMap, vì sao null không bị unbox trước kiểm, và n/k cùng chi phí thời gian/bộ nhớ của bài.

### 10.8. Review lý thuyết và quyết định áp dụng — 2026-12-30

**Câu trả lời thực tế của người học cho 3 câu hỏi trong chat:**

1. HashMap không đảm bảo thứ tự duyệt; Set chỉ lưu phần tử không trùng và không ánh xạ như LinkedHashMap. **Đúng** cho lựa chọn collection của bài. AI bổ sung: LinkedHashMap mặc định giữ thứ tự chèn key đầu tiên; cập nhật value không chuyển vị trí key. Set không tự cộng quantity; Map nói chung không bảo đảm thứ tự, phải chọn implementation phù hợp.
2. Nếu quantity null thì không đánh giá `quantity <= 0`, tránh lỗi unboxing. **Đúng**: đây là short-circuit của `||`, không phải Java tự cho phép so sánh null với 0.
3. n là số CartLine, k là số ID khác nhau. **Đúng**. AI nhắc lại hệ quả: duyệt n dòng và k entry cho thời gian kỳ vọng O(n+k), thường viết O(n); map/output O(k). Người học đã xác định đúng n/k; phần giải thích chi phí này là bổ sung của AI, không ghi thành lời người học đã nói.

Ba câu hỏi đã dùng để review theo quy trình 3–5 câu của plan; không ghi rằng người học đã trả lời toàn bộ 5 câu ôn ở mục 5.

**Rà phần AI làm tiếp, không sửa production:**

- Đọc lại CartDto, OrderDto, CartMappingHelper và các đường save/update của CartServiceImpl; xem các test mapping hiện có trong [CartMappingHelperTest](../order-service/src/test/java/com/ecommerce/orderservice/helper/CartMappingHelperTest.java).
- CartDto nhận Set<OrderDto>, mapping giữ orderId, status, orderFee và các trường từng đơn; test hiện có kiểm giữ dòng/status và tách object mutable. Không có caller cùng hợp đồng List<CartLine> của bài trong các đường cart đã rà.
- Cộng các OrderDto chỉ theo productId sẽ cần quyết định mới về identity, trạng thái và giá của đơn. Không coi đó là áp dụng thuật toán tương đương; không đổi Set thành List, không thêm endpoint hoặc helper production không ai gọi.
- Kết luận phần tương tự trong phạm vi cart đã rà: **không cần mở rộng production**. Không tuyên bố đã audit toàn repo hoặc đã đối chiếu source remote trong phiên này.
- 31 ca kiểm tra đã bao phủ các biến thể bắt buộc của bài; chưa thấy thiếu case cần bổ sung sau lần review này. Không chạy lại bộ ca chỉ vì cập nhật Markdown, không chạy Maven/DB/HTTP vì không đổi source.

**Góp ý còn lại:** kiểm tổng trước put vẫn là cải thiện cách giữ invariant nội bộ được khuyến nghị ở mục 10.7. Với code hiện tại, tổng vượt giới hạn chỉ tồn tại tạm trong map cục bộ rồi hàm ném lỗi, không có vòng lặp tiếp theo hoặc kết quả không hợp lệ thoát ra ngoài. Review chấp nhận điểm này là góp ý không chặn hoàn thành, không sửa bài chỉ để ép giống mẫu. Các comment TODO còn lại cũng không ảnh hưởng kết quả. Không có diff source do AI để người học phải xác nhận thêm.

**Kết luận mới nhất:** bài code đạt 31/31 checks theo lần chạy ở mục 10.7; 3 câu hỏi review lý thuyết được trả lời đúng; phần tương tự đã rà và xác nhận không cần triển khai. **Hoàn thành ngày 05**, cập nhật đúng checkbox ngày 05 trong plan, không tick các ngày khác. Các ô chi tiết ở mục 7–8 được giữ như checklist ôn/chuẩn bị; kết luận dựa trên bằng chứng review này, không giả định đã hỏi từng ý trong checklist. Tích hợp DB/HTTP không thuộc thay đổi ngày này và chưa kiểm chứng; chuẩn hóa Java không tự ghi DB, giảm query hoặc bảo đảm tồn kho/concurrency/retry. Không commit/push/deploy hay tự làm ngày 06.

### 10.9. Đối chiếu repo mẫu, cải tiến và kiểm chứng ngày 01–05 — 2026-12-30

Người học yêu cầu mở rộng rà soát, chạy/test/sửa lỗi khi Docker đang bật và ưu tiên file tương ứng repo mẫu. Giữ tree hiện tại theo yêu cầu; không tạo thêm file source/test/tài liệu mới ở bước này. Kết luận “không cần mở rộng production” ở mục 10.8 nói về nối thuật toán gộp; lượt rà mở rộng này tìm được cải tiến bảo toàn thứ tự ở mapper, không thêm chức năng gộp đơn.

**Source remote đã đọc trực tiếp qua GitHub connector, nhánh mặc định main:**

| File ở repo mẫu | Blob SHA | Đối chiếu |
| --- | --- | --- |
| [CartMappingHelper](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/order-service/src/main/java/com/ecommerce/orderservice/helper/CartMappingHelper.java) | `5addb937f3093f6e89ca6d944f10aae12fc612f2` | Dùng toSet; chưa xử lý collection null hoặc giữ productId/quantity/status như local. |
| [CartServiceImpl](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/order-service/src/main/java/com/ecommerce/orderservice/service/impl/CartServiceImpl.java) | `8dfdd9cb495e41e009857d1ed0819fd6804491b9` | Không có mergeQuantities; local đã có ownership và tổng paging lấy từ repository, không chép đè bằng upstream. |
| [CartDto](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/order-service/src/main/java/com/ecommerce/orderservice/dto/order/CartDto.java) | `5ad817cc0d0cf7dd94cf06a31eb947e9492a3806` | Cùng dùng Set<OrderDto>; không đổi hợp đồng sang List. |
| [ProductService của promotion](https://github.com/hoangtien2k3/ecommerce-microservices/blob/main/promotion-service/src/main/java/com/ecommerce/promotion/service/ProductService.java) | `1aa1bdcd7ec695ed60034163ce81bffb4f3b5c1e` | Upstream chưa implements gateway interface local đã thêm ở ngày 3; không bỏ cải tiến DI hoặc tự thay luật xử lý ID. |

Đây là đối chiếu bốn file cụ thể, không phải đồng bộ/audit toàn repo hoặc xác nhận mọi service chưa học đều đúng.

**Cải tiến đã áp dụng:**

- [CartMappingHelper](../order-service/src/main/java/com/ecommerce/orderservice/helper/CartMappingHelper.java): hai chiều đổi `Collectors.toSet()` sang `Collectors.toCollection(LinkedHashSet::new)`. Giữ Set, copy phần tử và dữ liệu đã có; không cộng quantity, không đổi equality. Khi input có encounter order, output giữ thứ tự đó. HashSet/JPA không có cam kết thứ tự thì không tự có thứ tự bền vững từ DB; không thêm sort hoặc schema.
- [CartMappingHelperTest](../order-service/src/test/java/com/ecommerce/orderservice/helper/CartMappingHelperTest.java): bổ sung 3 test vào file hiện có. Hai test giữ thứ tự 30,10,20 ở cả hai chiều; một test giữ hai order khác ID nhưng cùng productId, mỗi đơn giữ quantity/status/giá riêng. Giữ các test và thay đổi sẵn có của người học.
- Kiểm chứng trước sửa: chạy 8 test mapping, 2 test thứ tự fail, thực nhận 20,10,30 thay vì 30,10,20. Đây là tái hiện mất encounter order trong mapper cũ, không phải bằng chứng DB đã hứa thứ tự.
- [smoke-native.ps1](../scripts/smoke-native.ps1): thêm GET cart sau tạo order; kiểm đúng một dòng và giữ orderId/productId/quantity/PENDING xuyên HTTP và DB. Dùng lại script runtime Docker/Native, không tạo script mới.
- Không sửa các bài Java tự làm ngày 01–05; không tạo helper gộp production không có caller, không gộp đơn đã lưu hoặc thêm service chưa làm.

**Kết quả kiểm chứng thực tế:**

1. Chạy lại Java thuần ngày 01–05 bằng JDK 21: lần lượt 9/9, 16/16, 11/11, 25/25 và 31/31, tổng 92 kiểm tra đạt. Không suy thành đã review đủ lý thuyết các ngày trước, không tick thêm ngày khác.
2. `mvn -o -pl product-service,order-service,promotion-service -am verify -DskipTests=false`: BUILD SUCCESS. Product 10, order 10 (8 mapping + 2 validation), promotion 4, common-core 7, common-spring 3; tổng 34 tests, failures/errors/skipped đều 0; đóng gói JAR ba service thành công.
3. Build image order từ source sửa bằng `docker compose --project-name ecommercee --env-file .local/docker/.env build order-service`, thành công. Dockerfile bỏ chạy test ở bước package; bằng chứng unit test là bước verify riêng phía trên.
4. `docker compose --project-name ecommercee --env-file .local/docker/.env up -d --no-deps --wait --wait-timeout 120 order-service`: chỉ recreate order-service, healthy; không xóa DB/volume hay restart toàn stack.
5. Sau recreate, chạy `powershell -NoProfile -ExecutionPolicy Bypass -File scripts/smoke-native.ps1 -Runtime Docker`: exit 0. Login/refresh/profile, tạo category/product/cart/order, giảm tồn 3→2, đọc lại cart giữ dữ liệu dòng, cancel và hoàn tồn 2→3; frontend login/static/proxy và logout đều qua.
6. Sau đó chạy cùng script với `-Runtime Docker -Full`: exit 0. Có thêm payment mô phỏng, Kafka chuyển event tới notification và thư xuất hiện ở Mailpit local. Không tiền thật/email ngoài; script tạo dữ liệu kiểm thử trong DB local.
7. `git diff --check` cho mapper, test và script không báo lỗi whitespace; chỉ nhắc LF/CRLF. Sandbox ban đầu không đọc được Maven cache/Docker Engine; sau thay quyền, các lệnh thực tế nêu trên đã chạy thành công, không suy từ lỗi sandbox thành lỗi project.

**Giới hạn và việc chưa làm:**

- Đây là kiểm chứng các case ngày 01–05 và smoke luồng hiện có, không phải audit mọi input/authorization/concurrency/retry hoặc toàn bộ service. Promotion DI/date mới kiểm unit/context tối thiểu, chưa gọi đủ các endpoint catalog từ promotion trên Docker.
- Maven vẫn nhắc dependency docker-java-api khai báo hai lần trong inventory-service; không chặn verify, chưa sửa vì ngoài phạm vi thay đổi ngày này. Warning dynamic Java agent của Mockito không làm test fail.
- Các vấn đề đã ghi trước về giá phía server, cập nhật tồn khi sửa đơn, lifecycle/cascade cần luật nghiệp vụ riêng; không tự mở rộng/khẳng định đã giải quyết.
- Giữ nguyên kết quả hoàn thành bài ngày 05 trước đó; phần cải tiến mới này do AI thực hiện và giải thích, chưa ghi nhận người học đã trả lời/hiểu diff mới. Không commit/push/deploy ra ngoài, không tự làm ngày 06. Stack Docker được để chạy.
