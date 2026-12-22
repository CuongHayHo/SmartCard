# TÀI LIỆU HƯỚNG DẪN TOÀN DIỆN: CẤU HÌNH, MÔ PHỎNG VÀ GỠ LỖI ỨNG DỤNG JAVA CARD TRÊN NETBEANS IDE

> **Tài liệu Kỹ thuật & Giáo trình Thực hành Chuyên sâu**  
> **Chuyên ngành**: Kỹ thuật An toàn Thông tin / Công nghệ Thẻ Thông minh (Smart Card)  
> **Đơn vị đào tạo**: Học viện Kỹ thuật Mật mã (KMA)  
> **Nền tảng mục tiêu**: Java Card Classic Edition 2.2.2 / 3.0.x Classic & NetBeans IDE  
> **Đối tượng áp dụng**: Sinh viên, Kỹ sư phần mềm nhúng bảo mật, Giảng viên thực hành  

---

## MỤC LỤC TỔNG QUAN

1. [MỤC 1: TỔNG QUAN & YÊU CẦU MÔI TRƯỜNG PHÁT TRIỂN](#mục-1-tổng-quan--yêu-cầu-môi-trường-phát-triển)
   - 1.1. Mục đích và Phạm vi Tài liệu
   - 1.2. Ma trận Tương thích Phần mềm (Software Compatibility Matrix)
   - 1.3. Cấu trúc Thư mục Chuẩn của Java Card Development Kit 2.2.2
   - 1.4. Vai trò Cốt lõi của Bộ Ba Thư viện JAR (`api.jar`, `tools.jar`, `converter.jar`)
   - 1.5. Hướng dẫn Thiết lập Biến Môi trường Hệ thống trên Windows (`JC_HOME`, `JAVA_HOME`, `PATH`)
2. [MỤC 2: THIẾT LẬP JAVA CARD PLATFORM & MỞ PROJECT TRONG NETBEANS](#mục-2-thiết-lập-java-card-platform--mở-project-trong-netbeans)
   - 2.1. Kiến trúc Cấu hình Dự án NetBeans Java Card Chuẩn Ant-based (`j2seproject`)
   - 2.2. Chi tiết 4 Khối Thành phần Cấu hình Dự án (`project.xml`, `project.properties`, `build.xml`, `src/`)
   - 2.3. Hướng dẫn Cấu hình Java Card Platform trên NetBeans 8.2 (Môi trường Phòng Lab)
   - 2.4. Hướng dẫn Cấu hình trên Apache NetBeans Hiện đại (Phương pháp Universal JDK 8)
   - 2.5. Mở Đồng thời 5 Dự án Thực hành trong NetBeans
   - 2.6. Chẩn đoán và Xử lý Lỗi "Broken References" (Thiếu Thư viện SDK)
   - 2.7. Quy trình Biên dịch và Đóng gói Tệp CAP (`Clean and Build`)
3. [MỤC 3: CẤU HÌNH & KHỞI CHẠY BỘ MÔ PHỎNG (CREF VÀ JCWDE)](#mục-3-cấu-hình--khởi-chạy-bộ-mô-phỏng-cref-và-jcwde)
   - 3.1. Tổng quan Kiến trúc Bộ Mô phỏng Java Card & Sơ đồ Luồng Socket
   - 3.2. Bộ Mô phỏng C-Language Runtime Environment (`cref`)
   - 3.3. Bộ Mô phỏng Java Card Workstation Development Environment (`jcwde`)
   - 3.4. Toàn văn Tệp Cấu hình `jcwde.app` cho Toàn bộ 5 Dự án Thực hành
   - 3.5. Bảng So sánh Chuyên sâu giữa `cref` và `jcwde` (7 Tiêu chí Kỹ thuật)
   - 3.6. Công cụ Phát Kịch bản `apdutool` & Cú pháp Tệp Kịch bản `.scr`
   - 3.7. Toàn văn Bộ Kịch bản `.scr` Thực tế & Lệnh Console Tương tác cho 5 Dự án
4. [MỤC 4: HƯỚNG DẪN ĐẶT BREAKPOINT & DEBUG TỪNG BƯỚC (STEP-BY-STEP DEBUGGING)](#mục-4-hướng-dẫn-đặt-breakpoint--debug-từng-bước-step-by-step-debugging)
   - 4.1. Mô hình Phối hợp 3 Bên khi Debug Java Card
   - 4.2. Hướng dẫn Đặt Breakpoint (Điểm Dừng) trong NetBeans
   - 4.3. Thiết lập Breakpoint Có Điều Kiện (Conditional Breakpoint)
   - 4.4. Kết nối Trình Gỡ Lỗi: `Debug -> Attach Debugger...`
   - 4.5. Bảng Phím tắt Điều khiển Luồng Gỡ lỗi Chi tiết (`F7`, `F8`, `Ctrl + F7`, `F5`, `Ctrl + F5`, `Shift + F5`)
5. [MỤC 5: GỬI LỆNH APDU KIỂM THỬ & GIÁM SÁT TRẠNG THÁI BIẾN](#mục-5-gửi-lệnh-apdu-kiểm-thử--giám-sát-trạng-thái-biến)
   - 5.1. Quy trình Kích hoạt Breakpoint và Bắt Gói tin APDU
   - 5.2. Định vị & Phân tích Mảng Đệm APDU Buffer (`apdu.getBuffer()`)
   - 5.3. Bản chất Số nguyên Bù 2 Có Dấu kiểu `byte` của Java (Giải mã Hiện tượng `-96` và `-123`)
   - 5.4. Giám sát Biến qua Cửa sổ Variables & Cửa sổ Watches
   - 5.5. Phân biệt Giám sát 3 Loại Bộ nhớ: Persistent EEPROM, Transient RAM và Call Stack
   - 5.6. Đọc Gói Phản hồi R-APDU và Status Word trong Cửa sổ Output
6. [MỤC 6: CHẨN ĐOÁN & KHẮC PHỤC CÁC LỖI THƯỜNG GẶP (TROUBLESHOOTING)](#mục-6-chẩn-đoán--khắc-phục-các-lỗi-thường-gặp-troubleshooting)
   - 6.1. Bảng Tra cứu & Khắc phục Toàn diện 5 Mã Lỗi Status Word Điển hình (`6E00`, `6D00`, `6700`, `6A86`, `6985`)
   - 6.2. Khắc phục Sự cố Xung đột Cổng `Port in Use / Socket Bind Error` trên Windows
   - 6.3. Khắc phục Các Lỗi Java Card Converter & Bytecode Verification Thường gặp
   - 6.4. Bảo vệ Tính Toàn vẹn Giao dịch & Phòng Chống Card Tearing

---

## MỤC 1: TỔNG QUAN & YÊU CẦU MÔI TRƯỜNG PHÁT TRIỂN

### 1.1. Mục đích và Phạm vi Tài liệu
Trong quy trình phát triển phần mềm cho hệ thống nhúng bảo mật, lập trình ứng dụng thẻ thông minh (Java Card Applet) mang những đặc thù kỹ thuật hoàn toàn khác biệt so với lập trình ứng dụng Java tiêu chuẩn (Java SE) hay ứng dụng di động:
1. **Tài nguyên phần cứng cực hạn**: Vi điều khiển bảo mật (Secure Element) trên thẻ chỉ sở hữu từ 1 KB đến 4 KB RAM, bộ nhớ EEPROM/Flash từ 32 KB đến 128 KB với chu kỳ ghi giới hạn (~100.000 đến 1.000.000 lần ghi), và xung nhịp CPU danh định chỉ từ 5 MHz đến 33 MHz.
2. **Tập con ngôn ngữ tối giản (Java Card Subset)**: Bãi bỏ hoàn toàn các kiểu dữ liệu dấu phẩy động (`float`, `double`), số nguyên 64-bit (`long`), kiểu ký tự Unicode (`char`), đối tượng chuỗi (`String`, `StringBuilder`), mảng đa chiều, và cấm cấp phát động trên Heap trong runtime (`new`).
3. **Mô hình truyền thông Master - Slave bán song công**: Thẻ không bao giờ chủ động phát dữ liệu mà chỉ lắng nghe và đáp ứng các gói tin Command APDU (C-APDU) gửi từ thiết bị đầu cuối (CAD / Host Terminal), sau đó trả về gói tin Response APDU (R-APDU) kèm mã trạng thái 2 byte (Status Word SW1-SW2) theo tiêu chuẩn ISO/IEC 7816-4.

Tài liệu này được biên soạn nhằm chuẩn hóa toàn bộ quy trình thiết lập công cụ, cấu hình nền tảng, thực thi kịch bản kiểm thử tự động, và đặc biệt là kỹ năng gỡ lỗi tương tác từng dòng lệnh (Step-by-Step Interactive Debugging) trên môi trường **NetBeans IDE** kết hợp với bộ công cụ mô phỏng chính thức **Java Card Development Kit (JCDK) 2.2.2**.

---

### 1.2. Ma trận Tương thích Phần mềm (Software Compatibility Matrix)

Để đảm bảo mã nguồn ứng dụng thẻ biên dịch chính xác ra tệp nhị phân CAP (`.cap`), vượt qua bộ thẩm định mã ngoài thẻ (Off-card Bytecode Verifier) và vận hành ổn định trên các bộ mô phỏng, hệ sinh thái phần mềm cần thỏa mãn ma trận tương thích sau:

| Thành phần Môi trường | Phiên bản Tiêu chuẩn (Phòng Lab KMA) | Phiên bản Tương thích Mở rộng | Ghi chú Kỹ thuật Chuyên sâu |
| :--- | :--- | :--- | :--- |
| **Hệ điều hành** | Windows 7 / 10 (32-bit hoặc 64-bit) | Windows 11 64-bit (chạy qua WOW64) | Bộ mô phỏng `cref.exe` là mã máy nhị phân 32-bit x86 thuần túy của Windows. |
| **Java Development Kit (JDK)** | **Oracle JDK 1.8 (32-bit x86)** | JDK 1.5 - JDK 1.7 / Adoptium JDK 8 | JDK 1.8 cung cấp khả năng phát sinh cấu trúc Bytecode (Major version 49.0 / 50.0 / 52.0) tương thích hoàn hảo nhất cho Converter. |
| **Java Card SDK** | **Sun/Oracle Java Card Development Kit 2.2.2** | Java Card Classic SDK 3.0.x Classic | Bộ công cụ nền tảng tiêu chuẩn được sử dụng xuyên suốt toàn bộ giáo trình học phần Thẻ thông minh. |
| **NetBeans IDE** | **NetBeans IDE 8.2** | NetBeans 7.4 / Apache NetBeans 12, 17, 21, 25 | Tài liệu áp dụng mô hình dự án chuẩn **Ant J2SE Project (`j2seproject`)**, tương thích 100% trên mọi thế hệ NetBeans. |
| **Apache Ant Engine** | Ant 1.9.x tích hợp trong NetBeans | Ant 1.10.x độc lập trong hệ thống | Đóng vai trò hạt nhân tự động hóa việc gọi trình biên dịch `javac` và công cụ `Converter`. |

---

### 1.3. Cấu trúc Thư mục Chuẩn của Java Card Development Kit 2.2.2

Sau khi tải và giải nén bộ cài đặt Java Card Development Kit 2.2.2 (vị trí khuyến nghị: `C:\Java_Card_Kit-2_2_2` hoặc `C:\JavaCardSDK`), cấu trúc phân cấp thư mục của bộ SDK bao gồm:

```
C:\Java_Card_Kit-2_2_2\
├── bin/                          # Các công cụ thực thi dòng lệnh và bộ mô phỏng
│   ├── cref.exe                  # Bộ mô phỏng máy ảo Java Card viết bằng mã C native (x86)
│   ├── jcwde.bat                 # Bộ mô phỏng môi trường làm việc Java Card trên JVM trạm
│   ├── apdutool.bat              # Trình nạp và truyền nhận kịch bản lệnh APDU (.scr) qua socket
│   ├── converter.bat             # Trình chuyển đổi mã Bytecode Java sang tệp định dạng nhị phân CAP
│   ├── capdump.bat               # Công cụ phân giải cấu trúc nhị phân nội tại của tệp CAP
│   ├── verifycap.bat             # Công cụ kiểm toán tính hợp lệ của tệp CAP ngoài thẻ (Off-card Verifier)
│   └── verifyrev.bat             # Công cụ kiểm tra phiên bản tương thích của tệp xuất khẩu (.exp)
├── lib/                          # Các thư viện lưu trữ mã Java bytecode (.jar) cốt lõi
│   ├── api.jar                   # Chứa toàn bộ giao diện và lớp API chuẩn hệ thống Java Card
│   ├── tools.jar                 # Hạ tầng xử lý định dạng tệp, quản lý bảng token và bộ phân tích
│   ├── converter.jar             # Mã máy thực thi logic của trình chuyển đổi CAP Converter
│   ├── offcardverifier.jar       # Lớp thực thi kiểm toán tính toàn vẹn của mã Bytecode ngoại vi
│   ├── apduio.jar                # Thư viện quản lý kênh truyền thông socket cho apdutool và CAD
│   └── jcwde.jar                 # Bytecode thực thi của bộ mô phỏng Java Card trên máy trạm
├── api_export_files/             # Bảng ký hiệu xuất khẩu chuẩn (.exp) của hệ điều hành thẻ
│   ├── java/lang/java/lang.exp
│   ├── javacard/framework/javacard/framework.exp
│   ├── javacard/security/javacard/security.exp
│   └── javacardx/crypto/javacardx/crypto.exp
├── docs/                         # Toàn văn tài liệu hướng dẫn kỹ thuật và đặc tả API Java Card HTML
└── samples/                      # Các dự án Applet mẫu do Sun Microsystems phát triển
```

---

### 1.4. Vai trò Cốt lõi của Bộ Ba Thư viện JAR (`api.jar`, `tools.jar`, `converter.jar`)

Trong toàn bộ chu trình xây dựng ứng dụng thẻ thông minh, ba tệp thư viện trong thư mục `lib/` đảm nhiệm các vai trò tách biệt nghiêm ngặt:

```
   [Mã nguồn Applet: *.java]
               |
               v (biên dịch bằng javac với Classpath CHỈ CHỨA api.jar)
   [Mã Bytecode Java: *.class]
               |
               v (chuyển đổi bằng converter.jar + tools.jar + api_export_files)
   [Tệp nhị phân nạp thẻ: *.cap]
```

1. **`api.jar` (Compile-time Core Interface Library)**:
   - Chứa chữ ký phương thức (method signatures), hằng số giao thức (`ISO7816`) và cấu trúc lớp của các gói API chuẩn: `javacard.framework.*`, `javacard.security.*`, `javacardx.crypto.*`, cùng với tập con tối giản của `java.lang.*` (như `Object`, `Throwable`, `Exception`, `RuntimeException`).
   - **Nguyên tắc cô lập Classpath**: Đây là thư viện **DUY NHẤT** được phép xuất hiện trong `javac.classpath` của NetBeans Editor. Thư viện này giúp IDE kích hoạt bộ kiểm tra cú pháp, gạch chân phát hiện lỗi, và tự động hoàn thành mã nguồn (`Ctrl + Space`). Tuyệt đối không đưa `tools.jar` hay `converter.jar` vào classpath biên dịch của Applet để tránh việc vô tình gọi các lớp máy trạm không tồn tại trên thẻ thật.
2. **`converter.jar` (Bytecode Converter Engine)**:
   - Chứa lớp thực thi `com.sun.javacard.converter.Converter`.
   - Đảm nhận nhiệm vụ đọc các tệp `.class` do `javac` sinh ra, tiền kiểm toán cấu trúc lệnh (phát hiện và chặn đứng mọi vi phạm Java Card subset như sử dụng kiểu `float`, `double`, gọi lớp `String`, hoặc tạo mảng đa chiều). Sau đó, Converter thực hiện quá trình "Tokenization" (thay thế tên phương thức và trường bằng các mã token 8-bit/16-bit ngắn gọn) và nén thành gói CAP (`.cap`).
3. **`tools.jar` (Development Tooling Infrastructure)**:
   - Cung cấp hạ tầng phân tích cú pháp định dạng tệp nhị phân, bộ quản lý bảng mã xuất nhập (Export Table Manager) và kết nối các thành phần công cụ nội bộ của JCDK.
   - Hoạt động song hành cùng `converter.jar` và `offcardverifier.jar` trong tác vụ tiền xử lý và đóng gói gói nhị phân CAP.

---

### 1.5. Hướng dẫn Thiết lập Biến Môi trường Hệ thống trên Windows (`JC_HOME`, `JAVA_HOME`, `PATH`)

Để đảm bảo các công cụ dòng lệnh (`converter`, `cref`, `jcwde`, `apdutool`) và các kịch bản Ant build tự động hóa có thể hoạt động trơn tru tại bất kỳ thư mục nào trên hệ điều hành Windows, việc cấu hình biến môi trường hệ thống là bước khởi đầu bắt buộc:

#### Các bước thực hiện:
1. Nhấn tổ hợp phím **`Windows + R`**, nhập lệnh **`sysdm.cpl`** và nhấn **`Enter`** (hoặc nhấp chuột phải vào `This PC` $\rightarrow$ chọn `Properties` $\rightarrow$ chọn `Advanced system settings`).
2. Trong cửa sổ **System Properties**, chuyển sang thẻ **Advanced**, sau đó nhấp chuột vào nút **Environment Variables...**.
3. Tại khung **System variables** (khung bên dưới), thực hiện thêm mới các biến môi trường bằng cách nhấp nút **New...**:
   - **Tạo biến `JC_HOME`**:
     - *Variable name*: `JC_HOME`
     - *Variable value*: `C:\Java_Card_Kit-2_2_2` *(Trỏ chính xác vào thư mục gốc của SDK, tuyệt đối không thêm dấu chấm phẩy `;` hoặc dấu gạch chéo `/` ở cuối)*.
   - **Tạo biến `JAVA_HOME`**:
     - *Variable name*: `JAVA_HOME`
     - *Variable value*: `C:\Program Files\Java\jdk1.8.0_xxx` *(Trỏ vào thư mục cài đặt JDK 1.8 32-bit hoặc 64-bit)*.
4. Cập nhật biến **`Path`**:
   - Trong danh sách **System variables**, tìm và chọn dòng có tên **Path** $\rightarrow$ Nhấp nút **Edit...**.
   - Nhấp nút **New** và thêm dòng: `%JC_HOME%\bin`
   - Nhấp nút **New** và thêm dòng: `%JAVA_HOME%\bin`
   - Nhấp **OK** để lưu lại.
5. Nhấp **OK** tại tất cả các cửa sổ còn lại để hoàn tất quá trình lưu trữ vào Windows Registry.

#### Kiểm tra xác nhận tính hợp lệ:
Mở một cửa sổ Command Prompt (**cmd**) mới và gõ tuần tự các lệnh sau:
```cmd
echo %JC_HOME%
echo %JAVA_HOME%
converter -help
```
Nếu màn hình console in ra chính xác đường dẫn thư mục và hiển thị bảng thông số trợ giúp của bộ công cụ Converter (Java Card 2.2.2 Class File Converter), hệ thống của bạn đã được thiết lập hoàn hảo 100%.

---

## MỤC 2: THIẾT LẬP JAVA CARD PLATFORM & MỞ PROJECT TRONG NETBEANS

### 2.1. Kiến trúc Cấu hình Dự án NetBeans Java Card Chuẩn Ant-based (`j2seproject`)

Trong các phiên bản NetBeans cũ của hãng Sun Microsystems (như NetBeans 6.x / 7.x kèm bộ cài Java Card Studio Plugin độc quyền), các dự án thường sử dụng loại dự án đóng kín `org.netbeans.modules.javacard.project`. Tuy nhiên, cấu hình này bộc lộ nhược điểm nghiêm trọng: **Khi mở trên các phiên bản NetBeans chuẩn hoặc NetBeans thế hệ mới (Apache NetBeans 12 đến 25), IDE sẽ lập tức báo lỗi `"Unknown project type"` và từ chối mở dự án.**

Để khắc phục triệt để vấn đề này, toàn bộ 5 dự án thực hành trong bộ môn (`Calculator`, `Bai1`, `Bai2`, `Bai3`, `Bai4`) được thiết kế theo **Kiến trúc Dự án Mở Ant-based Chuẩn (`org.netbeans.modules.java.j2seproject`)**:
- **Độ tương thích tuyệt đối**: Mở và nhận diện ngay lập tức trên 100% các phiên bản NetBeans (từ NetBeans 6.9, 7.4, 8.2 cho đến Apache NetBeans 25) dưới biểu tượng tách cà phê Java quen thuộc.
- **Biên tập mã nguồn thông minh**: Hỗ trợ đầy đủ bộ gõ IntelliSense, tự động phát hiện lỗi, định dạng mã (`Alt + Shift + F`), tìm kiếm tham chiếu hàm (`Ctrl + B` hoặc `Ctrl + Click`).
- **Tự động hóa hoàn toàn**: Tệp `build.xml` tích hợp sẵn Ant Task biên dịch mã Java và tự động kích hoạt `com.sun.javacard.converter.Converter` để phát sinh tệp `.cap` hoàn chỉnh chỉ bằng một cú click chuột (`Clean and Build` / `Shift + F11`).

---

### 2.2. Chi tiết 4 Khối Thành phần Cấu hình Dự án (`project.xml`, `project.properties`, `build.xml`, `src/`)

Mỗi dự án trong thư mục `BaiThucHanh1` được tổ chức theo cấu trúc module độc lập và tiêu chuẩn hóa:

```
Calculator/                        # Thư mục gốc của dự án
├── nbproject/                     # Siêu dữ liệu quản lý của NetBeans IDE
│   ├── project.xml                # Khai báo loại dự án Ant và định danh mã nguồn
│   └── project.properties         # Khai báo thuộc tính biên dịch, classpath và AID của Applet
├── src/                           # Mã nguồn Java Card Applet (.java)
│   └── bai1/
│       └── MTBT/
│           └── Calculator.java
├── scripts/                       # Kịch bản kiểm thử APDU tự động (.scr)
│   └── test_calculator.scr
└── build.xml                      # Kịch bản Apache Ant điều khiển quy trình javac và Converter
```

#### A. Tệp định danh dự án `nbproject/project.xml`
Quy định loại dự án là chuẩn Java SE Ant project, khai báo thư mục gốc của mã nguồn:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://www.netbeans.org/ns/project/1">
    <type>org.netbeans.modules.java.j2seproject</type>
    <configuration>
        <data xmlns="http://www.netbeans.org/ns/j2se-project/3">
            <name>Calculator</name>
            <minimum-ant-version>1.6.5</minimum-ant-version>
            <source-roots>
                <root id="src.dir" name="Source Packages"/>
            </source-roots>
            <test-roots/>
        </data>
    </configuration>
</project>
```

#### B. Tệp cấu hình thuộc tính `nbproject/project.properties`
Khai báo toàn bộ các tham số môi trường, ràng buộc phiên bản Bytecode Java 1.5, đường dẫn thư viện `api.jar` thông qua biến môi trường `JC_HOME`, và siêu dữ liệu AID phục vụ Converter:
```properties
# ===================================================================
# Thong tin chung cua du an
# ===================================================================
application.title=Calculator
application.vendor=HVKTMM
build.dir=build
build.classes.dir=${build.dir}/classes
dist.dir=dist
dist.jar=${dist.dir}/Calculator.jar

# ===================================================================
# Rang buoc phien ban ma nguon va Bytecode muc tieu
# ===================================================================
src.dir=src
javac.source=1.5
javac.target=1.5
javac.compilerargs=-g -encoding UTF-8
javac.deprecation=false

# ===================================================================
# Phan giai Classpath va thu vien Java Card SDK api.jar
# ===================================================================
jc.home=${env.JC_HOME}
file.reference.api.jar=${jc.home}/lib/api.jar
javac.classpath=${file.reference.api.jar}
run.classpath=${javac.classpath}:${build.classes.dir}
platform.active=default_platform

# ===================================================================
# Thong so dinh danh Java Card Applet (Phuc vu cong cu Converter)
# ===================================================================
package.name=bai1.MTBT
package.aid=11:22:33:44:55:00
package.version=1.0
applet.name=bai1.MTBT.Calculator
applet.aid=11:22:33:44:55:00:00
```

#### C. Tệp kịch bản điều khiển biên dịch `build.xml`
Kịch bản tự động hóa đảm bảo phân giải biến `JC_HOME` linh hoạt (có cơ chế dự phòng fallback nếu hệ thống chưa đặt biến), thiết lập Classpath cho Converter, biên dịch `.java` thành `.class` và đóng gói thành tệp `.cap`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project name="Calculator" default="dist" basedir=".">
    <description>Kich ban Ant bien dich va dong goi CAP file cho Java Card Applet.</description>

    <!-- 1. Nap cac tep thuoc tinh cau hinh -->
    <property file="nbproject/private/project.properties"/>
    <property file="nbproject/project.properties"/>

    <!-- 2. Co che du phong (Fallback) an toan neu JC_HOME chua duoc dat -->
    <property environment="env"/>
    <condition property="jc.home" value="${env.JC_HOME}">
        <isset property="env.JC_HOME"/>
    </condition>
    <property name="jc.home" value="C:/Java_Card_Kit-2_2_2"/>

    <!-- 3. Thiet lap Classpath phuc vu cong cu Converter -->
    <path id="jc.tools.classpath">
        <pathelement location="${jc.home}/lib/tools.jar"/>
        <pathelement location="${jc.home}/lib/converter.jar"/>
        <pathelement location="${jc.home}/lib/api.jar"/>
    </path>

    <!-- 4. Target Khoi tao thu muc dich -->
    <target name="init">
        <mkdir dir="${build.classes.dir}"/>
        <mkdir dir="${dist.dir}"/>
    </target>

    <!-- 5. Target Don dep thu muc build cu -->
    <target name="clean">
        <delete dir="${build.dir}"/>
        <delete dir="${dist.dir}"/>
    </target>

    <!-- 6. Target Bien dich ma nguon Java (.java -> .class) -->
    <target name="compile" depends="init">
        <echo message="[COMPILING] Dang bien dich ma nguon Java Card Applet..."/>
        <javac srcdir="${src.dir}"
               destdir="${build.classes.dir}"
               source="${javac.source}"
               target="${javac.target}"
               includeantruntime="false"
               debug="true"
               encoding="UTF-8">
            <classpath>
                <pathelement location="${jc.home}/lib/api.jar"/>
            </classpath>
        </javac>
    </target>

    <!-- 7. Target Chuyen doi Bytecode sang CAP file (.class -> .cap) -->
    <target name="convert" depends="compile">
        <echo message="[CONVERTING] Chuyen doi Bytecode sang dinh dang Java Card CAP..."/>
        <java classname="com.sun.javacard.converter.Converter" fork="true" failonerror="true">
            <classpath refid="jc.tools.classpath"/>
            <arg line="-classdir ${build.classes.dir}"/>
            <arg line="-exportpath ${jc.home}/api_export_files"/>
            <arg line="-d ${dist.dir}"/>
            <arg line="-applet ${applet.aid} ${applet.name}"/>
            <arg line="${package.name} ${package.aid} ${package.version}"/>
        </java>
    </target>

    <!-- 8. Target Hoan tat goi san pham -->
    <target name="dist" depends="convert">
        <echo message="[BUILD SUCCESS] Da tao thanh cong goi CAP file tai thu muc: ${dist.dir}"/>
    </target>
</project>
```

---

### 2.3. Hướng dẫn Cấu hình Java Card Platform trên NetBeans 8.2 (Môi trường Phòng Lab)

Nếu bạn đang ngồi tại phòng máy thực hành của Học viện Kỹ thuật Mật mã (nơi cài đặt sẵn NetBeans IDE 8.2 có gói công cụ Oracle Java Card Plugin), hãy thực hiện quy trình thiết lập nền tảng chuyên dụng như sau:
1. Mở **NetBeans IDE 8.2**.
2. Trên thanh menu chính, chọn **Tools** $\rightarrow$ **Java Platforms**.
3. Cửa sổ **Java Platform Manager** xuất hiện. Tại góc dưới bên trái, nhấp nút **Add Platform...**.
4. **Bước 1 (Select Platform Type)**:
   - Chọn mục **Java Card Platform** $\rightarrow$ Nhấp nút **Next >**.
5. **Bước 2 (Platform Location)**:
   - Nhấp nút **Browse...** và duyệt đến thư mục cài đặt SDK: `C:\Java_Card_Kit-2_2_2`.
   - NetBeans sẽ tự động quét thư mục và nhận diện các thành phần:
     - Thư viện API: `lib/api.jar`.
     - Các công cụ mô phỏng: `bin/cref.exe` và `bin/jcwde.bat`.
   - Khung **Platform Name** tự động điền: `Java Card 2.2.2 Platform`.
   - Khung **Default Device**: Lựa chọn thiết bị giả lập mong muốn (chọn `cref` hoặc `jcwde`).
6. **Bước 3 (Hoàn tất)**:
   - Nhấp nút **Finish**.
   - Nền tảng `Java Card 2.2.2 Platform` xuất hiện trong danh sách nền tảng. Nhấp **Close** để đóng hộp thoại.

---

### 2.4. Hướng dẫn Cấu hình trên Apache NetBeans Hiện đại (Phương pháp Universal JDK 8)

Đối với sinh viên thực hành trên máy tính cá nhân sử dụng các phiên bản NetBeans mới (Apache NetBeans 12, 17, 21, 25), do plugin Java Card cũ không còn tương thích, chúng ta áp dụng **Phương pháp Nền tảng Toàn cầu (Universal Platform Setup)**:
1. Trên menu NetBeans, chọn **Tools** $\rightarrow$ **Java Platforms** $\rightarrow$ Nhấp nút **Add Platform...**.
2. Chọn loại nền tảng: **Java Standard Edition** $\rightarrow$ Nhấp **Next >**.
3. Duyệt đến thư mục cài đặt JDK 1.8 trên máy tính của bạn (ví dụ: `C:\Program Files\Java\jdk1.8.0_xxx` hoặc `C:\Program Files (x86)\Java\jdk1.8.0_xxx`).
4. Đặt tên nền tảng là: **`JDK 1.8`** $\rightarrow$ Nhấp nút **Finish** $\rightarrow$ Nhấp **Close**.

Nhờ kiến trúc dự án `j2seproject`, NetBeans sẽ sử dụng trình biên dịch của JDK 1.8 để dịch mã nguồn Java với tham số `-target 1.5`, sau đó Ant sẽ tự động kích hoạt `converter.jar` mà không đòi hỏi bất kỳ plugin phụ thuộc nào.

---

### 2.5. Mở Đồng thời 5 Dự án Thực hành trong NetBeans

Để làm việc đồng thời với toàn bộ các bài tập trong học phần:
1. Vào menu **File** $\rightarrow$ **Open Project...** (hoặc nhấn tổ hợp phím **`Ctrl + Shift + O`**).
2. Trong hộp thoại duyệt thư mục, tìm đến đường dẫn: `c:\Users\cuonghayho\Documents\HocTap\SmartCard\BaiThucHanh1`.
3. Giữ phím **`Ctrl`** trên bàn phím và nhấp chọn đồng thời cả 5 thư mục dự án:
   - `Calculator` *(Máy tính bỏ túi 4 phép tính)*
   - `Bai1` *(In câu chào "Xin chao, KMA")*
   - `Bai2` *(Quản lý Họ tên và Ngày sinh)*
   - `Bai3` *(Tính diện tích Hình vuông và Hình chữ nhật)*
   - `Bai4` *(Quản lý Hồ sơ Sinh viên)*
4. Nhấp nút **Open Project**.
5. Quan sát thanh điều hướng **Projects** bên góc trái màn hình NetBeans: Cả 5 dự án sẽ xuất hiện đồng thời với biểu tượng tách cà phê Java tiêu chuẩn, sẵn sàng để lập trình và gỡ lỗi.

---

### 2.6. Chẩn đoán và Xử lý Lỗi "Broken References" (Thiếu Thư viện SDK)

Nếu trên biểu tượng của một hoặc nhiều dự án xuất hiện **hình tam giác màu vàng có dấu chấm than (!)**, điều đó đồng nghĩa NetBeans chưa tìm thấy tệp thư viện `api.jar` do đường dẫn SDK bị lệch.

#### Cách 1: Khắc phục triệt để bằng biến môi trường hệ thống (Khuyên dùng)
- Đảm bảo biến hệ thống `JC_HOME` đã được tạo và trỏ chính xác vào `C:\Java_Card_Kit-2_2_2` như hướng dẫn tại Mục 1.5.
- Khởi động lại NetBeans IDE. NetBeans sẽ tự động phân giải biểu thức `${env.JC_HOME}/lib/api.jar` và xóa sạch toàn bộ các dấu tam giác cảnh báo vàng.

#### Cách 2: Khắc phục thủ công qua giao diện người dùng (GUI)
1. Nhấp chuột phải vào tên dự án có cảnh báo vàng (ví dụ `Calculator`) $\rightarrow$ Chọn dòng **Resolve Reference Problems...** (hoặc chọn **Properties**).
2. Hộp thoại **Project Properties** mở ra, chọn danh mục **Libraries** ở cây thư mục bên trái:
   - Tại thẻ **Compile**, nếu mục `api.jar` bị tô màu đỏ hoặc có dòng chú thích *(missing)*, hãy nhấp chọn dòng đó và nhấn nút **Remove**.
   - Nhấp nút **Add JAR/Folder...**.
   - Duyệt đến tệp: `C:\Java_Card_Kit-2_2_2\lib\api.jar` $\rightarrow$ Nhấp **Open**.
3. Tại khung chọn **Java Platform** (phía trên cùng của thẻ Libraries): Chọn `JDK 1.8` hoặc `Default Platform`.
4. Chuyển sang danh mục **Sources** ở cột bên trái: Xác nhận mục **Source/Binary Format** đang được chọn là `JDK 5` hoặc `JDK 8`.
5. Nhấp nút **OK**. Dấu chấm than màu vàng sẽ lập tức biến mất, mã nguồn trong thẻ `src/` sẽ hiển thị màu cú pháp chuẩn và không còn bất kỳ dấu gạch đỏ nào.

---

### 2.7. Quy trình Biên dịch và Đóng gói Tệp CAP (`Clean and Build`)

Sau khi giải quyết xong các liên kết thư viện, tiến hành chạy thử quy trình biên dịch toàn bộ hệ thống:
1. Nhấp chuột phải vào dự án `Calculator` trên cửa sổ Projects $\rightarrow$ Chọn lệnh **Clean and Build** (hoặc nhấn tổ hợp phím **`Shift + F11`**).
2. Quan sát khung **Output** ở góc dưới màn hình. Tiến trình Ant sẽ thực hiện tuần tự:
   ```text
   init:
   Deleting directory C:\...\BaiThucHanh1\Calculator\build
   Deleting directory C:\...\BaiThucHanh1\Calculator\dist
   compile:
   [COMPILING] Dang bien dich ma nguon Java Card Applet...
   Compiling 1 source file to C:\...\BaiThucHanh1\Calculator\build\classes
   convert:
   [CONVERTING] Chuyen doi Bytecode sang dinh dang Java Card CAP...
   Java Card 2.2.2 Class File Converter
   Copyright (c) 2006 Sun Microsystems, Inc. All rights reserved.
   conversion completed with 0 errors and 0 warnings.
   dist:
   [BUILD SUCCESS] Da tao thanh cong goi CAP file tai thu muc: dist
   BUILD SUCCESSFUL (total time: 1 second)
   ```
3. Mở thư mục dự án trên ổ đĩa: Kiểm tra thư mục `dist/`, bạn sẽ thấy các tệp sản phẩm nhị phân hoàn chỉnh gồm `Calculator.cap`, `Calculator.exp`, và `Calculator.jca`. Gói tệp này đã hoàn toàn sẵn sàng để nạp vào bộ mô phỏng hoặc nạp trực tiếp lên chip thẻ vật lý thông qua chuẩn GlobalPlatform.

---

## MỤC 3: CẤU HÌNH & KHỞI CHẠY BỘ MÔ PHỎNG (CREF VÀ JCWDE)

### 3.1. Tổng quan Kiến trúc Bộ Mô phỏng Java Card & Sơ đồ Luồng Socket

Trong môi trường phát triển Java Card Classic (JCDK 2.2.2), do thẻ vật lý có giới hạn về chu kỳ ghi EEPROM và khó can thiệp sâu vào thanh ghi nội tại, toàn bộ chu trình kiểm thử và gỡ lỗi được thực hiện thông qua hai bộ mô phỏng máy ảo:
1. **CREF (C Reference Implementation)**: Trình mô phỏng viết bằng ngôn ngữ C native, mô phỏng sát sao nhất với phần cứng chip thật.
2. **JCWDE (Java Card Workstation Development Environment)**: Trình mô phỏng viết bằng ngôn ngữ Java SE, tối ưu hóa tuyệt đối cho việc gỡ lỗi mã nguồn tương tác.

Cả hai bộ mô phỏng này đóng vai trò là một máy chủ mạng (TCP Server) lắng nghe kết nối APDU từ công cụ gửi lệnh (**APDUTool**) trên cổng TCP mặc định **`9025`**. Riêng bộ mô phỏng **`jcwde`** (thực thi trên Java Virtual Machine máy trạm) còn mở thêm cổng TCP gỡ lỗi **`9026`** để kết nối với trình gỡ lỗi JPDA của NetBeans IDE.

#### Sơ đồ Kiến trúc Truyền thông 3 Tầng:

```
+-----------------------------------------------------------------------------------+
|                                 NETBEANS IDE                                      |
|  - Trình biên dịch mã nguồn (javac -g) phát sinh .class có bảng ký hiệu debug     |
|  - Trình gỡ lỗi Java Debugger (kết nối JPDA qua TCP Socket Port 9026)             |
|  - Giao diện giám sát biến Variables, biểu thức Watches và ngăn xếp Call Stack    |
+-----------------------------------------------------------------------------------+
             |                                                       |
 [Kênh JPDA JDWP: Port 9026]                         [Kênh APDU Socket: Port 9025]
             |                                                       |
             v                                                       v
+-------------------------------------------+       +-------------------------------+
|       BỘ MÔ PHỎNG (SIMULATOR SERVER)      |       |      THIẾT BỊ ĐẦU CUỐI ẢO     |
|                                           |       |           (APDUTOOL)          |
| [Tùy chọn A: JCWDE (Khuyên dùng Debug)]   | <==== | - Đọc kịch bản lệnh (*.scr)   |
| - Thực thi trên Java SE JVM máy trạm      |       | - Gửi Command APDU (Port 9025)|
| - Nạp .class trực tiếp qua jcwde.app      |       | - Nhận Response APDU + SW     |
| - Hỗ trợ bắt Breakpoint dòng mã nguồn     |       | - In kết quả ra Output Log    |
|                                           |       +-------------------------------+
| [Tùy chọn B: CREF (Nghiệm thu CAP)]       |
| - Ứng dụng C native (cref.exe)            |
| - Nạp gói CAP qua installer script        |
| - Lưu trữ ảnh EEPROM file-backed          |
+-------------------------------------------+
```

---

### 3.2. Bộ Mô phỏng C-Language Runtime Environment (`cref`)

#### A. Bản chất kỹ thuật & Mô hình 3 phân vùng bộ nhớ
`cref.exe` là một chương trình thực thi mã máy 32-bit x86 viết bằng C thuần túy, đóng vai trò là một máy ảo Java Card Virtual Machine (JCVM) và Java Card Runtime Environment (JCRE) độc lập. `cref` tái hiện chân thực 3 vùng nhớ vật lý của một vi điều khiển bảo mật:
- **ROM**: Lưu trữ mã nhị phân của hệ điều hành thẻ, máy ảo JCVM và các gói API chuẩn (`javacard.framework`, `javacard.security`).
- **RAM**: Dung lượng hạn chế, lưu trữ ngăn xếp thực thi (Call Stack), bộ đệm C-APDU toàn cục và các mảng Transient RAM (`CLEAR_ON_RESET`, `CLEAR_ON_DESELECT`).
- **EEPROM**: Vùng nhớ bất biến lưu trữ mã Applet đã cài đặt, các đối tượng bền vững (Persistent Objects) và số dư/dữ liệu tài khoản.

#### B. Cơ chế lưu ảnh EEPROM bền vững (File-backed Persistence)
`cref` sở hữu tính năng đặc thù: Toàn bộ trạng thái ô nhớ của vùng EEPROM có thể được ánh xạ và lưu trữ thành một tệp nhị phân trên đĩa cứng của máy tính:
- Khi khởi chạy với cờ `-o <tên_tệp>`, khi nhận lệnh tắt nguồn (`powerdown;`), `cref` sẽ xả toàn bộ dữ liệu EEPROM ra tệp ảnh đĩa.
- Khi khởi chạy với cờ `-i <tên_tệp>`, `cref` sẽ nạp lại nguyên vẹn trạng thái bộ nhớ của các Applet đã cài đặt trước đó mà không cần thực hiện lại quy trình nạp gói CAP.

#### C. Bảng tham số dòng lệnh cốt lõi của `cref.exe`:

| Tham số | Ý nghĩa kỹ thuật | Ví dụ thực tế |
| :--- | :--- | :--- |
| `-p <port>` | Chỉ định cổng TCP mà `cref` mở để lắng nghe lệnh APDU (mặc định: `9025`). | `cref.exe -p 9025` |
| `-o <file>` | Tên tệp lưu ảnh nhị phân trạng thái EEPROM khi ngắt nguồn thẻ ảo. | `cref.exe -o eeprom_image` |
| `-i <file>` | Tên tệp ảnh EEPROM cần nạp lại vào bộ nhớ khi khởi động. | `cref.exe -i eeprom_image` |
| `-e <size>` | Thiết lập dung lượng bộ nhớ EEPROM mô phỏng (tính bằng byte, ví dụ 65536 = 64KB). | `cref.exe -e 65536` |
| `-b` | Chế độ Batch: In bảng tổng kết tần suất thực thi các lệnh bytecode sau khi tắt. | `cref.exe -b` |
| `-v` | Chế độ Verbose: In thông báo chi tiết từng bước nạp và cấp phát vùng nhớ. | `cref.exe -v` |
| `-nomemory` | Tắt thông báo in dung lượng bộ nhớ còn trống khi kết thúc phiên làm việc. | `cref.exe -nomemory` |

#### D. Hướng dẫn khởi chạy `cref` từng bước:
1. Mở cửa sổ Command Prompt (cmd) và di chuyển vào thư mục dự án `Calculator`:
   ```cmd
   cd /d C:\Users\cuonghayho\Documents\HocTap\SmartCard\BaiThucHanh1\Calculator
   ```
2. Khởi chạy `cref.exe` lắng nghe trên cổng `9025` và xuất ảnh EEPROM ra tệp `calc.img`:
   ```cmd
   "%JC_HOME%\bin\cref.exe" -p 9025 -o calc.img
   ```
3. Màn hình console sẽ xuất hiện thông điệp sẵn sàng:
   ```text
   Java Card 2.2.2 C Reference Implementation Simulator
   Listening on TCP/IP port 9025...
   Ready for APDU commands.
   ```
4. Lúc này, simulator đã sẵn sàng tiếp nhận kết nối socket từ công cụ `apdutool`. Khi nhận lệnh `powerdown;`, `cref` sẽ tự động đóng kết nối, lưu tệp `calc.img` và thoát.

---

### 3.3. Bộ Mô phỏng Java Card Workstation Development Environment (`jcwde`)

#### A. Bản chất kỹ thuật & Ưu thế vượt trội khi Debug
`jcwde` là bộ mô phỏng máy ảo Java Card được viết hoàn toàn bằng ngôn ngữ Java SE (lớp chính `com.sun.javacard.jcwde.Main`), chạy trực tiếp trên nền Java Virtual Machine (JVM) của máy trạm.

**Ưu điểm vượt trội của `jcwde` trong quá trình thực hành và gỡ lỗi:**
1. **Không cần chuyển đổi CAP**: `jcwde` không đòi hỏi phải nạp tệp `.cap`. Nó nạp trực tiếp các tệp mã máy `.class` do `javac` biên dịch trong thư mục `build/classes`.
2. **Hỗ trợ gỡ lỗi mã nguồn hoàn hảo (Full Source-Level Debugging)**: Vì chạy trên JVM chuẩn của Java SE, chúng ta có thể kích hoạt cơ chế gỡ lỗi chuẩn **JPDA (Java Platform Debugger Architecture)** qua cổng TCP **`9026`**. NetBeans Debugger có thể gắn kết trực tiếp vào cổng này, cho phép sinh viên đặt Breakpoint trực tiếp trên từng dòng mã nguồn `.java`, tạm dừng luồng, xem giá trị biến trong mảng đệm, và thực thi từng bước (`F8`, `F7`).

#### B. Cơ chế Pre-masked ROM qua tệp cấu hình `jcwde.app`
`jcwde` hoạt động theo nguyên lý giả lập các Applet được "đúc sẵn trong ROM thẻ" (Masked Applets). Danh sách các lớp Applet được cài đặt và mã định danh AID tương ứng của chúng được định nghĩa tường minh trong một tệp văn bản thuần túy có tên là **`jcwde.app`**.

**Quy tắc cú pháp của `jcwde.app`:**
- Mỗi dòng định nghĩa duy nhất một Applet theo cấu trúc:
  ```text
  <Tên_Gói_Và_Lớp_Đầy_Đủ> <Mã_AID_Thập_Lục_Phân>
  ```
- Tên lớp phải là tên tường minh bao gồm cả tiền tố package (Fully Qualified Class Name).
- Mã AID biểu diễn dưới dạng các byte hex có tiền tố `0x` và phân tách bằng dấu hai chấm `:`.
- Dấu `#` hoặc `//` ở đầu dòng biểu thị dòng ghi chú thích.

---

### 3.4. Toàn văn Tệp Cấu hình `jcwde.app` cho Toàn bộ 5 Dự án Thực hành

Dưới đây là nội dung hoàn chỉnh của tệp cấu hình `jcwde.app` được thiết lập tập trung tại thư mục `BaiThucHanh1` (hoặc đặt trong thư mục từng project) để khởi chạy mô phỏng đồng thời cả 5 bài tập:

```properties
# ===================================================================
# TIEP CAU HINH SIMULATOR JCWDE - BAI THUC HANH SO 1 (HOC VIEN KMA)
# File: jcwde.app
# ===================================================================

# 1. Calculator Applet (May tinh bo tui 4 phep tinh: Cong, Tru, Nhan, Chia)
# AID: 11 22 33 44 55 00 00
bai1.MTBT.Calculator 0x11:0x22:0x33:0x44:0x55:0x00:0x00

# 2. Bai tap 1: Applet in thong diep loi chao "Xin chao, KMA"
# AID: 11 22 33 44 55 01 01
baithuchanh1.bai1.Bai1Applet 0x11:0x22:0x33:0x44:0x55:0x01:0x01

# 3. Bai tap 2: Applet quan ly Ho ten va Ngay sinh co dinh
# AID: 11 22 33 44 55 02 01
baithuchanh1.bai2.Bai2Applet 0x11:0x22:0x33:0x44:0x55:0x02:0x01

# 4. Bai tap 3: Applet tinh dien tich hinh hoc (Hinh vuong & Hinh chu nhat)
# AID: 11 22 33 44 55 03 01
baithuchanh1.bai3.Bai3Applet 0x11:0x22:0x33:0x44:0x55:0x03:0x01

# 5. Bai tap 4: Applet nhap va boc tach ho so sinh vien (MaSV, Ten, NgaySinh, Que)
# AID: 11 22 33 44 55 04 01
baithuchanh1.bai4.Bai4Applet 0x11:0x22:0x33:0x44:0x55:0x04:0x01
```

#### Cú pháp dòng lệnh khởi chạy `jcwde` hỗ trợ NetBeans Debugger:
Để kích hoạt chế độ gỡ lỗi JPDA trên cổng `9026` đồng thời mở cổng nhận lệnh APDU trên cổng `9025`, mở Command Prompt và thực thi câu lệnh chuẩn sau:

```cmd
java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=9026,suspend=n -classpath "%JC_HOME%\lib\jcwde.jar;%JC_HOME%\lib\apduio.jar;%JC_HOME%\lib\tools.jar;%JC_HOME%\lib\api.jar;build\classes" com.sun.javacard.jcwde.Main -p 9025 jcwde.app
```

> **Mẹo kỹ thuật về Classpath Wildcard:** Trên các phiên bản Java SE hỗ trợ ký tự đại diện wildcard trong classpath (từ Java SE 6 trở lên), bạn có thể viết ngắn gọn:
> ```cmd
> java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=9026,suspend=n -classpath "%JC_HOME%\lib\*;build\classes" com.sun.javacard.jcwde.Main -p 9025 jcwde.app
> ```
> Tuy nhiên, việc khai báo tường minh từng tệp JAR (`jcwde.jar`, `apduio.jar`, `tools.jar`, `api.jar`) như câu lệnh trên luôn là giải pháp an toàn tuyệt đối và tương thích 100% trên mọi phiên bản JVM.

**Giải mã các thành phần và tham số cốt lõi:**
- `-Xdebug -Xrunjdwp`: Bật kiến trúc gỡ lỗi máy ảo Java (JPDA / JDWP).
- `transport=dt_socket`: Sử dụng kênh truyền thông qua giao thức Socket TCP.
- `server=y`: JVM đóng vai trò máy chủ chờ NetBeans kết nối vào.
- `address=9026`: Cổng mạng dành riêng cho trình gỡ lỗi NetBeans IDE (**JPDA Port**).
- `suspend=n`: Không đóng băng JVM ngay lúc khởi động, cho phép `jcwde` sẵn sàng lắng nghe APDU ngay lập tức.
- `-classpath "..."`:
  - `jcwde.jar`: Chứa mã bytecode thực thi chính của bộ mô phỏng (`com.sun.javacard.jcwde.Main`).
  - `apduio.jar`: Thư viện quản lý kênh truyền thông socket cho phép tiếp nhận khung tin APDU qua mạng TCP/IP.
  - `tools.jar`: Thư viện tiện ích và phân tích hạ tầng JCDK.
  - `api.jar`: Chứa toàn bộ giao diện và lớp API chuẩn hệ thống Java Card (`javacard.framework.*`,...).
  - `build\classes`: Thư mục chứa các tệp bytecode `.class` của Applet đã được NetBeans biên dịch.
- `com.sun.javacard.jcwde.Main`: Lớp điểm vào (entry point) của bộ mô phỏng `jcwde`.
- `-p 9025`: Cổng mạng dành riêng cho việc truyền nhận khung tin APDU (**APDU Port**).
- `jcwde.app`: Tệp cấu hình kịch bản mô tả danh sách Applet và ánh xạ AID nạp vào máy ảo.

Khi khởi động thành công, màn hình sẽ thông báo:
```text
VM Started: Java Card Workstation Development Environment, Version 2.2.2
Listening for JPDA connection at port: 9026
jcwde is listening for T=0 APDU's on TCP/IP port 9025.
Ready to process APDU commands.
```

---

### 3.5. Bảng So sánh Chuyên sâu giữa `cref` và `jcwde` (7 Tiêu chí Kỹ thuật)

| Tiêu chí Kỹ thuật | `cref` (C Reference Implementation) | `jcwde` (Workstation Dev Environment) |
| :--- | :--- | :--- |
| **1. Bản chất thực thi** | Ứng dụng mã máy C native 32-bit (`cref.exe`), thông dịch trực tiếp bytecode nhị phân của JCVM. | Ứng dụng Java SE chạy trên JVM máy trạm (`com.sun.javacard.jcwde.Main`). |
| **2. Dữ liệu nạp đầu vào** | Gói tệp nhị phân CAP (`.cap`) nạp qua tệp lệnh cài đặt script. | Tệp mã máy `.class` nạp trực tiếp từ `CLASSPATH` thông qua tệp cấu hình `jcwde.app`. |
| **3. Mô hình phân vùng nhớ** | Mô phỏng phân tách vật lý nghiêm ngặt giữa ROM, RAM và EEPROM. | Cấp phát đối tượng trực tiếp trên Heap của JVM máy tính trạm; không giới hạn cứng kích thước bộ nhớ. |
| **4. Tính bền vững (Persistence)**| Hỗ trợ lưu và khôi phục trạng thái bộ nhớ EEPROM ra tệp ảnh nhị phân đĩa cứng (`-i`, `-o`). | Không lưu đĩa (Volatile in-memory); mọi trạng thái và dữ liệu thẻ mất sạch khi dừng tiến trình JVM. |
| **5. Khả năng Gỡ lỗi (Debugging)**| Khó gỡ lỗi mã Java trực tiếp; đòi hỏi cầu nối phần cứng hoặc proxy phiên dịch tín hiệu. | **Hỗ trợ gỡ lỗi tối ưu tuyệt đối**: Gắn kết trực tiếp NetBeans JPDA qua cổng socket 9026, bắt Breakpoint từng dòng code. |
| **6. Độ tương đồng với thẻ thật** | **Rất cao (High Fidelity)**: Kiểm tra nghiêm ngặt Bytecode Verification, tràn Commit Buffer, và xé thẻ. | **Mức độ chức năng (Functional Level)**: Tối ưu cho việc kiểm tra thuật toán logic và luồng điều khiển APDU. |
| **7. Tình huống khuyến nghị** | Dùng trong giai đoạn **Nghiệm thu gói CAP cuối cùng** trước khi phát hành lên chip vật lý. | Dùng trong giai đoạn **Phát triển mã nguồn, Thực hành bài tập trên lớp và Gỡ lỗi Breakpoint**. |

---

### 3.6. Công cụ Phát Kịch bản `apdutool` & Cú pháp Tệp Kịch bản `.scr`

`apdutool` đóng vai trò là một thiết bị chấp nhận thẻ ảo (Virtual CAD / Host Terminal). Công cụ đọc các gói tin C-APDU từ một tệp văn bản kịch bản có đuôi `.scr` (Script file), thiết lập luồng socket TCP gửi tới cổng `9025` của simulator, tiếp nhận các gói tin R-APDU phản hồi và hiển thị trực quan lên màn hình.

**Cú pháp dòng lệnh thực thi:**
```cmd
apdutool.bat [-options] <tên_kịch_bản.scr>
```

#### Bảng tham số dòng lệnh của `apdutool.bat`:
| Tham số | Ý nghĩa kỹ thuật | Ví dụ thực tế |
| :--- | :--- | :--- |
| `-p <port>` | Chỉ định cổng TCP của simulator cần kết nối (mặc định: `9025`). | `apdutool -p 9025 test.scr` |
| `-h <host>` | Địa chỉ IP hoặc tên miền máy chủ simulator (mặc định: `localhost`). | `apdutool -h 127.0.0.1 test.scr` |
| `-t0` | Sử dụng giao thức truyền thông T=0 (hướng ký tự). | `apdutool -t0 test.scr` |
| `-t1` | Sử dụng giao thức truyền thông T=1 (hướng khối, mặc định). | `apdutool -t1 test.scr` |
| `-o <file>` | Xuất toàn bộ nhật ký truyền nhận gói tin ra tệp văn bản. | `apdutool -o ket_qua.log test.scr` |
| `-nobanner` | Tắt in thông tin bản quyền và biểu ngữ chào của Oracle/Sun. | `apdutool -nobanner test.scr` |
| `-verbose` | In thông tin chi tiết từng byte truyền nhận tầng vật lý. | `apdutool -verbose test.scr` |

#### 5 Quy tắc Cú pháp Bất biến của Tệp Kịch bản `.scr`:
1. **Dấu chấm phẩy kết thúc lệnh (`;`)**: Bất kỳ dòng lệnh điều khiển (`powerup;`, `powerdown;`) hay dòng dữ liệu C-APDU nào đều **bắt buộc phải kết thúc bằng dấu chấm phẩy `;`**. Nếu thiếu, `apdutool` sẽ báo lỗi cú pháp và dừng kịch bản ngay lập tức.
2. **Lệnh cấp nguồn khởi tạo (`powerup;`)**: Phải luôn là lệnh đầu tiên trong kịch bản để kích hoạt chu trình khởi động thẻ ảo và nhận chuỗi byte Answer To Reset (ATR).
3. **Cú pháp gói tin C-APDU**: Biểu diễn các byte tiêu đề và dữ liệu dưới dạng số thập lục phân (có thể viết dạng `0x00` hoặc viết hex liền `00` phân cách bằng khoảng trắng):
   `CLA INS P1 P2 [Lc [Data...]] [Le];`
4. **Lệnh ngắt nguồn kết thúc (`powerdown;`)**: Lệnh cuối cùng trong kịch bản để ngắt kết nối socket, ra lệnh cho simulator lưu trạng thái (nếu có) và đóng phiên làm việc an toàn.
5. **Ghi chú thích (Comments)**: Được phép sử dụng cú pháp chú thích của ngôn ngữ C/Java: `// chú thích 1 dòng` hoặc `/* chú thích nhiều dòng */`.

---

### 3.7. Toàn văn Bộ Kịch bản `.scr` Thực tế & Lệnh Console Tương tác cho 5 Dự án

Dưới đây là toàn bộ mã kịch bản kiểm thử `.scr` được lưu trữ trong thư mục `scripts/` của từng dự án, kèm cú pháp dòng lệnh Console tương tác như được mô tả trong giáo trình bài giảng:

---

#### KỊCH BẢN 1: CALCULATOR APPLET (MÁY TÍNH BỎ TÚI)
* **Vị trí tệp**: `Calculator/scripts/test_calculator.scr`
* **Package**: `bai1.MTBT` | **Applet AID**: `11 22 33 44 55 00 00` | **CLA**: `0xA0`
* **Bảng mã INS**: `0x00` (Cộng), `0x01` (Trừ), `0x02` (Nhân), `0x03` (Chia).

```text
// ===================================================================
// KICH BAN KIEM THU CALCULATOR APPLET
// File: Calculator/scripts/test_calculator.scr
// ===================================================================

// 1. Cap nguon the va nhan chuoi ATR
powerup;

// 2. Chon Applet Calculator (AID: 11 22 33 44 55 00 00)
// Ky vong: SW = 90 00 (ISO7816.SW_NO_ERROR)
0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x00 0x00 0x7F;

// 3. Phep Cong (INS=00): P1 = 0x02 (2), P2 = 0x03 (3), Le = 0x02
// Tinh toan: 2 + 3 = 5 (0x0005)
// Ky vong Data: 00 05 | Ky vong SW: 90 00
0xA0 0x00 0x02 0x03 0x02;

// 4. Phep Tru (INS=01): P1 = 0x05 (5), P2 = 0x02 (2), Le = 0x02
// Tinh toan: 5 - 2 = 3 (0x0003)
// Ky vong Data: 00 03 | Ky vong SW: 90 00
0xA0 0x01 0x05 0x02 0x02;

// 5. Phep Nhan (INS=02): P1 = 0x02 (2), P2 = 0x03 (3), Le = 0x02
// Tinh toan: 2 * 3 = 6 (0x0006)
// Ky vong Data: 00 06 | Ky vong SW: 90 00
0xA0 0x02 0x02 0x03 0x02;

// 6. Phep Chia (INS=03): P1 = 0x09 (9), P2 = 0x03 (3), Le = 0x02
// Tinh toan: 9 / 3 = 3 (0x0003)
// Ky vong Data: 00 03 | Ky vong SW: 90 00
0xA0 0x03 0x09 0x03 0x02;

// 7. Kiem thu phong thu: Phep chia cho 0 (P1 = 0x09, P2 = 0x00)
// Ky vong SW trong ma nguon Calculator.java thuc te: 69 84 (ISO7816.SW_DATA_INVALID)
// (Luu y: Trong mot so kich ban phong thu theo chuan tham so ISO 7816-4, ma SW co the quy uoc la 6A 86 - SW_INCORRECT_P1P2)
0xA0 0x03 0x09 0x00 0x02;

// 8. Ngat nguon the ket thuc phien
powerdown;
```

*Cú pháp tương ứng trên Interactive Console (Giáo trình Trang 17 - 18):*
```text
/select 11223344550000
/send a0000203
/send a0010502
/send a0020203
/send a0030903
/send a0030900
```

---

#### KỊCH BẢN 2: BÀI TẬP 1 APPLET (XIN CHÀO, KMA)
* **Vị trí tệp**: `Bai1/scripts/test_bai1.scr`
* **Package**: `baithuchanh1.bai1` | **Applet AID**: `11 22 33 44 55 01 01` | **CLA**: `0xA0`
* **Mã INS**: `0x01` (Xuất chuỗi chào mừng "Xin chao, KMA" - 13 bytes ASCII: `58 69 6E 20 63 68 61 6F 2C 20 4B 4D 41`).

```text
// ===================================================================
// KICH BAN KIEM THU BAI 1 APPLET (XIN CHAO, KMA)
// File: Bai1/scripts/test_bai1.scr
// ===================================================================

powerup;

// 1. Chon Applet Bai 1 (AID: 11 22 33 44 55 01 01)
// Ky vong: SW = 90 00
0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x01 0x01 0x7F;

// 2. Xuat chuoi loi chao (INS=01, Le=0x0D = 13 bytes)
// Ky vong Data: 58 69 6E 20 63 68 61 6F 2C 20 4B 4D 41
// Ky vong SW: 90 00
0xA0 0x01 0x00 0x00 0x0D;

powerdown;
```

*Cú pháp tương ứng trên Interactive Console:*
```text
/select 11223344550101
/send a00100000d
```

---

#### KỊCH BẢN 3: BÀI TẬP 2 APPLET (HỌ TÊN & NGÀY SINH)
* **Vị trí tệp**: `Bai2/scripts/test_bai2.scr`
* **Package**: `baithuchanh1.bai2` | **Applet AID**: `11 22 33 44 55 02 01` | **CLA**: `0xA0`
* **Mã INS**:
  - `0x01`: In Họ tên ("Nguyen Van A" - 12 bytes ASCII: `4E 67 75 79 65 6E 20 56 61 6E 20 41`, $L_e = 0x0C$).
  - `0x02`: In Ngày sinh ("01/01/2000" - 10 bytes ASCII: `30 31 2F 30 31 2F 32 30 30 30`, $L_e = 0x0A$).
  - `0x03`: In kết hợp cả hai có dấu cách phân cách (23 bytes ASCII: `4E 67 75 79 65 6E 20 56 61 6E 20 41 20 30 31 2F 30 31 2F 32 30 30 30`, $L_e = 0x17$).
  - `0x10`: Lệnh tham số hóa qua $P1$ ($P1 = 0x01$: Họ tên, $P1 = 0x02$: Ngày sinh, $P1 = 0x03$: Cả hai; $P2 = 0x00$).

```text
// ===================================================================
// KICH BAN KIEM THU BAI 2 APPLET (HO TEN & NGAY SINH)
// File: Bai2/scripts/test_bai2.scr
// ===================================================================

powerup;

// 1. Chon Applet Bai 2 (AID: 11 22 33 44 55 02 01)
// Ky vong: SW = 90 00
0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x02 0x01 0x7F;

// 2. Lay Ho ten (INS=01, Le=0x0C = 12 bytes)
// Ky vong Data: 4E 67 75 79 65 6E 20 56 61 6E 20 41 ("Nguyen Van A") | SW: 90 00
0xA0 0x01 0x00 0x00 0x0C;

// 3. Lay Ngay sinh (INS=02, Le=0x0A = 10 bytes)
// Ky vong Data: 30 31 2F 30 31 2F 32 30 30 30 ("01/01/2000") | SW: 90 00
0xA0 0x02 0x00 0x00 0x0A;

// 4. Lay Ca Ho ten va Ngay sinh ket hop (INS=03, Le=0x17 = 23 bytes)
// Ky vong Data: 4E 67 75 79 65 6E 20 56 61 6E 20 41 20 30 31 2F 30 31 2F 32 30 30 30 | SW: 90 00
0xA0 0x03 0x00 0x00 0x17;

// 5. Lay thong tin qua lenh dieu phoi tham so (INS=10, P1=0x03 - Ca hai, Le=0x17)
// Ky vong Data: 4E 67 75 79 65 6E 20 56 61 6E 20 41 20 30 31 2F 30 31 2F 32 30 30 30 | SW: 90 00
0xA0 0x10 0x03 0x00 0x17;

powerdown;
```

*Cú pháp tương ứng trên Interactive Console:*
```text
/select 11223344550201
/send a00100000c
/send a00200000a
/send a003000017
/send a010030017
```

> **Ghi chú Sư phạm Đối sánh Biến thể Dữ liệu Bài tập 2:**
> - **Biến thể chuẩn hóa cài đặt trong dự án (`Bai2Applet.java` & `test_bai2.scr`)**: Cài đặt chuỗi họ tên đầy đủ `"Nguyen Van A"` (12 bytes ASCII) và chuỗi ngày sinh định dạng chuẩn `"01/01/2000"` (10 bytes ASCII); khi ghép cả hai có khoảng trắng `0x20` phân cách sẽ trả về tổng cộng 23 bytes ($L_e = 0x17$). Đây là phiên bản hoàn chỉnh hỗ trợ cả INS trực tiếp (`0x01`, `0x02`, `0x03`) lẫn INS điều phối qua tham số (`0x10`).
> - **Biến thể rút gọn trong slide bài giảng (Slide 12)**: Sử dụng họ tên viết tắt `"N.V.ANH"` (7 bytes ASCII: `4E 2E 56 2E 41 4E 48`, $L_e = 0x07$) và ngày sinh nén nhị phân 3 bytes (`0A 0A 5A` cho ngày 10, tháng 10, năm 90, $L_e = 0x03$). Khi kết hợp trực tiếp không có dấu cách sẽ trả về 10 bytes ($L_e = 0x0A$). Cả hai biến thể đều tuân thủ nghiêm ngặt nguyên tắc cấp phát tĩnh mảng trên EEPROM một lần duy nhất trong constructor và tái sử dụng bộ đệm APDU, sinh viên có thể tùy biến linh hoạt độ dài theo yêu cầu thực tế.

---

#### KỊCH BẢN 4: BÀI TẬP 3 APPLET (TÍNH DIỆN TÍCH HÌNH HỌC)
* **Vị trí tệp**: `Bai3/scripts/test_bai3.scr`
* **Package**: `baithuchanh1.bai3` | **Applet AID**: `11 22 33 44 55 03 01` | **CLA**: `0xA0`
* **Mã INS**: `0x01` (Hình vuông: cạnh $a = P1$, kết quả 2 bytes), `0x02` (Hình chữ nhật: dài $P1$, rộng $P2$, kết quả 2 bytes).

```text
// ===================================================================
// KICH BAN KIEM THU BAI 3 APPLET (DIEN TICH HINH HOC)
// File: Bai3/scripts/test_bai3.scr
// ===================================================================

powerup;

// 1. Chon Applet Bai 3 (AID: 11 22 33 44 55 03 01)
// Ky vong: SW = 90 00
0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x03 0x01 0x7F;

// 2. Tinh dien tich Hinh vuong (INS=01): Canh a = P1 = 0x08 (8), P2 = 0x00, Le = 0x02
// Tinh toan: 8 * 8 = 64 (0x0040)
// Ky vong Data: 00 40 | SW: 90 00
0xA0 0x01 0x08 0x00 0x02;

// 3. Tinh dien tich Hinh chu nhat (INS=02): Dai P1 = 0x0A (10), Rong P2 = 0x05 (5), Le = 0x02
// Tinh toan: 10 * 5 = 50 (0x0032)
// Ky vong Data: 00 32 | SW: 90 00
0xA0 0x02 0x0A 0x05 0x02;

// 4. Kiem thu phong thu 1: Canh hinh vuong bang 0 (P1 = 0x00, P2 = 0x00)
// Trong Bai3Applet.java: Canh a <= 0 vi pham mien du lieu hop le nen Applet nem SW_WRONG_DATA
// Ky vong SW: 6A 80 (ISO7816.SW_WRONG_DATA)
0xA0 0x01 0x00 0x00 0x02;

// 5. Kiem thu phong thu 2: Tham so P2 khong hop le doi voi Hinh vuong (P1 = 0x08, P2 = 0x01)
// Trong Bai3Applet.java: Hinh vuong bat buoc P2 phai bang 0x00, neu P2 != 0x00 se nem SW_INCORRECT_P1P2
// Ky vong SW: 6A 86 (ISO7816.SW_INCORRECT_P1P2)
0xA0 0x01 0x08 0x01 0x02;

powerdown;
```

*Cú pháp tương ứng trên Interactive Console:*
```text
/select 11223344550301
/send a001080002
/send a0020a0502
/send a001000002
/send a001080102
```

---

#### KỊCH BẢN 5: BÀI TẬP 4 APPLET (HỒ SƠ SINH VIÊN)
* **Vị trí tệp**: `Bai4/scripts/test_bai4.scr`
* **Package**: `baithuchanh1.bai4` | **Applet AID**: `11 22 33 44 55 04 01` | **CLA**: `0xA0`
* **Mã INS**: `0x01` (Nhập chuỗi hồ sơ định dạng `"MãSV,HọTên,NgàySinh,QuêQuán"`), `0x02` (Xuất Mã SV), `0x03` (Xuất Họ tên), `0x04` (Xuất Ngày sinh), `0x05` (Xuất Quê quán), `0x06` (Xuất toàn văn hồ sơ).
* **Chuỗi kiểm thử**: `"CT040101,Nguyen Van An,2002-10-15,Ha Noi"` (40 bytes = `0x28`).

```text
// ===================================================================
// KICH BAN KIEM THU BAI 4 APPLET (HO SO SINH VIEN)
// File: Bai4/scripts/test_bai4.scr
// ===================================================================

powerup;

// 1. Chon Applet Bai 4 (AID: 11 22 33 44 55 04 01)
// Ky vong: SW = 90 00
0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x04 0x01 0x7F;

// 2. Nhap ho so sinh vien (INS=01, Lc=0x28 = 40 bytes)
// ASCII: "CT040101,Nguyen Van An,2002-10-15,Ha Noi"
// Hex bytes:
// C  T  0  4  0  1  0  1  ,  N  g  u  y  e  n     V  a  n     A  n  ,
// 43 54 30 34 30 31 30 31 2C 4E 67 75 79 65 6E 20 56 61 6E 20 41 6E 2C
// 2  0  0  2  -  1  0  -  1  5  ,  H  a     N  o  i
// 32 30 30 32 2D 31 30 2D 31 35 2C 48 61 20 4E 6F 69
// Ky vong SW: 90 00
0xA0 0x01 0x00 0x00 0x28
  0x43 0x54 0x30 0x34 0x30 0x31 0x30 0x31 0x2C
  0x4E 0x67 0x75 0x79 0x65 0x6E 0x20 0x56 0x61 0x6E 0x20 0x41 0x6E 0x2C
  0x32 0x30 0x30 0x32 0x2D 0x31 0x30 0x2D 0x31 0x35 0x2C
  0x48 0x61 0x20 0x4E 0x6F 0x69 0x7F;

// 3. Xuat Ma Sinh Vien (INS=02, Le=0x08)
// Ky vong Data: 43 54 30 34 30 31 30 31 ("CT040101") | SW: 90 00
0xA0 0x02 0x00 0x00 0x08;

// 4. Xuat Ho ten Sinh Vien (INS=03, Le=0x0D = 13 bytes)
// Ky vong Data: 4E 67 75 79 65 6E 20 56 61 6E 20 41 6E ("Nguyen Van An") | SW: 90 00
0xA0 0x03 0x00 0x00 0x0D;

// 5. Xuat Ngay sinh (INS=04, Le=0x0A = 10 bytes)
// Ky vong Data: 32 30 30 32 2D 31 30 2D 31 35 ("2002-10-15") | SW: 90 00
0xA0 0x04 0x00 0x00 0x0A;

// 6. Xuat Que quan (INS=05, Le=0x06 = 6 bytes)
// Ky vong Data: 48 61 20 4E 6F 69 ("Ha Noi") | SW: 90 00
0xA0 0x05 0x00 0x00 0x06;

// 7. Xuat Toan bo chuoi ho so day du (INS=06, Le=0x28 = 40 bytes)
// Ky vong Data: Toan bo 40 bytes ho so ban dau | SW: 90 00
0xA0 0x06 0x00 0x00 0x28;

powerdown;
```

*Cú pháp tương ứng trên Interactive Console:*
```text
/select 11223344550401
/send a00100002843543034303130312C4E677579656E2056616E20416E2C323030322D31302D31352C4861204E6F69
/send a002000008
/send a00300000d
/send a00400000a
/send a005000006
/send a006000028
```

---

## MỤC 4: HƯỚNG DẪN ĐẶT BREAKPOINT & DEBUG TỪNG BƯỚC (STEP-BY-STEP DEBUGGING)

### 4.1. Mô hình Phối hợp 3 Bên khi Debug Java Card

Một trong những vướng mắc phổ biến nhất của người mới học Java Card là: **Sau khi nhấn Debug trong IDE, tại sao chương trình không tự chạy và không dừng tại Breakpoint?**

Bản chất vấn đề nằm ở mô hình kiến trúc của thẻ thông minh: Smart Card là thiết bị Slave thụ động. Mã nguồn trong Applet không tự ý thực thi nếu không có thiết bị đầu cuối (Master CAD) phát lệnh kích hoạt. Vì vậy, quy trình gỡ lỗi bắt buộc phải có sự phối hợp đồng bộ giữa 3 thực thể (khi sử dụng bộ mô phỏng máy trạm `jcwde` hỗ trợ JPDA):

```
+------------------------------------------------------------------------------------+
| 1. SIMULATOR (JCWDE): Khởi động trước, mở cổng TCP 9026 (JPDA) & 9025 (APDU)       |
+------------------------------------------------------------------------------------+
                                          |
                                          v
+------------------------------------------------------------------------------------+
| 2. NETBEANS IDE: Gắn kết vào cổng 9026 qua Debug -> Attach Debugger... (Lắng nghe) |
+------------------------------------------------------------------------------------+
                                          |
                                          v
+------------------------------------------------------------------------------------+
| 3. APDUTOOL: Bắn gói tin APDU vào cổng 9025 -> Applet nhận C-APDU -> BẮT BREAKPOINT|
+------------------------------------------------------------------------------------+
```

---

### 4.2. Hướng dẫn Đặt Breakpoint (Điểm Dừng) trong NetBeans

#### A. Thao tác đặt điểm dừng:
- **Cách 1 (Dùng chuột)**: Di chuyển con trỏ chuột đến lề trái (vùng đánh số dòng lệnh - Line Number Margin) bên cạnh dòng mã nguồn muốn dừng $\rightarrow$ Nhấp chuột trái một lần.
- **Cách 2 (Phím tắt)**: Đặt con trỏ soạn thảo tại dòng mã cần dừng $\rightarrow$ Nhấn tổ hợp phím **`Ctrl + F8`** (Toggle Line Breakpoint).
- **Dấu hiệu trực quan**: Dòng lệnh sẽ lập tức được tô sáng màu hồng nhạt hoặc đỏ, và tại lề trái xuất hiện một hình vuông hoặc chấm tròn màu đỏ biểu thị Breakpoint đã được thiết lập thành công.

#### B. 5 Vị trí Chiến lược Bắt buộc Phải Đặt Breakpoint trong Applet:
1. **Ngay đầu phương thức `process(APDU apdu)`**:
   ```java
   public void process(APDU apdu) {
       // [ĐẶT BREAKPOINT 1 TẠI ĐÂY] - Để bắt gói tin C-APDU ngay khi vừa đến thẻ
       if (selectingApplet()) {
           return;
       }
       byte[] buf = apdu.getBuffer();
   ```
2. **Ngay sau lệnh nhận dữ liệu `setIncomingAndReceive()`**:
   ```java
   short recvLen = apdu.setIncomingAndReceive();
   // [ĐẶT BREAKPOINT 2 TẠI ĐÂY] - Để kiểm tra xem toàn bộ dữ liệu tải trọng (Payload Lc)
   // đã được JCRE sao chép đầy đủ vào mảng đệm buf hay chưa
   ```
3. **Tại câu lệnh rẽ nhánh chỉ thị lệnh `switch (buf[ISO7816.OFFSET_INS])`**:
   ```java
   // [ĐẶT BREAKPOINT 3 TẠI ĐÂY] - Kiểm chứng mã lệnh INS được định tuyến chuẩn xác
   switch (buf[ISO7816.OFFSET_INS]) {
   ```
4. **Bên trong từng nhánh xử lý nghiệp vụ cụ thể (`case INS_CONG:`, `case INS_CHIA:`)**:
   ```java
   case INS_CHIA:
       // [ĐẶT BREAKPOINT 4 TẠI ĐÂY] - Kiểm tra điều kiện chia cho 0 và kết quả phép chia
       if (tmp2 == (short)0) {
           ISOException.throwIt(ISO7816.SW_DATA_INVALID); // Ma nguon Calculator.java nem 0x6984
       }
       res = (short)(tmp1 / tmp2);
       break;
   ```
   *(Chú thích: Trong mã nguồn `Calculator.java` của dự án, khi phát hiện mẫu số bằng 0, chương trình chủ động ném `ISO7816.SW_DATA_INVALID` (`0x6984`). Trong một số giáo trình hoặc chuẩn quy ước kiểm thử tham số APDU phòng thủ, mã phản hồi có thể quy ước là `ISO7816.SW_INCORRECT_P1P2` (`0x6A86`). Cả hai đều mang ý nghĩa chặn đứng phép tính không hợp lệ)*.
5. **Ngay trước các lệnh phát dữ liệu phản hồi (`setOutgoingAndSend`)**:
   ```java
   // [ĐẶT BREAKPOINT 5 TẠI ĐÂY] - Giám sát 2 byte kết quả ghi trong buffer trước khi gửi
   Util.setShort(buf, (short)0, res);
   apdu.setOutgoingAndSend((short)0, (short)2);
   ```

---

### 4.3. Thiết lập Breakpoint Có Điều Kiện (Conditional Breakpoint)

Khi kịch bản kiểm thử chứa hàng chục lệnh APDU liên tiếp, việc chương trình dừng lại ở mọi lệnh sẽ gây mất thời gian. NetBeans cho phép thiết lập điểm dừng thông minh: **Chỉ dừng khi một điều kiện logic cụ thể được thỏa mãn.**

#### Quy trình thiết lập:
1. Nhấp chuột phải vào biểu tượng Breakpoint màu đỏ ở lề trái dòng mã.
2. Chọn dòng **Breakpoint Properties** (hoặc nhấn **`Alt + Enter`**).
3. Hộp thoại thuộc tính xuất hiện, đánh dấu tích vào ô kiểm **Condition**.
4. Nhập biểu thức điều kiện (Cú pháp Java thuần túy):
   - *Ví dụ 1 (Chỉ dừng khi lệnh gửi đến là phép chia)*:
     `buf[1] == (byte)0x03`
   - *Ví dụ 2 (Chỉ dừng khi tham số toán hạng thứ hai bằng 0 để bắt lỗi chia cho 0)*:
     `tmp2 == (short)0`
   - *Ví dụ 3 (Chỉ dừng khi độ dài dữ liệu hồ sơ sinh viên lớn hơn 30 byte)*:
     `recvLen > (short)30`
5. Nhấp nút **OK**. Biểu tượng Breakpoint lúc này sẽ xuất hiện thêm một dấu chấm hỏi nhỏ màu cam, báo hiệu điểm dừng có điều kiện đã được kích hoạt.

---

### 4.4. Kết nối Trình Gỡ Lỗi: `Debug -> Attach Debugger...`

Sau khi simulator đã khởi động và lắng nghe trên cổng debug, tiến hành kết nối NetBeans vào máy ảo:
1. Trên thanh menu chính của NetBeans, chọn **Debug** $\rightarrow$ **Attach Debugger...**.
2. Hộp thoại **Attach** xuất hiện, thiết lập các trường thông tin chuẩn xác như sau:
   - **Debugger**: Chọn `Java Debugger (JPDA)`.
   - **Connector**: Chọn `SocketAttach (Attaches by socket to other VMs)`.
   - **Transport**: Chọn `dt_socket`.
   - **Host**: Nhập `localhost` (hoặc `127.0.0.1`).
   - **Port**: Nhập **`9026`** (Cổng JPDA JDWP chuyên dụng do máy ảo Java của `jcwde` mở).
   - **Timeout [ms]**: Đặt `10000` (10 giây để chờ kết nối socket).
3. Nhấp nút **OK**.

> **Lưu ý cốt lõi về phân định cổng mạng và kiến trúc simulator:**
> - **Cổng `9026` (JPDA JDWP Port)**: Là cổng gỡ lỗi chuẩn máy ảo Java (Java Debug Wire Protocol) do `jcwde` lắng nghe khi khởi chạy với tùy chọn `-Xrunjdwp:...address=9026`. NetBeans Attach Debugger **bắt buộc phải gắn kết vào cổng `9026` này**.
> - **Cổng `9025` (APDU Socket Port)**: Là cổng socket truyền thông APDU mô phỏng giao tiếp đầu đọc thẻ (CAD/Reader), chỉ dùng cho công cụ `apdutool` truyền nhận khung tin C-APDU / R-APDU; cổng này hoàn toàn không hiểu giao thức bắt tay JDWP. Nếu sinh viên nhập cổng `9025` vào hộp thoại Attach Debugger, NetBeans sẽ báo lỗi handshake và ngắt kết nối ngay lập tức.
> - **Về bộ mô phỏng `cref.exe`**: Do `cref.exe` là mã máy nhị phân C native (32-bit) thực thi máy ảo JCVM độc lập ngoài JVM máy trạm, nên **không hỗ trợ gắn trực tiếp trình gỡ lỗi JPDA của NetBeans IDE**. Để kiểm thử với `cref`, sinh viên sử dụng công cụ `apdutool -p 9025` nạp kịch bản `.scr`. Muốn đặt Breakpoint tương tác trên từng dòng mã Java trong NetBeans, sinh viên bắt buộc sử dụng `jcwde` và gắn Debugger vào cổng `9026`.

#### Dấu hiệu nhận biết kết nối JPDA thành công:
- Thanh trạng thái ở góc dưới cùng bên phải màn hình NetBeans xuất hiện dòng chữ: **`User program running`** kèm biểu tượng bánh răng debug màu cam quay đều.
- Cửa sổ **Debugger Console** tự động mở ra và in thông báo:
  `Attached to localhost:9026 using dt_socket transport.`

---

### 4.5. Bảng Phím tắt Điều khiển Luồng Gỡ lỗi Chi tiết

Khi chương trình chạm vào một Breakpoint, luồng thực thi của simulator sẽ bị đóng băng tạm thời. Dòng mã hiện tại được tô sáng viền xanh lục kèm mũi tên màu xanh chỉ hướng. Lúc này, người lập trình sử dụng các phím tắt sau để điều hướng luồng thực thi:

| Phím tắt | Tên Thao tác | Ý nghĩa & Hành vi Chi tiết trong Java Card | Tình huống Thực tế Thường dùng |
| :---: | :--- | :--- | :--- |
| **`F8`** | **Step Over** | Thực thi dòng lệnh hiện tại và dừng ngay tại dòng lệnh tiếp theo trong cùng phương thức. | **Phím sử dụng nhiều nhất (90%)**: Dùng để duyệt qua từng câu lệnh tính toán số học, gán biến và các nhánh `case`. |
| **`F7`** | **Step Into** | Đi sâu vào bên trong thân phương thức con đang được gọi tại dòng hiện tại. | Khi muốn kiểm tra logic nội bộ của hàm con tự viết (như hàm phân tích chuỗi hồ sơ sinh viên, hàm tính diện tích). *(Lưu ý: Nếu hàm gọi là hàm API hệ thống như `Util.setShort`, NetBeans sẽ tự động nhảy qua như Step Over)*. |
| **`Ctrl + F7`**| **Step Out** | Thực thi nốt toàn bộ các câu lệnh còn lại của hàm hiện tại và dừng ngay tại điểm gọi ở phương thức cha. | Dùng để thoát nhanh khỏi một hàm phụ trợ để quay trở về hàm chính `process()`. |
| **`F5`** | **Continue** | Bỏ đóng băng và cho phép máy ảo tiếp tục chạy bình thường đến khi chạm Breakpoint tiếp theo hoặc kết thúc lệnh APDU. | Dùng sau khi đã kiểm tra xong giá trị biến, cho phép Applet gửi kết quả phản hồi về cho CAD. |
| **`Ctrl + F5`**| **Run to Cursor**| Cho máy ảo chạy liên tục cho đến khi chạm tới vị trí dòng lệnh đang đặt con trỏ chuột soạn thảo. | Bỏ qua việc bấm `F8` nhiều lần qua các đoạn mã vòng lặp dài mà không cần tạo thêm Breakpoint mới. |
| **`Shift + F5`**| **Finish Debugger Session**| Ngắt kết nối socket JPDA, kết thúc phiên gỡ lỗi trên IDE nhưng vẫn giữ simulator chạy ngầm. | Sử dụng khi muốn biên dịch lại mã nguồn hoặc sửa đổi cấu hình dự án. |

---

## MỤC 5: GỬI LỆNH APDU KIỂM THỬ & GIÁM SÁT TRẠNG THÁI BIẾN

### 5.1. Quy trình Kích hoạt Breakpoint và Bắt Gói tin APDU

Để minh họa sống động toàn bộ chu trình gỡ lỗi thực tế, chúng ta xét tình huống gỡ lỗi chức năng phép tính cộng trên dự án **`Calculator`**:

1. **Khởi động simulator**: Mở CMD 1 và chạy câu lệnh `jcwde` hỗ trợ JPDA (Mục 3.4).
2. **Gắn kết NetBeans**: Trên NetBeans, mở tệp `Calculator.java`, đặt Breakpoint tại dòng `if (selectingApplet())` $\rightarrow$ Chọn `Debug -> Attach Debugger...` cổng `9026`.
3. **Bắn lệnh kiểm thử**: Mở CMD 2, sử dụng `apdutool` truyền tệp kịch bản `test_calculator.scr`:
   ```cmd
   "%JC_HOME%\bin\apdutool.bat" -p 9025 scripts\test_calculator.scr
   ```
4. **Bắt điểm dừng Lệnh 1 (Lệnh SELECT)**:
   - Ngay khi gói tin chọn Applet (`00 A4 04 00 07 11 22 33 44 55 00 00 00`) được gửi đến, NetBeans lập tức giật màn hình lên phía trước và dừng tại dòng đầu hàm `process()`.
   - Nhấn **`F8`**: Phương thức `selectingApplet()` trả về giá trị `true`. Mũi tên nhảy vào nhánh `return;`.
   - Nhấn **`F5`**: Simulator hoàn tất lệnh SELECT và trả về Status Word `90 00`.
5. **Bắt điểm dừng Lệnh 2 (Lệnh Tính toán Phép Cộng)**:
   - Gói tin tiếp theo truyền đến: `A0 00 02 03 02` (Cộng 2 số 2 và 3).
   - NetBeans lại dừng chính xác tại dòng đầu hàm `process()`.
   - Nhấn **`F8`**: Lúc này `selectingApplet()` trả về `false`. Mũi tên chuyển xuống dòng:
     `byte[] buf = apdu.getBuffer();`
   - Nhấn **`F8`** tiếp để đọc dữ liệu vào mảng đệm và bắt đầu phân tích trạng thái.

---

### 5.2. Định vị & Phân tích Mảng Đệm APDU Buffer (`apdu.getBuffer()`)

Mảng đệm APDU buffer là một mảng một chiều kiểu `byte[]` nằm trên vùng nhớ RAM toàn cục do JCRE phân bổ và quản lý. Mọi dữ liệu tiêu đề lệnh C-APDU nhận được và toàn bộ dữ liệu tải trọng phản hồi R-APDU đều được trao đổi qua mảng đệm dùng chung này.

#### Bố cục Offset Tiêu chuẩn theo `javacard.framework.ISO7816`:

```
+----------+----------+----------+----------+----------+-----------------------------+
| buf[0]   | buf[1]   | buf[2]   | buf[3]   | buf[4]   | buf[5] ... buf[5 + Lc - 1]  |
+----------+----------+----------+----------+----------+-----------------------------+
| OFFSET   | OFFSET   | OFFSET   | OFFSET   | OFFSET   | OFFSET_CDATA                |
| _CLA     | _INS     | _P1      | _P2      | _LC      |                             |
| Mã Lớp   | Mã Lệnh  | Tham số 1| Tham số 2| Độ dài   | Khối Dữ liệu Tải đến        |
| (0xA0)   | (0x00)   | (0x02)   | (0x03)   | Payload  | (Chỉ xuất hiện khi Lc > 0)  |
+----------+----------+----------+----------+----------+-----------------------------+
```

---

### 5.3. Bản chất Số nguyên Bù 2 Có Dấu kiểu `byte` của Java (Giải mã Hiện tượng `-96` và `-123`)

Một hiện tượng gây hoang mang hàng đầu cho sinh viên khi mở cửa sổ Variables là: **Tại sao tôi gửi mã CLA là `0xA0`, nhưng NetBeans lại hiển thị giá trị trong buffer là `-96`? Thẻ có bị lỗi nhận dữ liệu không?**

#### Bản chất kỹ thuật từ kiến trúc JVM:
- Ngôn ngữ Java **hoàn toàn không hỗ trợ kiểu byte không dấu (unsigned byte)**.
- Kiểu `byte` trong Java luôn là số nguyên bù 2 có dấu (Signed 8-bit Two's Complement Integer), có dải giá trị từ **`-128` đến `+127`**:
  - Bit cao nhất (Bit 7) đóng vai trò là **bit dấu** ($1 =$ Âm, $0 =$ Dương).
  - Giá trị Hex `0xA0` tương ứng nhị phân là `10100000` (Bit dấu là `1`).
  - Phép tính bù 2: $-(2^7) + 2^5 = -128 + 32 = \mathbf{-96}$.
  - Tương tự, nếu tham số $P1 = 0x85$ (`10000101`), NetBeans sẽ hiển thị giá trị là: $-128 + 5 = \mathbf{-123}$.
- **Khẳng định**: Dữ liệu truyền nhận hoàn toàn chính xác 100%, giá trị `-96` chỉ là cách thức biểu diễn số học của máy ảo Java.

---

### 5.4. Giám sát Biến qua Cửa sổ Variables & Cửa sổ Watches

#### A. Cửa sổ Variables (`Window -> Debugging -> Variables` hoặc `Alt + Shift + 1`):
Khi dừng tại Breakpoint, cửa sổ này tự động liệt kê toàn bộ các biến trong tầm vực hiện tại:
- Nhấp đúp mở rộng mảng `buf`:
  - `buf[0]` (OFFSET_CLA): Hiển thị `-96` (tức `0xA0`).
  - `buf[1]` (OFFSET_INS): Hiển thị `0` (`INS_CONG`).
  - `buf[2]` (OFFSET_P1): Hiển thị `2` (Toán hạng $A$).
  - `buf[3]` (OFFSET_P2): Hiển thị `3` (Toán hạng $B$).
- Biến cục bộ: `tmp1 = 2`, `tmp2 = 3`, `res = 0`.
- Sau khi nhấn `F8` qua dòng `res = (short)(tmp1 + tmp2);`, biến `res` lập tức đổi màu và cập nhật giá trị `5`.

#### B. Cửa sổ Watches (`Window -> Debugging -> Watches` hoặc `Ctrl + Shift + 1`):
Để biến đổi các số âm hiển thị về dạng số nguyên dương trực quan (Unsigned) và kiểm tra các tính toán phức tạp, hãy tạo các biểu thức Watch:
1. Nhấp chuột phải vào cửa sổ Watches $\rightarrow$ chọn **New Watch...** (hoặc nhấn phím **`Insert`**).
2. Nhập danh mục các biểu thức vàng sau:

| Biểu thức Watch Tối ưu | Giá trị Hiển thị Sau Quy đổi | Mục đích Kỹ thuật |
| :--- | :--- | :--- |
| `(buf[0] & 0xFF)` | `160` (Dạng Hex: `0xA0`) | Khử bit dấu, xem chuẩn mã lớp lệnh CLA không dấu. |
| `(buf[1] & 0xFF)` | `0` (hoặc mã INS tương ứng) | Xác nhận mã lệnh INS thực tế gửi đến. |
| `(short)(buf[2] & 0xFF)` | `2` (Toán hạng $P1$ không âm) | Đọc toán hạng $P1$ an toàn không bị lỗi Sign Extension. |
| `(short)(buf[3] & 0xFF)` | `3` (Toán hạng $P2$ không âm) | Đọc toán hạng $P2$ an toàn không bị lỗi Sign Extension. |
| `res` | `5` | Theo dõi kết quả tính toán số học kiểu `short`. |
| `Util.getShort(buf, (short)0)` | `5` | Đọc lại 2 byte kết quả ghi trong mảng đệm sau khi gọi `Util.setShort(buf, (short)0, res)`. |

---

### 5.5. Phân biệt Giám sát 3 Loại Bộ nhớ: Persistent EEPROM, Transient RAM và Call Stack

Trong lúc gỡ lỗi, sinh viên cần có tư duy phân biệt rõ ràng vị trí vật lý của từng biến trên vi điều khiển:

```
[VI ĐIỀU KHIỂN BẢO MẬT]
├── CALL STACK (RAM) =======> Biến cục bộ (tmp1, tmp2, res)
│                             - Tồn tại trên ngăn xếp hàm process()
│                             - Giải phóng ngay khi hàm return.
├── TRANSIENT BUFFER (RAM) => Mảng tạm thời (makeTransientByteArray)
│                             - CLEAR_ON_DESELECT: Xóa về 0 khi đổi Applet.
│                             - CLEAR_ON_RESET: Xóa về 0 khi rút thẻ.
└── PERSISTENT HEAP (EEPROM)> Thuộc tính lớp (this.studentRecord, this.balance)
                              - Tồn tại vĩnh viễn xuyên suốt các lần cắm/rút thẻ.
                              - Tham gia cơ chế Transaction Rollback.
```

1. **Kiểm tra vùng nhớ bền vững (EEPROM)**:
   - Trong cửa sổ Variables, mở rộng nút **`this`**.
   - Các biến thành viên của đối tượng Applet (ví dụ `this.studentRecord` trong Bài 4, `this.hoTen` trong Bài 2): Khi bạn gửi lệnh nạp dữ liệu ở lệnh APDU thứ nhất, các mảng này được cập nhật. Ở các lệnh APDU tiếp theo, khi kiểm tra lại nhánh `this`, dữ liệu này vẫn duy trì nguyên vẹn.
2. **Kiểm tra vùng nhớ tạm thời (Transient RAM)**:
   - Các mảng được cấp phát bằng `JCSystem.makeTransientByteArray(..., CLEAR_ON_DESELECT)`.
   - Vẫn nằm trong `this`, nhưng nếu bạn gửi lệnh chọn một Applet khác hoặc reset thẻ, toàn bộ các byte trong mảng này lập tức bị JCRE xóa sạch về giá trị `0x00`.
3. **Kiểm tra vùng nhớ Call Stack (RAM)**:
   - Các biến `tmp1`, `tmp2`, `res` nằm trực tiếp trong khung ngăn xếp (Stack Frame). Các biến này được cấp phát khi hàm `process()` bắt đầu chạy và bị hủy bỏ hoàn toàn khi hàm kết thúc.

---

### 5.6. Đọc Gói Phản hồi R-APDU và Status Word trong Cửa Sổ Output

Sau khi kiểm tra xong biến và nhấn **`F5`** để hoàn tất quá trình xử lý, hãy chuyển sang quan sát cửa sổ **Output** của NetBeans (`Ctrl + 4`) hoặc cửa sổ console chạy `apdutool`. Gói tin phản hồi từ thẻ có cấu trúc như sau:

#### Trường hợp 1: Phép tính thực thi thành công
```text
CLA: a0, INS: 00, P1: 02, P2: 03, Le: 02, Data: 00, 05, SW1: 90, SW2: 00
```
- **`Data: 00, 05`**: Tải trọng phản hồi gồm 2 byte giá trị (Big-Endian: $0 \times 256 + 5 = 5$).
- **`SW1: 90, SW2: 00`**: Mã trạng thái hoàn thành thành công rực rỡ (`ISO7816.SW_NO_ERROR`).

#### Trường hợp 2: Phát sinh lỗi nghiệp vụ (Chia cho 0)
```text
CLA: a0, INS: 03, P1: 09, P2: 00, Le: 02, SW1: 69, SW2: 84
```
- **Không có trường `Data` trả về**.
- **`SW1: 69, SW2: 84`**: Mã trạng thái báo dữ liệu toán hạng không hợp lệ (`ISO7816.SW_DATA_INVALID`) do mã nguồn `Calculator.java` thực tế ném ra khi phát hiện mẫu số bằng 0 (`tmp2 == (short)0`).
*(Ghi chú: Nếu Applet được thiết kế kiểm tra phòng thủ theo chuẩn tham số APDU ISO 7816-4, mã lỗi phản hồi có thể quy ước là `SW1: 6a, SW2: 86` - `ISO7816.SW_INCORRECT_P1P2`)*.

---

## MỤC 6: CHẨN ĐOÁN & KHẮC PHỤC CÁC LỖI THƯỜNG GẶP (TROUBLESHOOTING)

### 6.1. Bảng Tra cứu & Khắc phục Toàn diện 5 Mã Lỗi Status Word Điển hình

Trong quá trình thực hiện bài tập và bảo vệ đồ án, 95% các lỗi logic APDU sẽ phát sinh dưới dạng một trong 5 mã Status Word chuẩn mực sau:

| Mã Lỗi SW | Tên Chuẩn ISO 7816 | Triệu Chứng Thực Tế Khi Test | Nguyên Nhân Gốc Rễ (Root Cause) | Cách Khắc Phục Triệt Để |
| :---: | :--- | :--- | :--- | :--- |
| **`6E00`** | `SW_CLA_NOT_SUPPORTED` | Gửi lệnh nhận ngay phản hồi `<< 6E 00`, Applet không thực thi bất kỳ logic nào. | Byte CLA gửi từ kịch bản kiểm thử không trùng khớp với mã lớp CLA mà Applet quy định (ví dụ Applet yêu cầu `0xA0` nhưng kịch bản gửi `0x00` hoặc `0x80`). | 1. **Trong kịch bản `.scr`**: Sửa byte đầu tiên thành `0xA0` (ví dụ: `0xA0 0x00 0x02 0x03 0x02;`).<br>2. **Trong mã nguồn Applet**: Kiểm tra điều kiện `if (buf[ISO7816.OFFSET_CLA] != CLA_CALCULATOR)` xem có gán sai hằng số không. |
| **`6D00`** | `SW_INS_NOT_SUPPORTED` | Lệnh gửi đúng CLA nhưng thẻ phản hồi `<< 6D 00`. | Byte mã lệnh INS không được hỗ trợ trong cấu trúc `switch (buf[ISO7816.OFFSET_INS])` và rơi vào nhánh `default: ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);`. | 1. **Trong kịch bản `.scr`**: Kiểm tra lại byte thứ hai (INS), đảm bảo đúng các mã lệnh đã định nghĩa (`0x00`, `0x01`, `0x02`, `0x03`).<br>2. **Trong mã nguồn**: Bổ sung nhánh `case` còn thiếu trong khối `switch`. |
| **`6700`** | `SW_WRONG_LENGTH` | Nhận phản hồi `<< 67 00` khi truyền hoặc nhận dữ liệu. | 1. Độ dài dữ liệu đến ($L_c$) hoặc độ dài kỳ vọng ($L_e$) không khớp với yêu cầu của Applet.<br>2. **Lỗi Sign Extension cực kỳ nguy hiểm**: Mã nguồn đọc `(short)buf[ISO7816.OFFSET_LC]` khi $L_c > 127$ biến thành số âm khiến phép kiểm tra độ dài bị sai! | 1. **Trong kịch bản `.scr`**: Điều chỉnh tham số $L_c$ hoặc $L_e$ cho khớp chính xác với số byte payload.<br>2. **Trong mã nguồn**: Luôn khử bit dấu khi đọc độ dài: `short lc = (short)(buf[ISO7816.OFFSET_LC] & 0xFF);`. |
| **`6A86`** | `SW_INCORRECT_P1P2` | Lệnh bị từ chối với mã lỗi `<< 6A 86`. | 1. Tham số $P1, P2$ không hợp lệ theo quy tắc của lệnh (ví dụ trong Bài 3: Lệnh tính diện tích hình vuông yêu cầu $P2 = 0x00$ nhưng kịch bản gửi $P2 \neq 0x00$).<br>2. Tham số chọn trường vượt ngoài phạm vi cho phép (ví dụ Bài 4 chỉ có 6 chức năng nhưng $P1$ gửi giá trị lớn hơn $6$).<br>3. Trong một số quy ước kiểm thử tham số phòng thủ, phép chia cho 0 cũng có thể được gán mã này. | 1. **Trong kịch bản `.scr`**: Kiểm tra và truyền các tham số $P1, P2$ hợp lệ theo đặc tả Applet.<br>2. **Trong mã nguồn**: Thêm kiểm tra phòng thủ chặt chẽ: `if (buf[ISO7816.OFFSET_P2] != (byte)0x00) ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);`. |
| **`6985`** | `SW_CONDITIONS_NOT_SATISFIED` | Lệnh truy vấn thông tin bị từ chối với mã `<< 69 85`. | Điều kiện tiên quyết của nghiệp vụ chưa được thỏa mãn (ví dụ trong Bài 4: CAD gọi lệnh xuất Họ tên khi chưa từng gửi lệnh nhập hồ sơ ban đầu; hoặc đang mở giao dịch cập nhật thì bị lỗi bộ nhớ). | 1. **Trong kịch bản `.scr`**: Phải tuân thủ đúng thứ tự quy trình nghiệp vụ: Gọi lệnh nạp hồ sơ (INS `0x01`) thành công trước khi gọi các lệnh trích xuất.<br>2. **Trong mã nguồn**: Kiểm tra cờ trạng thái dữ liệu trước khi trả về. |

> **Lưu ý chuyên sâu về hai mã trạng thái dữ liệu `6984` (`SW_DATA_INVALID`) và `6A80` (`SW_WRONG_DATA`):**
> - **`6984` (`ISO7816.SW_DATA_INVALID`)**: Mã nguồn `Calculator.java` trong dự án thực tế ném mã lỗi này khi phát hiện mẫu số bằng 0 (`if (tmp2 == (short)0) ISOException.throwIt(ISO7816.SW_DATA_INVALID);`). Mã này phản ánh việc dữ liệu toán hạng đầu vào không hợp lệ để thực thi phép toán. Khi kiểm thử `Calculator.java`, phản hồi nhận được khi chia cho 0 sẽ là `<< 69 84`.
> - **`6A80` (`ISO7816.SW_WRONG_DATA`)**: Mã nguồn `Bai3Applet.java` thực tế ném mã lỗi này khi độ dài cạnh hình học không hợp lệ (cạnh bằng 0). Chỉ khi tham số $P2 \neq 0x00$ đối với hình vuông thì Applet mới ném `6A86` (`SW_INCORRECT_P1P2`).
> - Cả hai cách tiếp cận (`6984` / `6A80` theo kiểm tra dữ liệu toán hạng và `6A86` theo kiểm tra tham số $P1/P2$) đều là các chuẩn mực phòng thủ hợp lệ và thường gặp trong các hệ thống Java Card.

---

### 6.2. Khắc phục Sự cố Xung đột Cổng `Port in Use / Socket Bind Error` trên Windows

#### A. Triệu chứng lỗi:
Khi khởi chạy simulator hoặc khi thực hiện Attach Debugger trên NetBeans, hệ thống xuất hiện thông báo lỗi:
- `java.net.BindException: Address already in use: JVM_Bind`
- `cref: socket bind failed on port 9025`
- `Could not listen on port 9026`

#### B. Nguyên nhân gốc rễ:
Một phiên gỡ lỗi trước đó bị tắt đột ngột (do người dùng tắt cửa sổ NetBeans hoặc đóng terminal bằng dấu X đỏ), khiến tiến trình `cref.exe` hoặc `java.exe` (chạy `jcwde`) bị treo ở chế độ chạy ngầm và tiếp tục độc chiếm cổng TCP **`9025`** hoặc **`9026`**.

#### C. Quy trình Xử lý Triệt để 3 Bước bằng PowerShell:
1. **Bước 1: Quét tìm Process ID (PID) của tiến trình đang chiếm cổng**:
   Mở PowerShell (Run as Administrator) và chạy lệnh:
   ```powershell
   netstat -ano | findstr "9025 9026"
   ```
   *Kết quả mẫu hiển thị:*
   ```text
   TCP    0.0.0.0:9025           0.0.0.0:0              LISTENING       14528
   TCP    0.0.0.0:9026           0.0.0.0:0              LISTENING       14528
   ```
   Số **`14528`** ở cột cuối cùng chính là mã định danh tiến trình (PID) bị treo.

2. **Bước 2: Tiêu diệt tiến trình giải phóng cổng mạng**:
   Thực thi lệnh cưỡng chế tiêu diệt tiến trình:
   ```powershell
   # 1. Tiêu diệt chính xác theo mã PID tìm thấy ở Bước 1 (Khuyên dùng chuẩn mực nhất):
   taskkill /PID 14528 /F
   # Hoặc lệnh tương đương trong PowerShell:
   Stop-Process -Id 14528 -Force

   # 2. Tiêu diệt bộ mô phỏng cref (chương trình C native 32-bit):
   taskkill /IM cref.exe /F

   # LƯU Ý SỐNG CÒN ĐỐI VỚI BỘ MÔ PHỎNG JCWDE:
   # Bộ mô phỏng jcwde thực chất là một ứng dụng Java SE chạy trên nền máy ảo 'java.exe',
   # trên hệ điều hành Windows hoàn toàn KHÔNG tồn tại tệp thực thi nào có tên 'jcwde.exe'.
   # Tuyệt đối không chạy lệnh bừa bãi 'taskkill /IM java.exe /F' vì sẽ vô tình tắt đột ngột
   # toàn bộ môi trường phát triển NetBeans IDE đang hoạt động trên máy tính.
   # Vì vậy, đối với jcwde, luôn luôn sử dụng 'taskkill /PID <PID> /F' theo mã PID đã quét được!
   ```

3. **Bước 3: Xác nhận cổng đã được giải phóng**:
   Chạy lại lệnh kiểm tra:
   ```powershell
   netstat -ano | findstr "9025 9026"
   ```
   Nếu màn hình không còn trả về bất kỳ dòng kết quả nào, các cổng `9025` và `9026` đã hoàn toàn sạch sẽ và sẵn sàng cho phiên gỡ lỗi mới.

---

### 6.3. Khắc phục Các Lỗi Java Card Converter & Bytecode Verification Thường gặp

#### 1. Lỗi `Error: int type not supported in this platform` & Cơ chế Integer Promotion
- **Hiện tượng**: Khi Clean and Build dự án, Ant dừng lại và báo lỗi Converter:
  `com.sun.javacard.converter.ConverterException: int type not supported`
- **Bản chất**: Theo quy chuẩn ngôn ngữ Java (Java Language Specification), mọi phép toán số học nhị phân giữa các toán hạng kiểu `byte` và `short` đều tự động bị thăng hạng lên kiểu 32-bit `int` trên ngăn xếp toán hạng (Binary Numeric Promotion). Trình biên dịch `javac` ngầm định sinh ra các chỉ thị bytecode 32-bit như `iadd`, `imul`, `iload`. Khi Converter quét các chỉ thị này trên nền tảng Java Card không bật cờ `int`, Converter sẽ phát sinh ngoại lệ ngay lập tức.
- **Biện pháp khắc phục**:
  1. Tuyệt đối không khai báo biến kiểu `int` trong mã nguồn.
  2. Luôn luôn ép kiểu tường minh `(short)` cho toàn bộ kết quả của biểu thức số học:
     ```java
     // ❌ SAI: Gây lỗi Integer Promotion
     short res = tmp1 + tmp2;

     // ✅ ĐÚNG: Ép kiểu tường minh về short
     short res = (short)(tmp1 + tmp2);
     ```

#### 2. Kiểm soát 5 Trường hợp Bắt buộc Phải Ép kiểu `(short)` khi Không Gán Biến
Sinh viên thường chỉ nhớ ép kiểu khi gán cho một biến, nhưng Converter sẽ báo lỗi ngay cả khi biểu thức số học nằm ở các vị trí không gán sau:
1. **Chỉ số truy xuất phần tử mảng**: `array[(short)(offset + 1)]` *(phải ép kiểu `(short)` cho biểu thức trong ngoặc vuông)*.
2. **Kích thước khi khởi tạo mảng**: `new byte[(short)(lenA + lenB)]`.
3. **Biểu thức điều kiện trong câu lệnh `if`**: `if ((short)(balance - amount) < (short)0)`.
4. **Tham số truyền vào lời gọi hàm**: `Util.setShort(buf, (short)0, (short)(valA + valB))`.
5. **Biểu thức điều khiển trong câu lệnh `switch`**: `switch ((short)(cmd & 0x0F))`.

#### 3. Cấm Tuyệt đối Mảng Đa chiều & Kỹ thuật Trải phẳng 1 Chiều
- **Hiện tượng**: Khai báo ma trận 2 chiều như `byte[][] matrix = new byte[3][3];` sẽ bị Converter từ chối với thông báo: `multidimensional arrays not supported`.
- **Giải pháp**: Trải phẳng (Flatten) mảng 2 chiều thành mảng 1 chiều có kích thước $Rows \times Cols$, và truy xuất phần tử tại hàng `r`, cột `c` theo công thức toán học:
  ```java
  short index = (short)(r * numCols + c);
  byte val = matrix[index];
  ```

#### 4. Lỗi Kiểm toán Ngoại vi (`VerifyCap failed`) do Vi phạm Java Card Subset
- **Hiện tượng**: Lệnh kiểm toán mã CAP báo lỗi không tìm thấy định danh lớp hoặc chữ ký hàm.
- **Nguyên nhân**: Lập trình viên vô tình sử dụng các lớp Java SE thông thường như `java.lang.String`, `java.lang.StringBuilder`, `java.lang.System`, `java.lang.Math`, `java.util.Vector`,...
- **Giải pháp**: Xóa sạch toàn bộ các import thư viện Java SE. Trong Java Card, chuỗi ký tự chỉ được phép lưu trữ dưới dạng mảng byte ASCII thuần túy (`byte[]`). Các phép tính toán giá trị tuyệt đối hay so sánh phải tự viết bằng toán tử điều kiện đơn giản.

---

### 6.4. Bảo vệ Tính Toàn vẹn Giao dịch & Phòng Chống Card Tearing

#### A. Rủi ro "Xé thẻ" (Card Tearing):
Smart Card lấy nguồn điện trực tiếp từ khe cắm đầu đọc hoặc từ trường sóng NFC không tiếp xúc. Người dùng có thể rút thẻ đột ngột ra khỏi khe đọc tại bất kỳ thời điểm nào giữa chừng. Nếu lúc đó Applet đang thực hiện một chuỗi thao tác cập nhật nhiều trường trên EEPROM (ví dụ: vừa trừ tiền tài khoản nhưng chưa kịp cộng điểm thưởng hoặc chưa ghi log), dữ liệu thẻ sẽ bị sai lệch nghiêm trọng và làm hỏng tính toàn vẹn của hệ thống.

#### B. Quy tắc Giao dịch Nguyên tử (Atomic Transaction):
Để chống lại rủi ro xé thẻ, mọi chuỗi thao tác cập nhật từ 2 trường/phần tử EEPROM trở lên bắt buộc phải được bao bọc trong một khối giao dịch của `JCSystem`:

```java
// ✅ ĐÚNG: Khối Giao dịch Nguyên tử Chuẩn mực Chống Card Tearing
public void updateStudentRecord(byte[] buffer, short offset, short length) {
    // 1. Kiểm tra tính hợp lệ của dữ liệu trước khi mở giao dịch
    if (length > MAX_RECORD_SIZE) {
        ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
    }

    // 2. Mở giao dịch nguyên tử
    JCSystem.beginTransaction();
    try {
        // Cập nhật độ dài hồ sơ trên EEPROM
        recordLength = length;
        // Sao chép nội dung hồ sơ vào mảng bền vững trên EEPROM
        Util.arrayCopy(buffer, offset, studentRecord, (short)0, length);

        // Hoàn tất và ghi vĩnh viễn các thay đổi vào EEPROM
        JCSystem.commitTransaction();
    } catch (Exception e) {
        // Nếu xảy ra bất kỳ ngoại lệ hoặc lỗi nào: Hoàn tác nguyên trạng dữ liệu cũ
        JCSystem.abortTransaction();
        ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
    }
}
```

#### C. Hai Điều Cấm Kỵ khi Sử dụng Transaction trong Java Card:
1. **TUYỆT ĐỐI CẤM lồng giao dịch (No Nested Transactions)**: Không bao giờ gọi `JCSystem.beginTransaction()` khi đang có một giao dịch khác chưa được commit. Việc lồng giao dịch sẽ làm JCVM ném ngay ngoại lệ `TransactionException.IN_PROGRESS`.
2. **Kiểm soát dung lượng Commit Buffer**: Bộ đệm commit của vi điều khiển thẻ rất nhỏ (thường từ vài chục đến vài trăm byte). Không thực hiện sửa đổi các mảng dữ liệu có dung lượng quá lớn bên trong một giao dịch, nếu không bộ đệm sẽ bị tràn và ném ngoại lệ `TransactionException.BUFFER_FULL`.

---

## TỔNG KẾT & LỜI KHUYÊN DÀNH CHO SINH VIÊN

Việc làm chủ quy trình gỡ lỗi và kiểm thử ứng dụng Java Card trên môi trường NetBeans IDE là viên gạch nền tảng giúp sinh viên tự tin tiếp cận các kiến trúc bảo mật phần cứng cao cấp trong ngành An toàn Thông tin. Hãy luôn ghi nhớ trong tâm trí **6 Quy tắc Vàng của Java Card**:
1. **Zero Runtime Heap Allocation**: Cấp phát toàn bộ mảng và đối tượng một lần duy nhất trong hàm khởi tạo hoặc `install()`.
2. **Explicit Primitive Casting**: Luôn ép kiểu `(short)` cho mọi biểu thức số học nhị phân để triệt tiêu lỗi Integer Promotion.
3. **Transient Memory First**: Tận dụng tối đa mảng RAM Transient (`CLEAR_ON_DESELECT`) cho khóa phiên, bộ đệm tính toán và cờ xác thực để bảo vệ tuổi thọ ghi của EEPROM.
4. **Atomic Transaction Integrity**: Bảo vệ mọi cập nhật dữ liệu đa trường bằng khối `beginTransaction()` và `commitTransaction()`.
5. **APDU Buffer Discipline**: Tuân thủ nghiêm ngặt các offset chuẩn của `ISO7816` và luôn kiểm tra độ dài dữ liệu đến trước khi truy xuất.
6. **Defensive Status Word Signaling**: Chủ động bắt ngoại lệ và trả về các mã Status Word chuẩn xác để thiết bị đầu cuối xử lý lỗi an toàn.

*Chúc các bạn sinh viên Học viện Kỹ thuật Mật mã hoàn thành xuất sắc các bài thực hành và đồ án chuyên ngành Thẻ thông minh!*
