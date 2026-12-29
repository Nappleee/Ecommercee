# Ngày NN — [Chủ đề Core → Backend]

> **Đây là template, chưa phải một ngày đã được chuẩn bị hoặc hoàn thành.**
> Khi tạo bài, thay mọi placeholder bằng nội dung cụ thể theo
> [kế hoạch chính](../JAVA_BACKEND_20_DAYS.md). Không lưu một bản bài học chỉ còn tiêu đề rỗng.
> Nếu đã có bài/ghi chú thì giữ chúng; không ghi đè để chuẩn bị lại.

## 1. Thông tin và mục tiêu

- Ngày học: NN; thời điểm bắt đầu: [chỉ ghi ngày thực tế khi biết].
- Trạng thái: [Đã chuẩn bị / Đang làm / Chờ review / Cần củng cố / Bài đã đạt, chờ tích hợp / Hoàn thành].
- Điều kiện đầu vào: [kiến thức nào đã học, phần nào cần ôn].
- Sau buổi này tự giải thích được: [3–5 kết quả cụ thể].
- Sau buổi này tự code được: [đúng một hàm/lớp/lát cắt].
- Liên hệ project: [link tương đối tới file/hàm thật; không đoán đường dẫn tồn tại].
- Phạm vi không học hôm nay: [để tránh quá tải].
- Ngân sách thời gian: [lý thuyết, một bài, review, AI, kiểm chứng; bám plan].

## 2. Bản đồ khái niệm

[Giải thích quan hệ giữa kiến thức Core và bài toán backend bằng 1 đoạn hoặc sơ đồ nhỏ.
Nêu rõ phần nào là Java thuần, phần nào do framework/database đảm nhiệm.]

## 3. Lý thuyết Java Core — nội dung chính

Khi tạo bài thực tế, viết đủ từng khái niệm cần dùng theo cấu trúc sau;
không để người học chỉ nhận một danh sách keyword.

### 3.1. [Tên khái niệm quan trọng]

1. **Là gì:** giải thích bằng lời dễ hiểu, định nghĩa thuật ngữ trước khi dùng.
2. **Vì sao cần:** vấn đề gì nếu không có khái niệm/cơ chế này.
3. **Hoạt động ra sao:** từng bước, trạng thái/giá trị và nơi thay đổi.
4. **Ví dụ nhỏ:** khoảng 5–12 dòng khi phù hợp; dùng tình huống khác bài chính,
   không cung cấp luôn lời giải đầy đủ bài nộp.
5. **Output và trace:** nêu kết quả và giải thích từng bước, không chỉ ghi code.
6. **Phản ví dụ/lỗi thường gặp:** một ví dụ sai và giải thích nguyên nhân.
7. **Khi nào dùng/không dùng:** giới hạn và cách chọn.
8. **Trong project:** chỉ ra nơi kiến thức xuất hiện trong code thật.

[Thêm mục tương tự cho các khái niệm của ngày, đủ sâu để làm bài,
không kéo thêm toàn bộ chương khác hoặc nhồi framework chưa cần.]

## 4. Áp dụng backend và ranh giới trách nhiệm

- [Một tình huống thật trong project cần giải quyết.]
- [Request/data đi qua các lớp nào; Core đóng vai trò gì.]
- [Nếu liên quan DB/HTTP/thread: bảo đảm ở Java không bao phủ điều gì.]
- [Hợp đồng hiện tại; chức năng đã có hay mới; thay đổi nào thực sự cần.]
- [Các lỗi đầu vào/biên/đồng thời/retry nếu thuộc phạm vi hôm nay.]
- [Không khẳng định mọi lỗi đã xảy ra khi chưa tái hiện.]

## 5. Kiểm tra hiểu nhanh — không phải bài code thứ hai

[3–5 câu hỏi cụ thể về khái niệm, dự đoán output, phản ví dụ.
Cho người học thử giải thích trước; không điền sẵn câu trả lời của họ.
Ví dụ lý thuyết dùng tình huống nhỏ khác bài chính.]

## 6. Đúng một bài code chính

### 6.1. Bài toán

[Đề bài đã chọn, lý do cần; nếu plan ghi “hoặc” thì chọn một phương án phù hợp.]

### 6.2. Input / output / invariant

- Input: [kiểu, ý nghĩa, điều kiện hợp lệ].
- Output: [kiểu, ý nghĩa, quy tắc].
- Invariant: [điều luôn phải đúng].
- Không tìm thấy/input sai/lỗi hạ tầng: [hành vi cụ thể].
- Có được sửa input không: [chốt rõ].
- Field do client/server quản lý: [nếu có].

### 6.3. Bạn tự làm phần nào

- File/hàm dự kiến: [chọn theo repo, ghi rõ chỗ tạo mới/chỗ đã có].
- Chữ ký hoặc skeleton: [chỉ API/TODO, không viết body lời giải].
- Phạm vi tự làm: [một hàm/lớp hoặc một lát cắt, 45–60 phút].
- Phần đã được cung cấp: [model/sample data/scaffold nếu có, không nhận làm phần tự làm].
- Phần **không cần tự viết lặp lại**: [liệt kê để người học biết lúc nào dừng].

