# Java Core + Java Backend — Kế hoạch 20 ngày

> **Repo mẫu chính do người học xác nhận ngày 2026-12-28:** https://github.com/hoangtien2k3/ecommerce-microservices.
> Khi đối chiếu bài học hoặc áp dụng vào project, dùng repo này làm nguồn tham khảo; project đang sửa vẫn là workspace Ecommercee của người học. Không tự đồng bộ upstream hay đổi stack local. Nếu chưa đọc được source remote tương ứng, nói rõ giới hạn thay vì khẳng định đã đối chiếu code.

> **Ưu tiên người học cập nhật ngày 2026-12-30:** hạn chế file thừa; ưu tiên sửa file hiện có, giữ cấu trúc tương ứng repo mẫu. Nếu thực sự cần thêm file/service, đối chiếu chức năng và vị trí trong repo mẫu trước; không thêm service chưa học chỉ để tăng phạm vi. Được chạy test và sửa lỗi các phần đã học ngày 01–05, kể cả kiểm chứng Docker local; không tự commit/push/deploy ra ngoài.

> **Học Core qua bài toán backend, không tách hai khóa.**
> Mỗi ngày: hiểu lý thuyết → tự làm **một** hàm/lớp hoặc một lát cắt đại diện →
> giải thích và kiểm chứng → AI sửa, hoàn thiện phần tương tự nếu cần.
> Kế hoạch này thay lịch cũ nhưng giữ tên file để các đường dẫn tiếp tục dùng được.

## 1. Mục tiêu, thời gian và phạm vi

- Giữ **20 ngày**, khung đã thống nhất khoảng **6 giờ/ngày = 120 giờ**, chưa tính nghỉ.
- Java Core được học trước trong từng bài toán, rồi mới nối vào Spring/SQL/HTTP.
- Chỉ có **1 bài code chính/ngày**, thường 45–60 phút. Test/case biên của bài đó là bằng chứng, không phải nhiều chức năng mới phải viết.
- Đọc code, dự đoán output và trả lời câu hỏi là phần học lý thuyết, không bắt bạn viết thêm nhiều bài code.
- Không bảo đảm đạt chuẩn tuyển dụng Junior trong 20 ngày. Ưu tiên hiểu và tự sửa được việc nhỏ.
- Nếu ngày nào chỉ có 2–3 giờ: ưu tiên lý thuyết, bài chính và review; hoãn phần mở rộng/giãn buổi. Không coi giảm giờ là vẫn chắc chắn xong cùng khối lượng trong 20 ngày.
- Chưa tick hoàn thành ngày nào chỉ vì đã cài công cụ.

### Khung một ngày, có thể chia hai phiên

| Việc | Phút |
| --- | ---: |
| Lý thuyết: Core 60 phút + backend 30 phút | 90 |
| Đọc và trace code thực tế | 30 |
| Một bài tự làm, gồm case kiểm tra | 60 |
| Giải thích lý thuyết và review bài | 30 |
| AI hoàn thiện phần lặp, giải thích diff | 60 |
| Chạy kiểm tra/tích hợp theo phạm vi | 45 |
| Ôn không nhìn tài liệu, dự đoán ví dụ | 30 |
| Nhật ký và lưu tiến độ/code | 15 |
| **Tổng** | **360** |

Thời gian AI/build/download không phải cam kết. Nếu chưa hiểu phần nền, dùng thời gian
mở rộng để học bù; không thêm framework để che lỗ hổng. Không phải ngồi đủ 6 giờ nếu
đã có bằng chứng đạt; ngược lại hết 6 giờ chưa đạt thì ghi việc còn thiếu.

### Dự án đang học

Java 21, Spring Boot 3.3.5, Maven 3.9.9, **MySQL 8.4**, JWT HS256 tự phát hành,
gateway WebFlux, service nghiệp vụ MVC/JPA, Kafka/Zipkin và frontend Next.js có sẵn.

