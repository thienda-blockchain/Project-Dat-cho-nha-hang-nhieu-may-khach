# ĐỀ 38 – ĐẶT CHỖ NHÀ HÀNG NHIỀU MÁY KHÁCH

**Học phần:** AJP201 – Lập trình Java nâng cao
**Trường:** Đại học Kiến trúc Đà Nẵng
**Đề tài:** Đặt chỗ nhà hàng nhiều máy khách

## 1. Giới thiệu dự án

Đề tài xây dựng ứng dụng đặt chỗ nhà hàng theo mô hình Client–Server sử dụng giao thức TCP.

Hệ thống cho phép nhiều máy khách kết nối đồng thời đến một máy chủ để xem tình trạng bàn, đặt bàn và hủy đặt chỗ theo khung giờ.

Các chức năng chính:

- Xem danh sách bàn và tình trạng đặt chỗ.
- Đặt bàn theo khung giờ và số lượng khách.
- Hủy đặt chỗ bằng mã đặt và tên khách.
- Kiểm tra sức chứa và ngăn đặt trùng bàn trong cùng khung giờ.
- Tính tỷ lệ lấp đầy theo khung giờ và toàn bộ ngày.
- Phục vụ nhiều máy khách đồng thời.
- Đồng bộ hoạt động đặt/hủy bằng cơ chế khóa.
- Lưu trạng thái đặt chỗ xuống tệp và khôi phục khi máy chủ khởi động lại.

## 2. Công nghệ sử dụng

- **Java:** JDK 17 trở lên.
- **Mục tiêu biên dịch:** Java 17 (`--release 17`).
- **Giao tiếp mạng:** TCP Socket.
- **Đồng thời:** ExecutorService, ReentrantLock và synchronized.
- **Lưu trữ:** Java Serialization.
- **Kiểm thử:** JUnit Platform Console Standalone 1.13.4.

Ứng dụng sử dụng thư viện chuẩn Java cho chức năng chạy chính. JUnit chỉ được sử dụng khi biên dịch và chạy kiểm thử.

Không yêu cầu Eclipse hoặc IDE để chạy chương trình.

## 3. Cấu trúc dự án

```text
AJP201-INTEGRATION/
├── data/
│   ├── ban.csv
│   └── khung-gio.csv
├── docs/
│   ├── danh-sach-chuc-nang.md
│   ├── ket-qua-kiem-thu.txt
│   └── so-do/
├── lib/
│   └── junit-platform-console-standalone-1.13.4.jar
├── src/
│   └── de38_datchonhahang/
│       ├── model/
│       ├── nghiepvu/
│       ├── luutru/
│       ├── mang/
│       └── giaodien/
├── test/
│   └── de38_datchonhahang/
│       ├── model/
│       ├── luutru/
│       ├── nghiepvu/
│       ├── mang/
│       └── giaodien/
├── de38.jar
├── kiemthu.bat
├── README.md
└── CLAUDE.md
```

### Mô tả các package

| Package | Trách nhiệm |
|---|---|
| `model` | Các đối tượng dữ liệu, trạng thái và kết quả nghiệp vụ |
| `nghiepvu` | Xử lý xem, đặt, hủy và quản lý trạng thái bàn |
| `luutru` | Đọc cấu hình và lưu/khôi phục trạng thái |
| `mang` | Máy chủ TCP, xử lý lệnh và phục vụ kết nối |
| `giaodien` | Máy khách console |

## 4. Yêu cầu môi trường

Cài đặt JDK 17 trở lên và bảo đảm các lệnh sau hoạt động trong CMD hoặc Terminal:

```cmd
java -version
javac -version
jar --version
```

Các công cụ `java`, `javac` và `jar` phải thuộc cùng một bộ JDK.

Dự án được biên dịch với `--release 17`, vì vậy có thể sử dụng JDK mới hơn mà vẫn tạo bytecode tương thích Java 17.


### 4.1. Cấu hình JDK trên Windows