Không giao thêm một CRUD/module khác để “luyện thêm” bắt buộc.
Test của cùng bài được dùng làm bằng chứng, không biến thành nhiều tính năng mới.

### 6.4. Ví dụ và ca kiểm tra

[Ít nhất một case bình thường và 3–5 case biên/lỗi phù hợp.
Viết dữ liệu đầu vào và output/exception/status mong đợi cụ thể,
không chỉ nói “test invalid input”. Chỉ thêm concurrency/restart khi bài cần.]

### 6.5. Gợi ý tăng dần

- Mức 1: [hướng tư duy, không code đáp án].
- Mức 2: [chia bước/điểm cần kiểm tra].
- Mức 3: [pseudocode tối thiểu hoặc API cần tra, vẫn tránh full solution].

### 6.6. Cách chạy và nộp

- Lệnh phù hợp thực tế: [Java/Maven/test/request, kiểm tra đường dẫn và module].
- Chỗ nộp: [file/diff].
- Bằng chứng: [output/test; không yêu cầu chụp màn hình nếu log text đã đủ].
- Câu giải thích: [vì sao chọn cách này, case nào dễ sai].
- Phụ thuộc môi trường: [không có / cần MySQL/Docker; ghi blocker nếu có].

## 7. AI sẽ làm tiếp sau khi bài đạt

[Danh sách cụ thể, hữu hạn, dựa trên code thật.
Ví dụ mapping/DTO/guard/test/caller tương đương, không mơ hồ “làm hết phần còn lại”.]

- [ ] [Phần tương tự 1 và lý do cần.]
- [ ] [Phần tương tự 2 nếu thật sự cần.]
- [ ] Hoặc xác nhận: không cần thêm phần tương tự.

Nêu phần nào là mẫu đã hiểu có thể nhân rộng, phần nào là luật mới cần giải thích riêng.
Không thực hiện danh sách này trong bước chuẩn bị.
Khi người học báo hoàn thành và đã có bằng chứng hiểu, thực hiện trong cùng phiên
mà không hỏi lại từng thao tác lặp. Không tự commit/push/deploy.

## 8. Tiêu chí và rubric

- [ ] Người học giải thích được khái niệm bằng lời mình và trace ví dụ.
- [ ] Bài chính đạt input/output/invariant và case kiểm tra.
- [ ] Hiểu diff AI sửa nếu có; chưa hiểu thì để Cần củng cố.
- [ ] Các phần AI cần thiết được hoàn thiện hoặc xác nhận không cần.
- [ ] Kiểm tra phù hợp đã chạy; blocker bắt buộc chưa giải quyết thì chưa tick cả ngày.
- [ ] Phân biệt bằng chứng Core độc lập với tích hợp DB/HTTP thực tế.

Không đánh giá bằng số dòng viết, số service hoặc thuộc lòng câu chữ.
Nếu thiếu lý thuyết thì hỏi/gợi ý ngắn; không ép thêm bài code lớn.

## 9. Nhật ký người học — giữ lại qua các lần cập nhật

- Bài tôi tự làm / file:
- Cách tôi nghĩ và lý do chọn:
- Kết quả chạy:
- Câu lý thuyết tôi đã trả lời:
- Điều còn vướng:
- Việc học bù:
- Commit/push do tôi làm hoặc đã yêu cầu:

Không điền thay câu trả lời hoặc đánh dấu thành tích người học chưa thực hiện.

## 10. Review và mở rộng — điền sau khi báo hoàn thành

### 10.1. Bằng chứng đã xem

[File/diff/test/output và thời điểm kiểm tra, không ghi “pass” khi chưa chạy.]

### 10.2. Nhận xét bài tự làm

[Điểm đúng, lỗi và nguyên nhân, lý thuyết liên quan.
Phân biệt bài ban đầu với thay đổi AI đã sửa; không xóa dấu vết học.]

### 10.3. Kiểm tra lý thuyết

[3–5 câu/những câu đã trả lời trong phiên, đáp án của người học và phần cần củng cố.
Không tự bịa câu trả lời khi chưa nhận được.]

### 10.4. AI đã thay đổi gì

- File/hàm:
- Phần người học làm:
- Phần AI sửa:
- Phần AI nhân rộng và lý do:
- Phần không cần làm:
- Hợp đồng/DB/caller bị ảnh hưởng nếu có:

### 10.5. Kết quả kiểm chứng

[Lệnh, kết quả, case nào đã kiểm; môi trường nào;
nếu chưa chạy thì ghi chưa chạy và lý do, không suy từ build sang runtime.]

### 10.6. Kết luận

- Bài Core: [Đạt / Cần củng cố].
- Tích hợp cần thiết: [Đạt / Chưa kiểm chứng / Không cần].
- Cả ngày: [Hoàn thành / Chưa hoàn thành].
- Checkbox plan: [chỉ cập nhật khi đủ tiêu chí].
- Việc tiếp theo: [học bù / sẵn sàng ngày sau, chưa tự làm ngày sau].