Bám [Nappleee/Ecommercee](https://github.com/Nappleee/Ecommercee), dựa trên
[repo nền](https://github.com/hoangtien2k3/ecommerce-microservices);
**không chuyển sang PostgreSQL/Keycloak theo upstream mới**.

- [Catalog](./product-service/src/main/java/com/ecommerce/productservice/service/impl/ProductServiceImpl.java):
  CRUD và quantity đã có; học bằng đọc, test và sửa phần thiếu.
- [Order](./order-service/src/main/java/com/ecommerce/orderservice/service/impl/OrderServiceImpl.java):
  đã có ownership/count; không mặc định còn lỗi đã sửa.
- [Order entity](./order-service/src/main/java/com/ecommerce/orderservice/entity/Order.java):
  đối chiếu tiền tệ, snapshot và trạng thái theo code thật.
- [Auth](./auth-service/src/main/java/com/ecommerce/authservice/service/impl/AuthServiceImpl.java)
  và [Payment](./payment-service/src/main/java/com/ecommerce/paymentservice/service/impl/PaymentServiceImpl.java):
  tận dụng luồng có sẵn, không yêu cầu viết lại mọi thứ.
- [Môi trường](./LOCAL_SETUP.md) và [script kiểm tra/chạy](./scripts/dev.ps1).
  Kết quả lỗi Docker/WSL trước đây là lịch sử, phải kiểm tra lại trước buổi cần DB;
  không suy ra trạng thái máy hiện tại từ ghi chú cũ.

### P0 — phải ưu tiên

1. Core: types/method, OOP/interface, equality/immutability, collections/generics,
   exception/Optional, lambda/Stream, BigDecimal/time/I/O căn bản, test và concurrency căn bản.
2. Áp dụng vào catalog, giỏ/đơn, auth/ownership, tiền/tồn và payment mô phỏng trên nền code sẵn.
3. Một luồng mua hàng demo có đường lỗi, test và tài liệu; biết rõ giới hạn.

### P1 — mở rộng sau khi nền và luồng chính đã đạt

Kafka nâng cao, outbox/retry/DLQ, phục hồi crash đầy đủ, Redis, tối ưu tải lớn,
promotion, đơn đa dòng viết lại, chuyển ownership tồn kho sang inventory.
Không ép các mục này thành điều kiện tốt nghiệp chỉ để giữ mọi mục của lịch cũ.

Code hiện tại order gọi product để trừ quantity; trong phạm vi này chọn **product-service
làm nguồn tồn chính**, không trừ đồng thời ở inventory. Payment chỉ mô phỏng, không thu tiền thật.
Không tự deploy, publish, commit/push hay sửa Windows chỉ vì đang làm bài học.

## 2. Hai câu lệnh dùng hằng ngày

“Script” dưới đây là **prompt gửi trong chat cho AI**, không phải mã chạy nền.
Markdown không tự thực thi, không lập lịch và không tự biết bạn đã làm xong.
Trong phiên dự án này có thể dùng câu ngắn; ở phiên mới nên dùng bản đầy đủ có tên file plan.

### A. Chuẩn bị ngày học

Câu ngắn:

```text
Tôi bắt đầu làm ngày 01, hãy chuẩn bị theo JAVA_BACKEND_20_DAYS.md.
```

Bản đầy đủ, thay NN bằng 01–20:

```text
Tôi bắt đầu làm ngày NN, hãy chuẩn bị theo JAVA_BACKEND_20_DAYS.md.
Đọc mục ngày NN và code hiện tại trước khi soạn.
Tạo learning/DAY_NN.md theo learning/LESSON_TEMPLATE.md.
Tôi muốn nắm chắc lý thuyết: giải thích khái niệm, vì sao cần, cơ chế,
ví dụ nhỏ có output và trace, phản ví dụ, lỗi thường gặp và liên hệ code thật.
Chọn đúng MỘT bài code đại diện 45–60 phút, có input/output, invariant và case kiểm tra.
Tôi tự làm một hàm/lớp hoặc lát cắt, không viết toàn bộ các chức năng lặp lại.
Chỉ đưa chữ ký/pseudocode/gợi ý tăng dần, chưa đưa lời giải hoàn chỉnh của bài chính.
Ghi đường dẫn dự kiến tôi làm và phần AI sẽ làm tiếp, kèm tiêu chí hoàn thành.
Tạo/cập nhật tài liệu và khung bài tập Java/test trong learning theo yêu cầu mặc định của tôi; để TODO phần tự làm, không đưa lời giải hoặc sửa source production.
Nếu file ngày đã tồn tại, giữ bài làm/ghi chú/kết quả review, cập nhật phần thiếu.
```

### B. Hoàn thành bài và giao AI làm tiếp

Câu ngắn:

```text
Tôi hoàn thành bài tập ngày 01, hãy review và làm tiếp theo JAVA_BACKEND_20_DAYS.md.
Bài tôi làm ở: <đường dẫn file hoặc diff>
Kết quả chạy: <test/request/output>
```

Bản đầy đủ:

```text
Tôi hoàn thành bài tập ngày NN theo learning/DAY_NN.md.
Bài tôi làm ở:
Kết quả test/request/output:
Điều tôi hiểu / còn vướng:
Hãy đọc bài thực tế, review correctness và lý thuyết, chạy kiểm tra phù hợp.
Nếu sai, giải thích nguyên nhân rồi sửa trong phạm vi bài; ghi rõ diff để tôi học.
Nếu thiếu bằng chứng hiểu, hỏi ngắn 3–5 câu hoặc dùng câu trả lời đã có trong phiên;
không giao thêm một bài code lớn.
Khi bài và phần giải thích đã đạt, tự động triển khai các hàm/chức năng tương tự
đã ghi ở mục AI làm tiếp nếu thực sự cần; tôi chỉ tự làm một ví dụ đại diện.
Không cần hỏi lại từng DTO/mapping/test/guard tương đương trong phạm vi đó.
Giải thích phần nào tôi làm, phần nào AI sửa/mở rộng, và vì sao cần thay đổi.
Không sinh code trùng, không làm trước ngày tiếp theo, không đổi hợp đồng tùy tiện.
Cập nhật review, kết quả chạy và tiến độ trong learning/DAY_NN.md và checkbox plan
chỉ khi đủ bằng chứng. Không tự commit/push/deploy.
```

Nếu chỉ nhắn “hoàn thành” mà không ghi ngày, dùng ngày đang học được xác định rõ
trong phiên/tài liệu; nếu còn nhiều khả năng thì hỏi đúng ngày, không đoán theo mtime.

### C. Khi chỉ muốn giải thích

```text
Tôi chưa hiểu <khái niệm> ở ngày NN.
Hãy giải thích từ nền tảng, dùng ví dụ nhỏ khác bài chính, trace từng bước,
cho tôi dự đoán output rồi phản hồi. Chưa code thay bài của tôi.
```

## 3. Quy trình tạo bài học và review

### Khi nhận “bắt đầu ngày A, hãy chuẩn bị”

1. Chuẩn hóa A thành 01–20; đọc mục ngày và kiểm tra dependency kiến thức của ngày trước.
2. Tạo `learning/DAY_NN.md` từ [mẫu bài học](./learning/LESSON_TEMPLATE.md).
   Không chỉ copy nguyên vài gạch đầu dòng của plan; phải soạn **bài lý thuyết thực sự**.
3. Mỗi khái niệm quan trọng có: định nghĩa dễ hiểu → lý do dùng → cơ chế →
   ví dụ nhỏ/output/trace → phản ví dụ/lỗi thường gặp → liên hệ dự án.
4. Giải thích thuật ngữ trước khi dùng; phân biệt Java thuần với hành vi do Spring/JPA tạo.
   Java Core không bị phụ thuộc vào Docker; bài DB thì không được tuyên bố chạy bằng mock.
5. Chọn **một bài chính** cụ thể từ ngày đó, không để lựa chọn “hoặc” mơ hồ trong tài liệu.
   Có signature/hợp đồng, nơi làm, dữ liệu mẫu, output, 3–5 ca biên/lỗi, gợi ý ba mức.
6. Ví dụ lý thuyết dùng tình huống khác hoặc đơn giản hơn; không chép luôn đáp án bài chính.
   Theo yêu cầu người học từ ngày 02: mặc định tạo scaffold Java/test phù hợp trong learning cho các ngày sau, để TODO phần tự làm; không viết lời giải, không sửa source production. Giữ nguyên bài làm đã có, không ghi đè. Ghi rõ bộ kiểm tra do AI cung cấp, không tính là phần người học tự viết.
7. Ghi danh sách phần tương tự AI dự kiến làm sau review, phân biệt với luật mới.
   Chưa sửa source, chưa tick hoàn thành, chưa làm trước ngày sau.

### Khi nhận “hoàn thành bài tập”

1. Đọc code/diff/bằng chứng thật; không mặc định lời báo “xong” là bài đã đúng.
2. Review input, output, invariant, case biên; chạy test/lệnh phù hợp.
3. Sửa lỗi thuộc bài đã được giao khi cần và giải thích; giữ rõ dấu vết bài ban đầu
   và phần AI sửa trong tài liệu, không biến code AI thành bài tự làm của người học.
4. Kiểm tra hiểu qua 3–5 câu ngắn hoặc câu trả lời đã có: giải thích cơ chế, trace output,
   nêu một phản ví dụ. **Không yêu cầu thêm bài code mới cho cùng ngày.**
5. Khi đã có bằng chứng bài đúng và hiểu: tự làm các phần tương tự đã thống nhất,
   không xin phép lại từng thao tác lặp. Ví dụ: người học tự làm guard quantity cho một
   đường đi; AI rà và áp dụng vào các đường đi cùng luật nếu cần.
6. Nếu phần mở rộng cần luật mới, thay schema lớn hoặc có tác động khác: giải thích
   sự khác biệt, không giả vờ đó là sao chép tương đương. Không tự thêm tính năng không cần.
7. Chạy kiểm tra sau thay đổi, ghi kết quả; test không chạy được thì ghi blocker.
   Tài liệu phân biệt **bài người học đạt** và **tích hợp dự án đã kiểm chứng**.
8. Chỉ tick ngày trong plan khi phần lý thuyết/bài chính đã đạt và phần AI cần thiết
   được hoàn thiện hoặc xác nhận không cần làm, với kiểm tra phù hợp không còn blocker bắt buộc.
   Nếu Docker/test tích hợp bắt buộc chưa chạy: chưa tick ngày, nhưng giữ ghi nhận bài Core đã đạt.

**Không làm hết từ đầu:** nếu người học chưa thử thì gợi ý, không đưa full solution.
Nếu bài đã đúng và không có phần tương tự cần bổ sung, ghi “Không cần mở rộng” thay vì sinh thêm code.
Việc AI bắt đầu là do tin nhắn của bạn trong một phiên hoạt động, không có automation nền.

### Giữ tiến độ qua phiên

- Plan giữ checkbox 20 ngày; mỗi bài giữ ngày học, trạng thái và nhật ký riêng.
- Trạng thái: Chưa bắt đầu → Đã chuẩn bị → Đang làm → Chờ review → Cần củng cố /
  Bài đã đạt, chờ tích hợp → Hoàn thành.
- Ghi file/hàm người học làm, phần AI thay, câu lý thuyết đã trả lời, lệnh/kết quả.
- Không xóa ghi chú/bài làm khi chuẩn bị lại một ngày; không ghi đè file có nội dung riêng.
- Chủ động giữ commit/push do bạn làm hoặc yêu cầu rõ; lịch sử chat không thay backup Git.

## 4. Lịch học tích hợp 20 ngày

Mỗi ngày đi từ Core tới backend. Bài sau tận dụng code/nguyên lý bài trước.
Các mục dưới đây là phạm vi; tài liệu ngày phải triển khai lý thuyết chi tiết hơn.

## Ngày 01: Kiểu dữ liệu và method → đọc luồng một API

- [ ] **Hoàn thành ngày 01** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Primitive/reference, toán tử, if/loop, method, scope, ép kiểu và overflow. Java luôn pass-by-value; thay biến tham chiếu khác sửa object mà nó trỏ tới.
- **Áp dụng backend:** HTTP request đi qua controller → service → repository; build xanh khác startup/API thành công. Học đọc luồng có sẵn, chưa phải viết full API.
- **Một bài tự làm:** Viết một hàm classifyQuantity(requested, available) trả INVALID, INSUFFICIENT hoặc ACCEPTED theo hợp đồng; chưa cần Spring/DB.
- **Ví dụ / ca kiểm tra:** (0,5) → INVALID; (-1,5) → INVALID; (6,5) → INSUFFICIENT; (5,5) → ACCEPTED; stock âm là input sai. Không so sánh bằng phép trừ dễ overflow.
- **AI làm tiếp sau khi bài đạt:** Trace một request sản phẩm và chuẩn hóa các guard quantity tương tự ở vị trí cần; stock=0 vẫn hợp lệ, không sao chép luật quantity mua sang quantity tồn.
- **Tiêu chí lý thuyết và thực hành:** Tự dự đoán nhánh chạy; giải thích pass-by-value bằng ví dụ; phân biệt test Java, trang HTML trả 200 và backend hoạt động.

## Ngày 02: Encapsulation và constructor → validation nghiệp vụ

- [ ] **Hoàn thành ngày 02** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Class/object, this, private/public, constructor, static/instance, final; invariant và composition. Getter/setter không tự bảo vệ trạng thái hợp lệ.
- **Áp dụng backend:** Bean Validation kiểm tra request; service/domain bảo vệ luật ngay cả khi được gọi ngoài HTTP. DTO khác entity; không nhét mọi luật vào controller.
- **Một bài tự làm:** Viết một CartLine nhỏ bảo vệ productId, unitPriceVnd và quantity hợp lệ lúc tạo/cập nhật. Dùng long giá VND nguyên trước, BigDecimal học ngày 9.
- **Ví dụ / ca kiểm tra:** Thiếu productId, giá âm hoặc quantity<=0 → từ chối; cập nhật bị từ chối không để object ở trạng thái dở. Tên sản phẩm rỗng là ví dụ validation khác, không phải bài nộp thứ hai.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện mapping/guard tương tự nếu cần và kiểm tra nơi gọi; không tạo entity/model production trùng chỉ vì bài tập.
- **Tiêu chí lý thuyết và thực hành:** Giải thích vì sao setter công khai chấp nhận mọi giá trị làm mất encapsulation; chỉ ra field nào người dùng được phép đổi.

## Ngày 03: Interface và đa hình → Spring dependency injection

- [ ] **Hoàn thành ngày 03** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Interface/abstract class, overload/override, dynamic dispatch; implementation phải giữ hợp đồng. Ưu tiên composition, không học pattern bằng cách thêm lớp không cần.
- **Áp dụng backend:** Spring quản lý bean; constructor injection làm dependency rõ và thay được bằng fake/mock khi test service. Java new và Spring tạo bean không đồng nghĩa.
- **Một bài tự làm:** Viết một implementation DiscountPolicy giảm cố định có giới hạn, được gọi qua interface; chỉ nộp một chiến lược.
- **Ví dụ / ca kiểm tra:** Tổng 100000, giảm 20000 → 80000; giảm không vượt tổng; input âm bị từ chối. Giải thích method được dispatch, không viết tất cả loại khuyến mãi.
- **AI làm tiếp sau khi bài đạt:** Thêm implementation/caller tương đương khi thực sự cần; nối DI theo style repo, không xây framework strategy mới.
- **Tiêu chí lý thuyết và thực hành:** Tự phân biệt overload/override và giải thích vì sao một service có thể unit test bằng dependency giả mà không cần DB.

## Ngày 04: Equality và immutability → DTO, entity và snapshot

- [ ] **Hoàn thành ngày 04** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** ==/equals/hashCode, String bất biến, final reference không làm object bất biến; shallow/deep copy và defensive copy. Record không tự deep-immutable.
- **Áp dụng backend:** DTO phục vụ hợp đồng; entity phục vụ lưu trữ. Snapshot cần không bị đổi theo object gốc; equality của value object khác vấn đề identity/lifecycle của JPA entity.
- **Một bài tự làm:** Viết một ProductKey bất biến, equals/hashCode theo ID, có ví dụ kiểm chứng dùng làm key; không tự cài HashMap.
- **Ví dụ / ca kiểm tra:** Hai instance cùng ID equals và cùng hash; khác ID phân biệt; key không thay sau insert. Giải thích thêm vì sao copy list chứa object mutable chưa là deep copy.
- **AI làm tiếp sau khi bài đạt:** Bổ sung equality/defensive copy tương tự ở value object cần thiết; không sinh equals/hashCode trên mọi field entity một cách máy móc.
- **Tiêu chí lý thuyết và thực hành:** Bạn dự đoán được lỗi khi key mutable đổi hashCode và phân biệt value object, DTO, entity.

## Ngày 05: List/Set/Map và generics → gộp giỏ hàng

- [x] **Hoàn thành ngày 05** — review ngày 2026-12-30: bài code 31/31 checks; 3 câu lý thuyết đúng; không gộp các đơn đã lưu. Rà mở rộng sau đó: mapper giữ encounter order, verify 34 tests và Docker smoke Core/Full đạt; xem [bằng chứng ngày 05](./learning/DAY_05.md), mục 10.9. Chưa xác nhận người học đã hiểu diff mở rộng này.
- **Java Core cần hiểu:** Array/List/Set/Map, LinkedHashMap và thứ tự; generic type thay raw type. Lookup HashMap trung bình O(1), không bảo đảm mọi trường hợp; phân tích O(n)/O(k).
- **Áp dụng backend:** Request giỏ có thể chứa dòng trùng productId. Chuẩn hóa input là một nghiệp vụ có hợp đồng, không tự cập nhật DB chỉ vì đã gộp ở Java.
- **Một bài tự làm:** Viết một mergeQuantities bằng Map; chọn giữ thứ tự xuất hiện đầu hay không; dùng vòng lặp trước Stream.
- **Ví dụ / ca kiểm tra:** [(A,2),(B,1),(A,3)] → [(A,5),(B,1)]; rỗng → rỗng; quantity sai/vượt giới hạn bị chặn; không sửa list input ngoài ý muốn.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện call site, mapping và test biến thể cùng luật; không bắt bạn viết lại thuật toán cho từng service.
- **Tiêu chí lý thuyết và thực hành:** Tự chọn được collection và giải thích vì sao Set không cộng quantity; biết phân biệt tối ưu trong bộ nhớ với query DB.

## Ngày 06: Generic method và Comparator → sort/phân trang

- [ ] **Hoàn thành ngày 06** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Type parameter, bounded generic, wildcard ở ví dụ đơn giản, Comparable/Comparator và tie-breaker. Không dùng phép trừ để so sánh số có thể overflow.
- **Áp dụng backend:** Page phải sort ổn định, giới hạn size và count đúng bộ lọc. Chưa tải toàn bảng lên Java để thay pagination DB; phần query được minh họa và áp dụng sau.
- **Một bài tự làm:** Viết một generic method findBest(List, Comparator) với hợp đồng input không rỗng; dùng Product mẫu để chọn giá rẻ nhất.
- **Ví dụ / ca kiểm tra:** [A:200000,B:100000] → B; giá bằng dùng tie-breaker ID nếu hợp đồng yêu cầu; rỗng/không hợp lệ được xử lý rõ.
- **AI làm tiếp sau khi bài đạt:** Thêm comparator/caller tương tự; đối chiếu paging repo, kiểm tra totalElements và field sort cho phép. Không giả định order còn lỗi count cũ.
- **Tiêu chí lý thuyết và thực hành:** Giải thích type safety, thứ tự tự nhiên so với comparator; với 25 dòng size10, trang cuối5 vẫn total25.

## Ngày 07: Exception và Optional → lookup và lỗi API

- [ ] **Hoàn thành ngày 07** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Checked/unchecked, throw/throws, catch/finally, try-with-resources, giữ cause; Optional cho vắng mặt bình thường, không thay mọi null/lỗi.
- **Áp dụng backend:** Lookup không có dữ liệu khác request sai và lỗi DB. Exception handler chuyển nguyên nhân thành HTTP 400/404/409/500 đúng hợp đồng, không catch tất cả thành 404.
- **Một bài tự làm:** Viết một hàm findProductById trên danh sách: Optional khi không tồn tại, exception khi ID/input không hợp lệ; cùng một bài lookup.
- **Ví dụ / ca kiểm tra:** ID có → present; không có → empty; ID sai → lỗi rõ. Lỗi hạ tầng không được giả thành empty hoặc kết quả thành công.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện lookup/exception mapping tương tự nếu cùng ngữ nghĩa, tái sử dụng handler có sẵn và bổ sung test HTTP liên quan.
- **Tiêu chí lý thuyết và thực hành:** Phân biệt được tình huống nào trả Optional, tình huống nào ném exception; đọc stack trace và giải thích vì sao get tùy tiện không giải quyết lỗi.

## Ngày 08: Lambda và Stream → lọc/mapping catalog

- [ ] **Hoàn thành ngày 08** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Predicate/Function/Consumer/Supplier, method reference; filter/map/collect/reduce, lazy/terminal operation. Tránh side effect, không mặc định parallelStream nhanh hơn.
- **Áp dụng backend:** Mapping dữ liệu DB sang DTO phải không vô tình sửa entity hoặc giấu HTTP call trong pipeline; distinct phụ thuộc equality chứ không tự hiểu cùng ID.
- **Một bài tự làm:** Viết một pipeline lọc sản phẩm theo giá, map sang DTO và sort ổn định; chỉ nộp một hàm, giải thích bằng lời phương án vòng lặp.
- **Ví dụ / ca kiểm tra:** Ngưỡng100000, sort giá rồi ID; input rỗng an toàn; object gốc không bị sửa; không dùng peek để thay nghiệp vụ.
- **AI làm tiếp sau khi bài đạt:** Áp dụng mapping/filter cùng mẫu ở nơi cần; không refactor hàng loạt code sang Stream hoặc đổi pagination DB thành lọc trong RAM.
- **Tiêu chí lý thuyết và thực hành:** Bạn trace được pipeline và lúc thực thi, phân biệt map/filter, biết khi nào vòng lặp rõ hơn.

## Ngày 09: BigDecimal → tổng tiền và dữ liệu đơn

- [ ] **Hoàn thành ngày 09** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Khởi tạo BigDecimal từ chuỗi; scale/rounding, equals/compareTo, phép chia có quy tắc. Tiền đi cùng đơn vị và điểm làm tròn rõ.
- **Áp dụng backend:** Tổng do server tính, không tin amount client; DTO/entity/MySQL DECIMAL phải đồng bộ nếu đổi Double. Snapshot giá không đổi theo catalog.
- **Một bài tự làm:** Viết một calculatePayable cho một tổng/giỏ mẫu và một giảm giá cố định có giới hạn. Một bài tính tiền, chưa bắt viết toàn checkout.
- **Ví dụ / ca kiểm tra:** Bài có2 số lẻ: 0.10×3=0.30; input âm bị chặn; giảm không vượt tổng. VND nguyên có quy tắc làm tròn được ghi rõ.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện phép tính/mapping cùng quy tắc, lập và áp dụng thay đổi DTO/entity/schema đồng bộ khi có test; không sửa một field đơn lẻ rồi coi xong.
- **Tiêu chí lý thuyết và thực hành:** Giải thích vì sao không dùng new BigDecimal(double), 1.0/1.00 equals khác compareTo và dữ liệu client nào không đáng tin.

## Ngày 10: JUnit và debug → checkpoint Core trong service

- [ ] **Hoàn thành ngày 10** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Arrange–act–assert, boundary/exception/regression test; breakpoint và stack trace. Ôn types/OOP/equality/collections/generics/exceptions/Stream/BigDecimal.
- **Áp dụng backend:** Core đúng trong ví dụ phải dùng được bên trong service; unit test không cần kéo cả DB/HTTP lên, nhưng cũng không chứng minh tích hợp đúng.
- **Một bài tự làm:** Viết một buildCartSummary sử dụng model có sẵn, gộp quantity/tính tổng/trả snapshot theo hợp đồng; test là bằng chứng của cùng bài, không là bài thứ hai.
- **Ví dụ / ca kiểm tra:** Rỗng, dòng trùng, quantity sai, tiền thập phân; cố ý phá một dòng để test đỏ. Không dựng app/framework mới.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện utility/mapping/test biến thể cùng mẫu chỉ sau review; chuẩn bị bước lưu trữ và giữ code tự làm có thể xem lại.
- **Tiêu chí lý thuyết và thực hành:** Giải thích tối thiểu8/10 câu Core bằng lời mình kèm ví dụ; tự làm bài và đọc được test lỗi. Chưa đạt thì học bù, không dùng annotation để che lỗ hổng.

## Ngày 11: SQL, JPA và transaction → dữ liệu không lưu nửa chừng

- [ ] **Hoàn thành ngày 11** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Ôn object reference/equality/exception; hiểu persistence context và dirty checking không phải phép thuật. Transaction có ranh giới và rollback rule.
- **Áp dụng backend:** SELECT/JOIN/GROUP BY, PK/FK/constraint, MySQL query có tham số; migration theo thứ tự. Auth migration phải chạy trên DB trống, không dựa vào bảng có sẵn.
- **Một bài tự làm:** Chọn một bài theo chỗ còn thiếu: query LEFT JOIN đếm sản phẩm mỗi danh mục; hoặc test rollback một thao tác hai thay đổi trong cùng DB. Chỉ chọn một bài chính khi chuẩn bị.
- **Ví dụ / ca kiểm tra:** Danh mục rỗng có count0; hoặc lỗi bước hai không để lại dữ liệu bước một. Phần còn lại do AI chuẩn bị và minh họa, không đẩy thành bài bắt buộc khác.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện migration/seed/repository/test tương tự và kiểm chứng DB trống; không tắt Liquibase hay sửa migration đã áp dụng tùy tiện.
- **Tiêu chí lý thuyết và thực hành:** Bạn giải thích được JOIN, transaction boundary, checked exception/rollback và vì sao DB test thật khác mock.

## Ngày 12: java.time và I/O → hạn dùng và dữ liệu cấu hình

- [ ] **Hoàn thành ngày 12** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Instant/LocalDateTime/ZoneId/Clock, Duration; Path/Files/UTF-8 và try-with-resources. Clock truyền vào giúp test thời gian, không gọi now rải rác.
- **Áp dụng backend:** Refresh token/đơn pending có hạn; so sánh giờ local sai gây hết hạn nhầm. Đọc file/config là tương tác I/O có lỗi, không có nghĩa tự viết parser/serialization framework.
- **Một bài tự làm:** Viết một isExpired(expiresAt, Clock) theo hợp đồng now>=expiresAt là hết hạn; một hàm và test dùng Clock cố định. I/O học qua ví dụ khác, không thêm bài nộp.
- **Ví dụ / ca kiểm tra:** Trước hạn → false; đúng hạn/sau hạn → true; input thiếu xử lý rõ. Hiển thị Asia/Ho_Chi_Minh không làm đổi Instant.
- **AI làm tiếp sau khi bài đạt:** Thay kiểm tra thời gian tương đương khi cần và thêm test; cấu hình/đọc file dùng API thư viện, không viết lại cơ chế bảo mật.
- **Tiêu chí lý thuyết và thực hành:** Bạn phân biệt thời điểm tuyệt đối/giờ hiển thị, giải thích vì sao test không cần sleep và biết nơi đóng tài nguyên.

## Ngày 13: HTTP validation, DTO → hoàn thiện một CRUD

- [ ] **Hoàn thành ngày 13** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Áp dụng encapsulation, mapping, exception và immutability; allowlist field, không copy mọi property của request vào entity.
- **Áp dụng backend:** Controller/service/repository, Bean Validation và lỗi có nghĩa; cập nhật không sửa ID/quyền sở hữu; pagination count dùng cùng bộ lọc/quyền.
- **Một bài tự làm:** Tự làm hoặc regression test một cập nhật sản phẩm: kiểm tra category và field được phép; không viết lại controller đã có.
- **Ví dụ / ca kiểm tra:** ID không đổi; category không tồn tại bị từ chối; input sai không ghi nửa dữ liệu; null/trường vắng có nghĩa rõ theo PUT/PATCH đã chọn.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện CRUD danh mục, DTO/mapping/validation/paging tương tự; kiểm tra caller frontend khi hợp đồng đổi.
- **Tiêu chí lý thuyết và thực hành:** Giải thích tại sao luật nghiệp vụ không chỉ nằm ở frontend, DTO khác entity và copyProperties không tự hiểu quyền.

## Ngày 14: Interface bảo mật và identity → đăng nhập/quyền sở hữu

- [ ] **Hoàn thành ngày 14** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Ôn interface, equality, exception và thời gian. Dùng PasswordEncoder/JWT decoder chuẩn; không tự thiết kế thuật toán hash/chữ ký.
- **Áp dụng backend:** JWT HS256 hiện có: issuer/exp/token_type/roles; authentication khác authorization/ownership. Public signup không tự cấp ADMIN; unique constraint ngăn đăng ký đồng thời trùng.
- **Một bài tự làm:** Viết một ownership guard hoặc regression test trên một API order/cart có sẵn; nộp một lát cắt đại diện.
- **Ví dụ / ca kiểm tra:** Không token →401; thiếu quyền →403 theo hợp đồng; A không đọc/sửa đơn B; body giả userId không đổi danh tính; access/refresh không dùng lẫn.
- **AI làm tiếp sau khi bài đạt:** Nhân rộng guard/test tương tự; rà signup, constraint và mapping roles giữa gateway/service; không thêm Keycloak mới.
- **Tiêu chí lý thuyết và thực hành:** Bạn phân biệt danh tính/quyền/chủ sở hữu; giải thích logout thu hồi gì và JWT có chữ ký không đồng nghĩa nội dung bí mật.

## Ngày 15: Enum và state machine → giỏ, đơn và snapshot

- [ ] **Hoàn thành ngày 15** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Enum, điều kiện chuyển trạng thái, invariant; áp dụng Map/BigDecimal/defensive copy đã học. Chuyển trạng thái phải kiểm tra luật, không setter tùy ý.
- **Áp dụng backend:** Giỏ là ý định mua; đơn lưu giá lúc mua và server quyết định tổng/status. Giữ mô hình đơn hiện có nếu đủ demo.
- **Một bài tự làm:** Viết một rule chuyển trạng thái order; hoặc hàm tạo snapshot một dòng nếu cần củng cố immutability. Chỉ chọn một bài chính.
- **Ví dụ / ca kiểm tra:** CANCELLED không tự sang PAID; giá A=100000×2 lưu200000, sau tăng giá đơn cũ không đổi; client không tự báo PAID.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện mapping/trạng thái/thao tác giỏ tương tự; đồng bộ money fields khi cần, không ép viết lại toàn bộ đơn đa dòng.
- **Tiêu chí lý thuyết và thực hành:** Bạn giải thích invariant và nguồn giá/trạng thái, nhận ra tham chiếu tới object mutable chưa là snapshot.

## Ngày 16: Concurrency Java → tranh mua món cuối ở DB

- [ ] **Hoàn thành ngày 16** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Thread/shared mutable state/race; synchronized/AtomicInteger trong một JVM. Không đồng nhất thread-safe trong RAM với đúng giữa nhiều instance.
- **Áp dụng backend:** MySQL atomic update có điều kiện/locking và transaction isolation. Product đang là nguồn tồn chính, không ghi tồn thêm ở inventory.
- **Một bài tự làm:** Viết atomic decrement có điều kiện ở product; nếu code đã có, làm integration test tái hiện hai request tranh stock1 và sửa lỗi được chứng minh.
- **Ví dụ / ca kiểm tra:** Hai request mua1 từ stock1 → chỉ một thành công, stock0; quantity âm bị chặn; retry/reservation được AI hoàn thiện ở cùng hợp đồng.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện reservation/release và test lặp khi cần; không dùng synchronized như cách bảo vệ toàn bộ hệ thống nhiều JVM.
- **Tiêu chí lý thuyết và thực hành:** Bạn giải thích race condition, local lock/DB lock và vì sao @Transactional chưa tự ngăn mọi lỗi cạnh tranh.

## Ngày 17: Exception và trạng thái bền vững → checkout/payment retry

- [ ] **Hoàn thành ngày 17** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Ôn exception giữ nguyên nhân, value key bất biến, equality và state machine. Idempotency không chỉ là cache Set/Map trong RAM.
- **Áp dụng backend:** Transaction local không bao phủ HTTP; timeout chưa biết kết quả. Compensation khác rollback; key theo user/nội dung và constraint bảo vệ request đồng thời.
- **Một bài tự làm:** Chọn một: nhánh bù khi save order lỗi sau giữ hàng; hoặc rule/test payment cùng key trả lại cùng kết quả. Một bài chính, không làm cả hai từ đầu.
- **Ví dụ / ca kiểm tra:** Save lỗi → giải phóng đúng reservation/đối soát; cùng key+cùng nội dung không payment trùng; cùng key khác nội dung bị chặn. Payment chỉ mô phỏng.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện nhánh/wiring tương tự và mock SUCCESS/FAILED; giải thích phần logic mới trước khi làm, không giấu vào 'boilerplate'.
- **Tiêu chí lý thuyết và thực hành:** Bạn mô tả đường thành công/lỗi, định danh retry, quyền user và cách phục hồi sau restart; không tuyên bố transaction phân tán tự có.

## Ngày 18: Set/Map và event contract → thông báo chống trùng

- [ ] **Hoàn thành ngày 18** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Ôn equality/immutable event/collections; Set trong RAM chỉ minh họa, không là dedup bền vững. EventId khác orderId.
- **Áp dụng backend:** Kafka producer/consumer có thể giao lại; ghi processed-event và thông báo cùng transaction DB. DB commit/Kafka lỗi cần outbox nếu muốn phục hồi đáng tin hơn.
- **Một bài tự làm:** Viết một handler lưu thông báo một lần theo eventId hoặc regression test cho handler có sẵn; không viết Kafka framework.
- **Ví dụ / ca kiểm tra:** E1,E1 → một thông báo; cùng order nhưng loại event khác không bị xóa nhầm. Restart phải giữ dedup nếu công bố đã hỗ trợ.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện consumer/test biến thể khi cần. Outbox, publisher retry, DLQ là mở rộng sau Core/luồng chính; nếu chưa làm phải ghi rõ giới hạn, không gọi exactly-once.
- **Tiêu chí lý thuyết và thực hành:** Bạn giải thích giới hạn demo, trường hợp event trùng và điều gì xảy ra nếu đánh dấu processed trước khi lưu thông báo.

## Ngày 19: Test và đọc lỗi → tích hợp, log, Docker/CI

- [ ] **Hoàn thành ngày 19** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Unit/integration/smoke test; đọc stack trace, breakpoint, core data contract và mapping. Một assertion đúng phải kiểm tra hành vi quan trọng.
- **Áp dụng backend:** MySQL thật/migration, correlation ID/timeout; image/container/network/volume và config build-time/runtime; CI kiểm source học.
- **Một bài tự làm:** Chọn một integration test cho rule đã học ở ngày13–17, hoặc sửa một bug Core còn yếu kèm regression test nếu chưa qua gate. Chỉ một bài chính.
- **Ví dụ / ca kiểm tra:** DB trống áp dụng schema, đường thành công/lỗi smoke test có bằng chứng; localhost trong container không là host; không xóa volume người dùng để thử.
- **AI làm tiếp sau khi bài đạt:** Hoàn thiện test, log/timeout, API collection, Compose/CI và tài liệu tương tự. Không tự deploy/publish và không công bố test chưa chạy.
- **Tiêu chí lý thuyết và thực hành:** Phân biệt được điều test chứng minh/chưa chứng minh, tìm được bước lỗi và có cách dựng lại môi trường.

## Ngày 20: Ôn Core trong dự án → demo và task độc lập

- [ ] **Hoàn thành ngày 20** — chỉ tick theo quy trình review.
- **Java Core cần hiểu:** Ôn types/pass-by-value, OOP/interface, equality/immutability, collections/generics, exception, Stream, money/time, tests/concurrency. Ưu tiên giải thích ví dụ hơn đọc định nghĩa.
- **Áp dụng backend:** Demo phần MVP thực sự hoàn thành, ghi giới hạn; chọn một thay đổi mới có thể kiểm chứng. Số service/dòng AI viết không đo hiểu biết.
- **Một bài tự làm:** Tự làm một thay đổi nhỏ mới bằng Java Core trong dự án kèm test, không xem lời giải; phần demo là trình bày bài đã có, không thêm app mới.
- **Ví dụ / ca kiểm tra:** Ví dụ thêm giới hạn quantity hoặc comparator/filter hợp lệ; làm đúng case biên. Nêu rõ phần nào chạy thật, mock, chưa kiểm chứng.
- **AI làm tiếp sau khi bài đạt:** Review, hoàn thiện mapping/test/tài liệu lặp; tổng kết bài học bù. Không tự tick tốt nghiệp, commit/push/deploy nếu chưa đủ bằng chứng/ủy quyền.
- **Tiêu chí lý thuyết và thực hành:** Đạt gate Core, một task độc lập và checklist MVP đã chọn; nếu thiếu thì ghi chính xác và học bù, không chạy theo lịch bằng mọi giá.

## 5. Gate lý thuyết và checkpoint

### Mỗi ngày: không chỉ “code chạy”

- Nói được khái niệm bằng lời mình và vì sao cần trong bài này.
- Dự đoán/trace được một ví dụ ngắn, giải thích chứ không đoán đáp án.
- Nêu được một lỗi thường gặp và một trường hợp không nên dùng cách đang học.
- Giải thích được bài code tự làm, input sai và test quan trọng.
- Khi code do AI sửa, người học đọc diff và giải thích lại; chưa hiểu thì ghi Cần củng cố.

Không chấm dựa vào thuộc lòng từng câu trong tài liệu.
Nếu thiếu, AI giải thích/gợi ý và hỏi lại ngắn; không bắt viết nhiều hàm giống nhau.

### Checkpoint

| Mốc | Cần chứng minh |
| --- | --- |
| Ngày 5 | OOP/equality/collection qua bài quantity, key và gộp giỏ |
| Ngày 10 | Tự làm hàm tổng hợp; giải thích ít nhất 8/10 câu Core, có test bắt lỗi |
| Ngày 14 | Lookup/CRUD, MySQL/transaction và auth/ownership được hiểu theo code thật |
| Ngày 17 | Đơn/tồn/payment mock có thành công/lỗi và giải thích được retry/bù trừ |
| Ngày 20 | Một task độc lập, demo phạm vi đã hoàn thành và nêu đúng giới hạn |

Nếu gate ngày10 chưa đạt, dùng thời gian mở rộng ngày11–19 để học bù và giảm phạm vi P1.
Không tự coi nội dung nâng cao là đã hoàn thành để giữ số ngày.

### 10 câu Core để dùng ngày10, ôn lại ngày20

1. Java pass-by-value nghĩa là gì với int và với tham chiếu object?
2. Encapsulation khác “private + getter/setter cho mọi field” ra sao?
3. Overload/override khác nhau và implementation nào được gọi qua interface?
4. ==/equals/hashCode ảnh hưởng HashMap/HashSet như thế nào?
5. final reference, immutable object và deep copy khác nhau ra sao?
6. Chọn List/Set/Map cho bài nào? Thời gian/bộ nhớ của hàm gộp giỏ là gì?
7. Generic method và Comparator giúp tránh lỗi/duplication nào?
8. Không tìm thấy dữ liệu, input sai và lỗi hạ tầng dùng Optional/exception thế nào?
9. Stream thực thi lúc nào; vì sao side effect/parallelStream cần thận trọng?
10. BigDecimal làm tròn/so sánh ra sao và test nào chứng minh tính tiền đúng?

Time/I/O/concurrency được bổ sung sau ngày10 rồi ôn cuối khóa; không đòi thông thạo
nội dung chưa học trong checkpoint giữa khóa.

## 6. Nghiệm thu MVP theo ưu tiên mới

### Bắt buộc

- [ ] Gate Java Core đạt và tự giải thích được bài của mình.
- [ ] Một task nhỏ mới tự làm, có test, không xem full solution trước.
- [ ] Catalog/giỏ/đơn/auth đang có được kiểm chứng theo hợp đồng thực tế.
- [ ] Không tin giá/status/userId do client tự nhận; ownership và role đúng.
- [ ] Tiền/snapshot/trạng thái và tranh chấp tồn có case kiểm tra quan trọng.
- [ ] Payment mock/retry/bù trừ tối thiểu có phạm vi rõ, không nhận tiền thật.
- [ ] DB dựng sạch/migration và các test bắt buộc có bằng chứng; không thay MySQL bằng H2 rồi coi tương đương.
- [ ] Luồng demo đã chọn chạy được, có log/lệnh chạy và giới hạn đã biết.
- [ ] Phân biệt bài người học làm, AI sửa và AI mở rộng; không coi code AI là bằng chứng tự làm.
- [ ] Không commit token/password thật; lưu code lên remote khi bạn thực hiện/ủy quyền.

### Chỉ tick nếu đã làm, không bắt buộc để học Core vững

- [ ] Kafka/thông báo cơ bản được kiểm chứng, nhận event trùng không nhân đôi.
- [ ] Outbox/publisher retry và khôi phục khi Kafka ngắt được kiểm chứng.
- [ ] DLQ/đối soát crash/nâng cao đáp ứng các case đã công bố.
- [ ] Redis/tối ưu tải hoặc module mở rộng có số đo và lý do rõ.

Một phần chỉ đọc lý thuyết thì ghi Đã học lý thuyết, không ghi Đã triển khai.
Không gọi một demo chưa có outbox/recovery là exactly-once hay production-ready.

## 7. Lệnh thao tác và cách dùng file

Từ thư mục gốc dự án:

```powershell
# Kiểm tra môi trường, có thể báo lỗi riêng ở Docker engine.
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\dev.ps1 -Action Check

# Kiểm tra backend; không dùng -DskipTests làm bằng chứng bài đạt.
.\mvnw.cmd -B -ntp verify

# Ví dụ chạy các test lõi hiện có; bài mới chọn module/lệnh thích hợp.
.\mvnw.cmd -B -ntp -pl common-lib/common-core -am test

# Chỉ khi Docker engine hoạt động.
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\dev.ps1 -Action Start
```

Chuẩn bị bài không tự chạy các lệnh cài đặt, khởi động toàn bộ stack hoặc sửa source.
Khi review, chọn kiểm tra vừa đủ theo thay đổi. Đây là sửa tài liệu nên không yêu cầu
chạy lại toàn bộ build chỉ để đổi plan.

Bài Core có thể làm độc lập ở vị trí được chọn khi chuẩn bị, không cần Docker.
Không mặc định tạo module Maven mới hoặc thêm bài tập vào code production.
Khi chỉ muốn xem tài liệu trong VS Code, mở file Markdown và dùng Preview.

## 8. Tài liệu tra cứu

Bài học hằng ngày phải giải thích được nội dung, không chỉ ném link để người học tự đoán.

- [Dev.java](https://dev.java/learn/): nền tảng Java, OOP, generics, collections, exceptions.
- [Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/index.html): hợp đồng API cụ thể.
- [Spring REST guide](https://spring.io/guides/gs/rest-service/): ví dụ request/controller/response.
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/): repository, paging, transaction; đối chiếu version repo.
- [MySQL 8.4](https://dev.mysql.com/doc/refman/8.4/en/): SQL/locking/transaction.
- [Spring Security](https://docs.spring.io/spring-security/reference/): dùng thư viện chuẩn, chọn tài liệu tương ứng Spring Security 6 của base.
- [Testcontainers MySQL](https://java.testcontainers.org/modules/databases/mysql/): test MySQL thật.

**Bắt đầu khi bạn sẵn sàng:** gửi “Tôi bắt đầu làm ngày 01, hãy chuẩn bị theo
JAVA_BACKEND_20_DAYS.md.” Khi đó mới tạo tài liệu ngày01 đầy đủ;
việc sửa plan chưa đồng nghĩa đã bắt đầu hoặc hoàn thành ngày học.