Nếu Windows chưa nhận diện các lệnh `java`, `javac` và `jar`, cần thiết lập biến môi trường.

Mở CMD và thực hiện:

```cmd
set "JAVA_HOME=C:\duong-dan\toi\jdk-17"
set "PATH=%JAVA_HOME%\bin;%PATH%"
```
Thay `C:\duong-dan\toi\jdk-17` bằng đường dẫn JDK thực tế đã cài đặt.

Kiểm tra:

```cmd
where java
where javac
where jar

java -version
javac -version
jar --version
```
Các công cụ phải thuộc cùng một bộ JDK.

Lưu ý: lệnh `set` chỉ có hiệu lực trong cửa sổ CMD hiện tại. Muốn cấu hình lâu dài, thiết lập `JAVA_HOME` và bổ sung `%JAVA_HOME%\bin` vào biến môi trường `Path` của Windows.

## 5. Dữ liệu cấu hình

### 5.1. Danh sách bàn

Tệp `data/ban.csv`:

```csv
ma,sucChua
B01,2
B02,2
B03,4
B04,4
B05,4
B06,6
B07,6
B08,8
```

Trong đó:

- `ma`: mã bàn.
- `sucChua`: số khách tối đa của bàn.

### 5.2. Danh sách khung giờ

Tệp `data/khung-gio.csv`:

```csv
gioBatDau
11
12
18
19
```

Mỗi giá trị biểu thị một khung giờ bắt đầu trong ngày.

### 5.3. Tệp lưu trạng thái

Máy chủ nhận đường dẫn tệp trạng thái thông qua tham số khởi động thứ ba.

Ví dụ:

```text
data/trang-thai.dat
```

Khi tệp chưa tồn tại, hệ thống bắt đầu với trạng thái đặt chỗ rỗng.

Sau khi thực hiện thao tác đặt hoặc hủy thành công, trạng thái mới được ghi xuống tệp.

Khi khởi động lại, máy chủ đọc tệp và khôi phục các lượt đặt chỗ. Các thông tin không phù hợp với cấu hình hiện tại sẽ bị từ chối trong quá trình khôi phục.

**Lưu ý:** Đường dẫn cấu hình và tệp trạng thái được tính tương đối từ thư mục làm việc hiện tại. Khi chạy chương trình, nên đứng tại thư mục gốc dự án.

## 6. Biên dịch và đóng gói

Thực hiện tại thư mục gốc dự án.

### 6.1. Chuẩn bị thư mục biên dịch

Windows CMD:

```cmd
set "BUILD=%TEMP%\AJP201-build"
set "SOURCES=%TEMP%\AJP201-sources.txt"

if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%BUILD%"
```

### 6.2. Liệt kê toàn bộ mã nguồn

```cmd
powershell -NoProfile -Command "Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName | Set-Content -Encoding ASCII '%TEMP%\AJP201-sources.txt'"
```

### 6.3. Biên dịch

```cmd
javac --release 17 -encoding UTF-8 -d "%BUILD%" @"%SOURCES%"
```

Nếu không xuất hiện lỗi, quá trình biên dịch đã hoàn thành.

### 6.4. Tạo JAR

```cmd
jar --create --file de38.jar --main-class de38_datchonhahang.mang.DatChoServer -C "%BUILD%" .
```

JAR được tạo tại thư mục gốc dự án.

Kiểm tra:

```cmd
dir de38.jar
```

## 7. Chạy chương trình

### 7.1. Khởi động máy chủ

Mở CMD thứ nhất tại thư mục gốc dự án:

```cmd
java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp bin de38_datchonhahang.mang.DatChoServer data/ban.csv data/khung-gio.csv data/trang-thai.dat 5000
```

Tham số:

| Tham số | Ý nghĩa |
|---|---|
| `data\ban.csv` | Tệp cấu hình bàn |
| `data\khung-gio.csv` | Tệp cấu hình khung giờ |
| `data\trang-thai.dat` | Tệp lưu trạng thái |
| `5000` | Cổng TCP |

Giữ cửa sổ máy chủ mở trong thời gian phục vụ khách.

Nếu máy chủ khởi động thành công, chương trình bắt đầu lắng nghe kết nối tại cổng được chỉ định.

### 7.2. Khởi động máy khách

Mở CMD thứ hai tại thư mục gốc dự án:

```cmd
 java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -cp bin de38_datchonhahang.giaodien.DatChoClient localhost 5000
```

Nếu Client chạy trên một máy khác trong mạng nội bộ, thay `localhost` bằng địa chỉ IP của máy chủ.

Ví dụ:

```cmd
java -cp de38.jar de38_datchonhahang.giaodien.DatChoClient 192.168.1.10 5000
```

## 8. Cú pháp lệnh

Hệ thống hỗ trợ ba lệnh chính.

### 8.1. Xem tình trạng bàn

Cú pháp:

```text
XEM
```

Liệt kê tất cả bàn theo các khung giờ.

Hoặc:

```text
XEM <gio>
```

Ví dụ:

```text
XEM 19
```

Kết quả hiển thị mã bàn, sức chứa và trạng thái `TRONG` hoặc `DA_DAT`, kèm tỷ lệ lấp đầy.

### 8.2. Đặt bàn

Cú pháp:

```text
DAT <maBan> <gio> <soKhach> <tenKhach>
```

Ví dụ:

```text
DAT B03 19 3 Nguyen Van A
```

Nếu đặt thành công:

```text
OK DAT DC01
END
```

Mã đặt chỗ do hệ thống tự sinh.

Nếu bàn đã được đặt trong cùng khung giờ, số khách vượt sức chứa hoặc tham số không hợp lệ, hệ thống trả về thông báo `LOI`.

### 8.3. Hủy đặt chỗ

Cú pháp:

```text
HUY <maDat> <tenKhach>
```

Ví dụ:

```text
HUY DC01 Nguyen Van A
```

Nếu hủy thành công:

```text
OK HUY DC01
END
```

Tên khách phải khớp với thông tin đặt chỗ.

### 8.4. Định dạng phản hồi

| Tiền tố | Ý nghĩa |
|---|---|
| `OK` | Thao tác thành công |
| `LOI` | Thao tác không thành công |
| `END` | Kết thúc phản hồi của một lệnh |

Client đọc phản hồi đến `END` trước khi gửi lệnh tiếp theo.

### 8.5. Đóng chương trình

- Đóng Client: nhấn `Ctrl+Z`, sau đó Enter trong CMD Windows.
- Dừng Server: nhấn `Ctrl+C` tại cửa sổ CMD đang chạy Server.

## 9. Đồng bộ và phục vụ nhiều máy khách

Máy chủ hỗ trợ nhiều kết nối TCP đồng thời bằng vòng `accept`, `ClientHandler` và bể luồng.

Để bảo đảm dữ liệu nhất quán:

- Mỗi bàn có khóa riêng.
- Các thao tác kiểm tra và đặt bàn được bảo vệ trong vùng khóa.
- Các thao tác lưu trạng thái được bảo vệ bằng khóa lưu trữ.
- Các thao tác có bật lưu trữ được tuần tự hóa bằng khóa giao dịch.
- Khi lưu thất bại, hệ thống hoàn tác thay đổi nghiệp vụ tương ứng.
- Các phương thức lấy dữ liệu hiển thị trả về bản sao phù hợp để tránh sửa trực tiếp trạng thái nội bộ.

## 10. Lưu và khôi phục trạng thái

Hệ thống sử dụng Java Serialization để lưu danh sách `DatCho` xuống tệp.

Quy trình:

1. Khi khởi động, máy chủ đọc file trạng thái.
2. Kiểm tra dữ liệu và đối chiếu với cấu hình bàn, khung giờ.
3. Khôi phục danh sách đặt chỗ và cấu trúc trạng thái bàn.
4. Sau thao tác đặt/hủy thành công, lưu trạng thái mới.
5. Khi máy chủ khởi động lại, dữ liệu cũ được đọc và phục hồi.

Quá trình lưu sử dụng tệp tạm trước khi thay thế tệp trạng thái chính. Nếu hệ thống hỗ trợ, thao tác thay thế sử dụng `ATOMIC_MOVE`.

Nếu dữ liệu lưu trữ bị hỏng hoặc không hợp lệ, hệ thống báo lỗi thay vì âm thầm bỏ qua dữ liệu.

## 11. Kiểm thử

### 11.1. Thư viện kiểm thử

JUnit được cung cấp trong:

```text
lib/junit-platform-console-standalone-1.13.4.jar
```

Thư viện này chỉ cần thiết khi chạy kiểm thử, không cần khi sử dụng JAR chính.

### 11.2. Chạy toàn bộ test trên Windows

Tại thư mục gốc dự án:

```cmd
kiemthu.bat
```

Script sẽ:

1. Xóa thư mục đầu ra `out` cũ.
2. Biên dịch toàn bộ `src` và `test` theo Java 17.
3. Chạy toàn bộ bộ test năm lần liên tiếp.
4. Ghi kết quả vào `docs/ket-qua-kiem-thu.txt`.

### 11.3. Kết quả kiểm thử đã ghi nhận

Tại lần nghiệm thu phiên bản này:

| Tiêu chí | Kết quả |
|---|---:|
| Tổng test mỗi lần chạy | 171 |
| Số lần chạy liên tiếp | 5 |
| Test thành công mỗi lần | 171 |
| Test thất bại mỗi lần | 0 |
| Tổng lượt test thành công | 855 |

Các kiểm thử bao gồm:

- Model và cấu hình.
- Nghiệp vụ đặt, hủy, xem.
- Tỷ lệ lấp đầy.
- Khóa bàn và đồng bộ nhiều luồng.
- Máy chủ TCP và máy khách.
- Phục vụ nhiều máy khách.
- Lưu và khôi phục trạng thái.
- Xử lý lỗi và rollback.

Ngoài unit test, nhóm đã kiểm tra TCP thực tế với các tình huống đặt chỗ, hủy đặt chỗ, dừng máy chủ, khởi động lại và xác nhận trạng thái được phục hồi từ tệp.

**Thông tin môi trường kiểm thử:** Việc biên dịch với `--release 17` và chạy 171 test đã được xác nhận bằng JDK 25. Chưa ghi nhận kết quả chạy trực tiếp trên JVM 17.

Báo cáo chi tiết nằm tại:

```text
docs/ket-qua-kiem-thu.txt
```

## 12. Tình trạng hoàn thành chức năng

| Nhóm chức năng | Trạng thái |
|---|---|
| CN-01 đến CN-09 | Đã triển khai |
| CN-10 đến CN-12 | Đã triển khai |
| CN-13 đến CN-15 | Đã triển khai |
| CN-16 | Đã triển khai và kiểm thử |
| CN-17 – Đổi giờ | Chưa triển khai |
| CN-18 – Danh sách chờ | Chưa triển khai |
| CN-19 – Đóng gói và hồ sơ nộp | Đang hoàn thiện |

CN-17 và CN-18 là các chức năng mở rộng, không thuộc phạm vi triển khai bắt buộc hiện tại.

## 13. Tài liệu dự án

- Bảng chức năng: `docs/danh-sach-chuc-nang.md`.
- Sơ đồ thiết kế: `docs/so-do/`.
- Báo cáo kết quả kiểm thử: `docs/ket-qua-kiem-thu.txt`.

Các tài liệu hồ sơ nộp bổ sung được chuẩn bị riêng trong gói bàn giao của nhóm.

---

**Đề 38 – Ứng dụng đặt chỗ nhà hàng nhiều máy khách
**Học phần AJP201 – Lập trình Java nâng cao
