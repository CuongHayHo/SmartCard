# HƯỚNG DẪN NGỮ CẢNH PHÁT TRIỂN JAVA CARD (GEMINI.md)

Tài liệu này là quy chuẩn kỹ thuật bắt buộc áp dụng cho toàn bộ quá trình phát triển mã nguồn, rà soát kiến trúc và tối ưu hóa ứng dụng thẻ thông minh Java Card trong workspace. Mọi lập trình viên và tác tử AI (Agent) khi làm việc với dự án đều phải tuân thủ nghiêm ngặt các nguyên tắc, chuẩn mực và hướng dẫn được quy định dưới đây.

---

## 1. TỔNG QUAN MÔI TRƯỜNG & PHẠM VI DỰ ÁN

### 1.1. Nền tảng Mục tiêu
- **Công nghệ**: Java Card Technology (Phiên bản mục tiêu: **Java Card Classic Edition 2.2.2** và các phiên bản tương thích **3.0.x Classic**).
- **Môi trường thực thi (JCRE)**: Java Card Runtime Environment kết hợp Máy ảo Java Card (JCVM).
- **Kiến trúc phần cứng nhúng tiêu biểu**:
  - **CPU**: Vi điều khiển bảo mật 8-bit, 16-bit hoặc 32-bit RISC xung nhịp thấp (từ 5 MHz đến 33 MHz).
  - **RAM**: Dung lượng cực nhỏ, thường từ 1 KB đến 4 KB.
  - **EEPROM / Flash**: Bộ nhớ bất biến (Non-volatile), từ 32 KB đến 128 KB (hoặc vài trăm KB trên chip hiện đại), có giới hạn chu kỳ ghi/xóa vật lý (~100.000 đến 1.000.000 lần ghi).
  - **ROM**: Bộ nhớ chỉ đọc từ 32 KB đến 128 KB chứa Card OS, JCVM và các gói API chuẩn (`javacard.framework`, `javacard.security`,...).

### 1.2. Mô hình Giao tiếp
- **Tiêu chuẩn**: ISO/IEC 7816-3 (Tầng truyền dẫn vật lý/liên kết) và ISO/IEC 7816-4 (Tầng cấu trúc lệnh & tổ chức dữ liệu liên vận).
- **Giao thức truyền vận**: Hỗ trợ độc lập cả **T=0** (hướng ký tự, bán song công) và **T=1** (hướng khối, bán song công).
- **Cơ chế truyền thông**: Mô hình **Master - Slave** tuần tự, đơn luồng (Half-Duplex Request-Response):
  - Thiết bị đầu cuối (CAD / Host Reader) luôn đóng vai trò Master chủ động phát lệnh.
  - Thẻ thông minh đóng vai trò Slave thụ động: chỉ nhận Command APDU (C-APDU), xử lý và phản hồi duy nhất một Response APDU (R-APDU) kèm theo mã trạng thái 2 byte (Status Word SW1-SW2).

### 1.3. Mô hình Phân vùng Bộ nhớ
Smart Card phân chia thành 3 phân vùng bộ nhớ với đặc tính kỹ thuật đối lập:

| Loại bộ nhớ | Bản chất vật lý | Tốc độ truy xuất | Giới hạn chu kỳ ghi | Đối tượng lưu trữ | Quản lý vòng đời |
| :--- | :--- | :---: | :---: | :--- | :--- |
| **ROM** | Bất biến (Read Only) | Cực nhanh | Vô hạn (chỉ đọc) | Mã hệ điều hành thẻ, JCVM, các gói API chuẩn (`java.lang`, `javacard.*`). | Ghi cứng trong xưởng đúc chip. |
| **EEPROM / Flash** | Bền vững (Persistent) | Ghi chậm (~3-10ms) | **Giới hạn: 100k - 1M lần** | Mã CAP Applet, đối tượng bền vững (Persistent Objects), dữ liệu ví/tài khoản. | Tồn tại xuyên suốt các lần rút thẻ; tham gia cơ chế Transaction Rollback. |
| **RAM** | Tạm thời (Volatile) | Cực nhanh | Vô hạn | Call stack, biến cục bộ, APDU buffer, mảng tạm thời (Transient Arrays). | Mất sạch dữ liệu khi mất nguồn (Reset/Card removal); **không bị rollback** khi abort transaction. |

### 1.4. Tập con Ngôn ngữ Java (Java Card Subset)
Java Card là một **tập con tối giản nghiêm ngặt** của ngôn ngữ Java chuẩn (Java SE). Do hạn chế phần cứng, nhiều tính năng của Java SE bị loại bỏ hoàn toàn:

#### A. Các kiểu dữ liệu nguyên thủy
- **Được hỗ trợ đầy đủ**:
  - `byte` (8-bit có dấu, giá trị từ -128 đến 127): Là đơn vị thao tác cơ bản nhất.
  - `short` (16-bit có dấu, giá trị từ -32768 đến 32767): Kiểu số học chính, chỉ số mảng, độ dài mảng và mã trạng thái SW.
  - `boolean` (chiếm 1 byte trong bộ nhớ): Biểu thị `true` hoặc `false`.
- **Hỗ trợ tùy chọn (Optional)**:
  - `int` (32-bit có dấu): **Chỉ hỗ trợ nếu phần cứng và phiên bản JCVM cụ thể kích hoạt int support**. Nhằm đảm bảo mã nguồn có tính linh động tối đa (Portable) trên mọi dòng thẻ, **khuyến nghị không lạm dụng `int`** trong mã nguồn nghiệp vụ thông thường.
- **HOÀN TOÀN KHÔNG HỖ TRỢ**:
  - `char` (16-bit Unicode): Bị bãi bỏ. Mọi chuỗi văn bản ASCII đều phải xử lý dưới dạng mảng `byte[]`.
  - `double` và `float` (Số thực dấu phẩy động 32-bit / 64-bit): Bị bãi bỏ do không có bộ tính toán FPU phần cứng.
  - `long` (Số nguyên 64-bit): Bị bãi bỏ trên Java Card Classic 2.2.x. Các số nguyên siêu lớn (khóa mật mã) được lưu trữ qua mảng `byte[]`.
  - Lớp `java.lang.String` và `StringBuilder`: Bị bãi bỏ hoàn toàn để chống cấp phát rác trên heap.

#### B. Mảng (Arrays)
- **Chỉ hỗ trợ mảng 1 chiều**: Cho phép mảng kiểu nguyên thủy (`byte[]`, `short[]`, `boolean[]`) và mảng tham chiếu đối tượng (`Object[]`, `AID[]`).
- **Mảng đa chiều (Multidimensional Arrays)**: Hoàn toàn **BỊ CẤM**. Khai báo `byte[][]` sẽ bị Java Card Converter từ chối. Kỹ thuật thay thế: trải phẳng (flatten) ma trận thành mảng 1 chiều theo công thức `index = (short)(row * numCols + col)`.

#### C. Hướng đối tượng và Từ khóa Java
- **Được hỗ trợ**: Đóng gói (Package), Lớp (Class), Giao diện (Interface), Kế thừa đơn (`extends`), Đa hiện thực giao diện (`implements`), Đa hình (Polymorphism / Dynamic Binding), Ghi đè (Override), Nạp chồng (Overload), Phạm vi truy cập (`public`, `protected`, `private`, package-private).
- **BỊ CẤM / LOẠI BỎ**:
  - **Đa luồng**: Không hỗ trợ `Thread`, `Runnable`, từ khóa `synchronized`, từ khóa `volatile`.
  - **Thu gom rác**: Không hỗ trợ phương thức `finalize()`.
  - **Từ khóa `transient` của Java**: Không có ý nghĩa serialization trong Java Card (đối tượng tạm thời được tạo qua API `JCSystem.makeTransient...()`).
  - **Các từ khóa khác**: `native` (không cho phép trong Applet), `strictfp`, `assert`.
  - **Nạp lớp động & Phản chiếu**: Không hỗ trợ `ClassLoader`, `Class.forName()`, Reflection (`java.lang.reflect.*`).
  - **Tuần tự hóa**: Không hỗ trợ `java.io.Serializable`.

#### D. Chu trình 2 bước: Converter & Interpreter
1. **Off-card Converter**: Trình biên dịch Java (`javac`) biên dịch mã nguồn thành `.class`. Sau đó Java Card Converter kiểm tra nghiêm ngặt Java Card Subset và chuyển đổi các file `.class` thành gói nhị phân CAP (`.cap` - Converted Applet) và file xuất (`.exp`). Nếu phát hiện bất kỳ kiểu dữ liệu cấm hay cấu trúc không hỗ trợ nào, Converter sẽ phát sinh lỗi ngay lập tức.
2. **On-card Interpreter**: Máy ảo JCVM trên chip chỉ đọc và thực thi bytecode đã được tối ưu hóa từ CAP file.

---

## 2. 6 QUY TẮC VÀNG TRONG LẬP TRÌNH JAVA CARD (THE 6 GOLDEN RULES)

Mọi dòng mã nguồn viết cho Java Card bắt buộc phải tuân thủ 6 quy tắc vàng dưới đây. Bất kỳ sự vi phạm nào cũng có thể khiến ứng dụng bị Converter từ chối, gây cạn kiệt bộ nhớ thẻ hoặc làm hỏng phần cứng vĩnh viễn.

---

### QUY TẮC 1: ZERO RUNTIME HEAP ALLOCATION (Cấm Cấp Phát Bộ Nhớ Trong Runtime)

#### 1. Bản chất Kỹ thuật & Rủi ro
Trong máy ảo Java Card truyền thống (2.1.x, 2.2.x), **hoàn toàn không có trình thu gom rác tự động (Garbage Collector - GC)** chạy ngầm trong chu trình thực thi lệnh APDU. Khi toán tử `new` được gọi:
- Đối tượng được cấp phát trên bộ nhớ bền vững EEPROM.
- Khi phương thức kết thúc và biến tham chiếu mất đi, vùng nhớ đã cấp phát đó biến thành **"rác vĩnh viễn" (Permanent Memory Leak)** không thể thu hồi cho đến khi xóa toàn bộ Applet.
- Kể cả với các thiết bị Java Card 3.x có hỗ trợ Garbage Collector tùy chọn, việc gọi GC đòi hỏi chi phí tính toán cực lớn, làm gián đoạn độ trễ xử lý APDU và gây phân mảnh bộ nhớ (Fragmentation).
- Nếu gọi `new` liên tục trong phương thức `process()`, chỉ sau vài chục đến vài trăm lệnh APDU, bộ nhớ EEPROM sẽ bị tràn hoàn toàn (`SystemException.NO_RESOURCE`) và thẻ trở thành "cục gạch".

#### 2. Yêu cầu & Giải pháp
- **TUYỆT ĐỐI CẤM** sử dụng từ khóa `new` bên trong `process()`, `select()`, `deselect()` hoặc bất kỳ hàm trợ giúp nào được gọi trong quá trình nhận/phản hồi APDU.
- **Chiến lược Pre-allocation (Cấp phát trước)**:
  - Mọi thực thể đối tượng (`OwnerPIN`, `Cipher`, `Key`,...), mảng dữ liệu nghiệp vụ bền vững và mảng đệm tạm thời (Transient Buffer) **bắt buộc phải được cấp phát một lần duy nhất** trong phương thức tĩnh `install()` hoặc trong Constructor của Applet.
- **Tái sử dụng bộ đệm (Buffer Reuse)**:
  - Tận dụng mảng đệm APDU (`apdu.getBuffer()`) làm bộ đệm nháp để phân tích cú pháp và đóng gói dữ liệu trả về.
  - Sử dụng mảng byte Transient RAM cấp phát sẵn cho các tác vụ băm, mã hóa, tính toán trung gian.

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Cấp phát đối tượng/mảng trên heap trong runtime (process)
public void process(APDU apdu) {
    byte[] buf = apdu.getBuffer();
    // ...
    // NGUY HIỂM: Tạo mảng mới trong mỗi lệnh APDU -> Chết thẻ sau vài trăm lệnh!
    byte[] tempHash = new byte[32]; 
    sha256.doFinal(buf, ISO7816.OFFSET_CDATA, lc, tempHash, (short)0);
    // ...
}

// ✅ ĐÚNG: Cấp phát trước toàn bộ trong install/constructor và tái sử dụng
public class SecureWalletApplet extends Applet {
    // Khai báo tham chiếu mảng và đối tượng
    private byte[] tempRamBuffer;
    private OwnerPIN pin;
    private MessageDigest sha256;

    protected SecureWalletApplet() {
        // Cấp phát duy nhất 1 lần khi khởi tạo Applet
        pin = new OwnerPIN(PIN_TRY_LIMIT, PIN_MAX_SIZE);
        sha256 = MessageDigest.getInstance(MessageDigest.ALG_SHA_256, false);
        
        // Cấp phát mảng tạm trên RAM (Transient)
        tempRamBuffer = JCSystem.makeTransientByteArray((short)32, JCSystem.CLEAR_ON_DESELECT);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new SecureWalletApplet().register(bArray, (short)(bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        if (selectingApplet()) return;
        
        // TÁI SỬ DỤNG mảng transient đã cấp phát trước, KHÔNG gọi new!
        sha256.doFinal(buf, ISO7816.OFFSET_CDATA, (short)16, tempRamBuffer, (short)0);
        // ...
    }
}
```

---

### QUY TẮC 2: EXPLICIT PRIMITIVE CASTING (Ép Kiểu Tường Minh & Kiểm Soát Integer Promotion)

#### 1. Bản chất Kỹ thuật & Rủi ro
- Theo đặc tả ngôn ngữ Java (Java Language Specification), mọi phép toán số học hai ngôi giữa các kiểu nguyên nhỏ hơn `int` (`byte`, `short`) đều tự động chịu cơ chế **Binary Numeric Promotion**:
  - Trình biên dịch luôn thăng hạng các toán hạng lên kiểu 32-bit `int` trên ngăn xếp toán hạng (operand stack).
  - Kết quả trung gian của phép tính luôn mang kiểu `int`.
- **Hậu quả trên Java Card**:
  1. Trên các thẻ không hỗ trợ kiểu `int`, Converter sẽ phát sinh lỗi biên dịch ngay lập tức (`Error: int type not supported`).
  2. Việc gán trực tiếp kết quả phép tính cho biến kiểu `short` hoặc `byte` sẽ vi phạm cú pháp Java SE (`incompatible types: possible loss of precision: found int, required short`).
  3. Lỗi mở rộng dấu âm (Sign Extension): Khi chuyển đổi từ `byte` sang `short`, nếu byte có bit dấu là 1 (giá trị > 127 trong biểu diễn không dấu, ví dụ `0x80` = 128), Java sẽ mở rộng thành `0xFF80` (-128) thay vì `0x0080`.

#### 2. Yêu cầu & Giải pháp
- **Luôn luôn ép kiểu tường minh (Explicit Casting)** kết quả của mọi biểu thức số học về kiểu `short` hoặc `byte`.
- **Kiểm soát 5 trường hợp sử dụng kết quả số học không được gán** (Bắt buộc phải ép kiểu):
  1. **Kích thước khi tạo mảng mới**: `new byte[(short)(lenA + lenB)]`
  2. **Chỉ số truy xuất phần tử mảng**: `array[(short)(offset + 1)]`
  3. **Biểu thức điều kiện trong câu lệnh `if`**: `if ((short)(balance - amount) < 0)`
  4. **Tham số truyền vào phương thức**: `Util.setShort(buf, (short)0, (short)(valA + valB))`
  5. **Biểu thức điều khiển rẽ nhánh trong `switch`**: `switch ((short)(cmd & 0x0F))`
- **Bảng toán tử tạo kết quả trung gian kiểu `int`**:
  - Phép toán trung gian: `+`, `++`, `-`, `--`, `-` (unary minus), `<<`, `*`, `/`.
  - Phép toán cần ép kiểu cả toán hạng đầu vào: `%`, `>>`, `>>>`, `/`, `-` (unary minus).
- **Khử mở rộng bit dấu khi đọc độ dài không dấu**:
  - Khi đọc độ dài Lc hoặc giá trị byte từ APDU buffer sang short:
    `short length = (short)(buf[ISO7816.OFFSET_LC] & 0xFF);` (Bắt buộc phải `& 0xFF`).

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Để mặc định Integer Promotion gây lỗi Converter hoặc sai số
short balance = 1000;
byte amount = 50;
byte[] data = new byte[20];

// Lỗi biên dịch: int cannot be assigned to short
balance = balance - amount; 

// Lỗi: Biểu thức chỉ số mảng mang kiểu int (trên thẻ không hỗ trợ int sẽ chết Converter)
byte val = data[amount + 2]; 

// Lỗi Sign Extension nguy hiểm: buf[OFFSET_LC] = 0x85 (133 byte)
// (short)buf[OFFSET_LC] biến thành -123 thay vì 133!
short lc = (short)buf[ISO7816.OFFSET_LC]; 

// ✅ ĐÚNG: Ép kiểu tường minh và khử bit dấu
// Ép kiểu toàn bộ biểu thức về short
balance = (short)(balance - amount); 

// Ép kiểu chỉ số mảng tường minh về short
byte val = data[(short)(amount + 2)]; 

// Ép kiểu tham số khi gọi hàm
Util.setShort(buf, (short)0, (short)(balance + 10));

// Khử mở rộng dấu khi đọc byte không dấu sang short
short lc = (short)(buf[ISO7816.OFFSET_LC] & 0xFF);

// Ép kiểu biểu thức điều kiện if
if ((short)(balance - (short)500) < 0) {
    ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
}
```

---

### QUY TẮC 3: PERSISTENT WEAR LEVELING & TRANSIENT MEMORY (Tối Ưu EEPROM & Ưu Tiên RAM Transient)

#### 1. Bản chất Kỹ thuật & Rủi ro
- **Giới hạn vật lý của EEPROM/Flash**:
  - Mỗi ô nhớ EEPROM chỉ chịu được khoảng **100.000 đến 1.000.000 chu kỳ ghi**.
  - Tốc độ ghi EEPROM rất chậm (mất từ 3ms đến 10ms cho mỗi khối ghi), gây nghẽn hiệu năng giao tiếp thẻ.
  - Nếu sử dụng biến thành viên (instance field trên EEPROM) để làm biến đếm vòng lặp, lưu trạng thái mã hóa tạm hoặc lưu cờ phiên đăng nhập, ô nhớ đó sẽ nhanh chóng bị "chai" (Hardware Wear-out), làm hỏng thẻ vật lý vĩnh viễn.
- **Rủi ro rò rỉ dữ liệu mật mã**: Dữ liệu lưu trên EEPROM tồn tại vĩnh viễn kể cả khi rút thẻ. Nếu lưu khóa phiên (Session Key) hoặc mã PIN giải mã trên EEPROM, kẻ tấn công có thể soi quét ô nhớ (Memory Dumping / Fault Injection).

#### 2. Yêu cầu & Giải pháp
- **Sử dụng Mảng Transient (RAM) cho toàn bộ dữ liệu tạm thời**:
  - Dữ liệu trong mảng transient được lưu trên **RAM**, tốc độ đọc/ghi cực nhanh, chu kỳ ghi **vô hạn**.
  - Không tiêu tốn tuổi thọ ghi của EEPROM.
  - Dữ liệu tự động bị JCRE xóa sạch về 0 (`0x00`) khi sự kiện xảy ra, chống lộ khóa mật mã.
- **Lựa chọn đúng loại sự kiện Transient**:
  - `JCSystem.CLEAR_ON_RESET`: Dữ liệu bị xóa khi thẻ bị rút nguồn hoặc reset. Phù hợp cho dữ liệu toàn cục chia sẻ giữa nhiều applet trong cùng một phiên cắm thẻ.
  - `JCSystem.CLEAR_ON_DESELECT`: Dữ liệu bị xóa khi reset thẻ **VÀ** bất kỳ khi nào Applet sở hữu bị bỏ chọn (`deselect()`). Bắt buộc dùng cho **Khóa phiên (Session Key), Cờ xác thực PIN, Vector khởi tạo IV, Bộ đệm tính toán riêng của Applet**.
- **Lưu ý đặc biệt**: Thao tác ghi trên mảng Transient **không tham gia vào Transaction Rollback** (dữ liệu trong mảng transient không bị hoàn tác khi `abortTransaction()` được gọi).

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Dùng biến instance EEPROM cho dữ liệu phiên tạm thời
public class InsecureApplet extends Applet {
    // Biến nằm trên EEPROM bền vững!
    // Ghi mỗi lần xác thực PIN -> Làm chai EEPROM và lưu vết cờ bảo mật khi rút thẻ!
    private boolean isPinValidated; 
    private byte[] sessionKey = new byte[16]; // Nằm trên EEPROM!
    // ...
}

// ✅ ĐÚNG: Sử dụng mảng Transient trên RAM CLEAR_ON_DESELECT
public class SecureApplet extends Applet {
    // Tham chiếu đối tượng nằm trên EEPROM, nhưng vùng dữ liệu phần tử nằm trên RAM!
    private boolean[] authState; 
    private byte[] sessionKey;
    private static final short IDX_PIN_OK = 0;

    protected SecureApplet() {
        // Cấp phát mảng transient 1 phần tử boolean trên RAM, tự xóa khi deselect
        authState = JCSystem.makeTransientBooleanArray((short)1, JCSystem.CLEAR_ON_DESELECT);
        // Cấp phát mảng transient 16 byte chứa khóa phiên AES
        sessionKey = JCSystem.makeTransientByteArray((short)16, JCSystem.CLEAR_ON_DESELECT);
    }

    public void process(APDU apdu) {
        // ...
        // Ghi vào RAM: Cực nhanh, không tốn chu kỳ EEPROM, tự động reset khi rút thẻ
        authState[IDX_PIN_OK] = true; 
    }

    public void deselect() {
        // JCRE tự động xóa authState về false, nhưng lập trình viên chủ động dọn dẹp thêm
        authState[IDX_PIN_OK] = false;
        Util.arrayFillNonAtomic(sessionKey, (short)0, (short)sessionKey.length, (byte)0x00);
    }
}
```

---

### QUY TẮC 4: ATOMIC TRANSACTION INTEGRITY (Bảo Vệ Tính Nguyên Tử & Chống Card Tearing)

#### 1. Bản chất Kỹ thuật & Rủi ro
- **Hiện tượng "Xé thẻ" (Card Tearing / Unexpected Power Loss)**:
  - Smart Card lấy nguồn điện trực tiếp từ khe đọc tiếp xúc hoặc trường sóng vô tuyến NFC. Người dùng có thể rút thẻ hoặc di chuyển thẻ ra ngoài vùng sóng bất kỳ lúc nào giữa chừng.
  - Nếu Applet đang thực hiện một giao dịch phức hợp (ví dụ: trừ tiền ví điện tử 500.000đ ở biến A và cộng điểm thưởng ở biến B), việc mất nguồn giữa hai thao tác này sẽ khiến dữ liệu thẻ bị sai lệch nghiêm trọng và không thể tự phục hồi.
- **Tính nguyên tử mặc định (Default Atomicity)**:
  - Java Card chỉ bảo đảm tính nguyên tử cho việc ghi **một trường nguyên thủy đơn lẻ** hoặc **một phần tử mảng đơn lẻ**. Mọi chuỗi thao tác cập nhật từ 2 trường/phần tử trở lên đều **không an toàn** nếu không bọc trong Transaction.

#### 2. Yêu cầu & Giải pháp
- **Bọc mọi chuỗi cập nhật liên quan trong khối Transaction của `JCSystem`**:
  - `JCSystem.beginTransaction()`: Mở giao dịch. Mọi thao tác ghi EEPROM sau thời điểm này được ghi tạm vào bộ đệm Commit Buffer.
  - `JCSystem.commitTransaction()`: Áp dụng đồng loạt và vĩnh viễn các thay đổi vào EEPROM.
  - `JCSystem.abortTransaction()`: Hủy bỏ toàn bộ thay đổi, phục hồi trạng thái EEPROM về trước thời điểm mở giao dịch.
- **Các ràng buộc kỹ thuật sống còn**:
  1. **TUYỆT ĐỐI CẤM lồng giao dịch (No Nested Transactions)**: Gọi `beginTransaction()` khi đang có một giao dịch chưa commit sẽ ném `TransactionException.IN_PROGRESS`.
  2. **Kiểm soát dung lượng Commit Buffer**: Bộ đệm commit trên thẻ rất hạn chế (thường từ vài chục đến vài trăm bytes). Không sửa đổi quá nhiều dữ liệu mảng lớn bên trong 1 transaction; nếu tràn sẽ ném `TransactionException.BUFFER_FULL`.
  3. **Cơ chế Rollback tự động khi có ngoại lệ không bắt**: Nếu một ngoại lệ (ví dụ `ISOException`) thoát ra khỏi phương thức `process()` khi transaction đang mở, JCRE sẽ **tự động gọi abortTransaction()** trước khi trả mã lỗi về cho CAD. Tuy nhiên, lập trình viên vẫn bắt buộc phải viết khối `try-catch` chủ động gọi `abortTransaction()` để giải phóng tài nguyên.

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Cập nhật nhiều trường EEPROM mà không có Transaction
public void processDebit(short amount, short loyaltyBonus) {
    // Nếu rút thẻ ngay tại đây: Thẻ bị trừ tiền nhưng CHƯA ĐƯỢC CỘNG ĐIỂM!
    balance = (short)(balance - amount); 
    loyaltyPoints = (short)(loyaltyPoints + loyaltyBonus); 
}

// ✅ ĐÚNG: Mô hình Giao dịch Nguyên tử Chuẩn mực Chống Card Tearing
public void processDebit(short amount, short loyaltyBonus) {
    // 1. Kiểm tra điều kiện nghiệp vụ trước
    if ((short)(balance - amount) < 0) {
        ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
    }

    // 2. Mở giao dịch
    JCSystem.beginTransaction();
    try {
        // Cập nhật các trường dữ liệu trên EEPROM
        balance = (short)(balance - amount);
        loyaltyPoints = (short)(loyaltyPoints + loyaltyBonus);
        
        // Hoàn tất giao dịch an toàn
        JCSystem.commitTransaction();
    } catch (Exception e) {
        // Phục hồi nguyên trạng EEPROM nếu xảy ra bất kỳ ngoại lệ nào
        JCSystem.abortTransaction();
        ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
    }
}
```

---

### QUY TẮC 5: APDU BUFFER & OFFSET DISCIPLINE (Kỷ Luật Quản Lý Bộ Đệm & Offset APDU)

#### 1. Bản chất Kỹ thuật & Rủi ro
- Mảng đệm APDU (`apdu.getBuffer()`) là một mảng byte RAM toàn cục được chia sẻ giữa JCRE và Applet.
- Kích thước tối thiểu của buffer là **133 bytes**, thông thường là 261 bytes (cho Short APDU).
- Việc hardcode chỉ số ma thuật (magic numbers như `buf[0]`, `buf[1]`, `buf[4]`, `buf[5]`) làm giảm nghiêm trọng tính bảo trì mã nguồn, dễ gây sai lệch offset khi chuyển đổi giữa các chuẩn APDU.
- Gọi sai thứ tự các hàm I/O của lớp `APDU` sẽ làm đứt gãy cỗ máy trạng thái JCRE, dẫn đến `APDUException.ILLEGAL_USE`.

#### 2. Yêu cầu & Giải pháp
- **Tuân thủ tuyệt đối các hằng số tiêu chuẩn của `javacard.framework.ISO7816`**:
  - `ISO7816.OFFSET_CLA = 0`
  - `ISO7816.OFFSET_INS = 1`
  - `ISO7816.OFFSET_P1 = 2`
  - `ISO7816.OFFSET_P2 = 3`
  - `ISO7816.OFFSET_LC = 4`
  - `ISO7816.OFFSET_CDATA = 5`
- **Xử lý lệnh SELECT Applet ở đầu phương thức `process()`**:
  - Lệnh `SELECT FILE` kích hoạt Applet cũng được JCRE đưa vào hàm `process()`. Bắt buộc kiểm tra `if (selectingApplet()) return;` để JCRE tự trả về `0x9000`, tránh rơi vào switch-case làm báo lỗi `SW_INS_NOT_SUPPORTED`.
- **Quy trình Nhận dữ liệu (Incoming Stream)**:
  - Gọi `short bytesRead = apdu.setIncomingAndReceive();` để đọc block dữ liệu đầu tiên vào buffer tại `OFFSET_CDATA`.
  - Nếu dữ liệu dài hơn bộ đệm, dùng vòng lặp gọi `apdu.receiveBytes(bOff)`.
- **Quy trình Gửi dữ liệu (Outgoing Stream)**:
  - *Đối với dữ liệu ngắn nằm sẵn trong APDU Buffer*: Dùng phương thức tối ưu `apdu.setOutgoingAndSend(offset, length);`.
  - *Đối với dữ liệu nằm trên mảng khác hoặc dữ liệu lớn*: Tuân thủ đúng 3 bước:
    1. `short le = apdu.setOutgoing();`
    2. `apdu.setOutgoingLength(actualLen);`
    3. `apdu.sendBytesLong(outData, srcOffset, actualLen);` hoặc `apdu.sendBytes(bOff, len);`.

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Hardcode số ma thuật, không kiểm tra selectingApplet, gọi sai hàm I/O
public void process(APDU apdu) {
    byte[] buf = apdu.getBuffer();
    // Thiếu selectingApplet() -> Có thể ném lỗi sai khi SELECT!
    
    // NGUY HIỂM: Hardcode chỉ số 0, 1, 4, 5
    if (buf[0] != (byte)0x80) ISOException.throwIt((short)0x6E00);
    if (buf[1] == (byte)0x20) {
        // Đọc dữ liệu sai: Không gọi setIncomingAndReceive() trước khi đọc buf[5]!
        byte pinDigit1 = buf[5]; 
    }
}

// ✅ ĐÚNG: Tuân thủ hằng số chuẩn ISO7816 và cỗ máy trạng thái APDU I/O
public void process(APDU apdu) {
    byte[] buf = apdu.getBuffer();

    // 1. Thoát ngay nếu là lệnh SELECT kích hoạt Applet
    if (selectingApplet()) {
        return;
    }

    // 2. Kiểm tra Class byte bằng hằng số chuẩn
    if (buf[ISO7816.OFFSET_CLA] != CLA_PROPRIETARY) {
        ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
    }

    // 3. Phân nhánh lệnh theo INS bằng hằng số chuẩn
    switch (buf[ISO7816.OFFSET_INS]) {
        case INS_VERIFY_PIN:
            handleVerifyPin(apdu);
            break;
        case INS_GET_BALANCE:
            handleGetBalance(apdu);
            break;
        default:
            ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
    }
}

private void handleVerifyPin(APDU apdu) {
    byte[] buf = apdu.getBuffer();
    // Nhận dữ liệu đến đúng chuẩn
    short byteRead = apdu.setIncomingAndReceive();
    short lc = (short)(buf[ISO7816.OFFSET_LC] & 0xFF);
    
    if (byteRead != lc || lc != (short)4) {
        ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
    }
    
    // Đọc an toàn từ OFFSET_CDATA
    if (!pin.check(buf, ISO7816.OFFSET_CDATA, (byte)lc)) {
        ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
    }
}

private void handleGetBalance(APDU apdu) {
    byte[] buf = apdu.getBuffer();
    // Ghi dữ liệu phản hồi vào đầu buffer APDU
    Util.setShort(buf, (short)0, balance);
    // Gửi phản hồi 2 byte an toàn trong 1 hàm rút gọn
    apdu.setOutgoingAndSend((short)0, (short)2);
}
```

---

### QUY TẮC 6: STANDARDIZED EXCEPTION THROWING (Ném Ngoại Lệ Không Cấp Phát Heap)

#### 1. Bản chất Kỹ thuật & Rủi ro
- Lớp `Throwable` và `Exception` trong Java Card hoàn toàn **không hỗ trợ chuỗi String** (không có `new Exception("Error message")`, không có `getMessage()`, không có `printStackTrace()`).
- Nếu dùng cú pháp Java SE thông thường: `throw new ISOException(...)`, mỗi lần ném ngoại lệ hệ thống sẽ cấp phát một đối tượng mới trên bộ nhớ, dẫn đến cạn kiệt RAM/EEPROM ngay khi có kẻ tấn công cố tình gửi lệnh sai để vét cạn tài nguyên.

#### 2. Yêu cầu & Giải pháp
- **Sử dụng cơ chế Ngoại lệ Singleton tái sử dụng qua phương thức tĩnh**:
  - Không bao giờ gọi `new` cho đối tượng ngoại lệ.
  - Sử dụng **`ISOException.throwIt(short sw)`** để kết thúc ngay lập tức lệnh APDU hiện tại và yêu cầu JCRE trả về mã trạng thái Status Word (SW1-SW2) cho đầu đọc host.
  - Sử dụng **`CardException.throwIt(short reason)`** hoặc `CardRuntimeException.throwIt(short reason)` khi xử lý ngoại lệ nghiệp vụ kiểm tra nội bộ bên trong applet.
- **Phân biệt phạm vi sử dụng**:
  - `ISOException.throwIt(sw)`: Dành riêng cho tầng giao tiếp APDU; mã `sw` sẽ được đưa trực tiếp vào 2 byte cuối cùng của phản hồi R-APDU (ví dụ `0x9000`, `0x6982`, `0x6A86`).
  - `CardException.throwIt(reason)`: Dành cho logic nội bộ giữa các phương thức của Applet hoặc khi ném ngoại lệ qua giao diện chia sẻ `Shareable`.

#### 3. Minh họa Code: Đúng vs Sai

```java
// ❌ SAI: Cấp phát ngoại lệ mới bằng từ khóa new hoặc dùng chuỗi String
public void checkPermission() throws Exception {
    if (!isAuthenticated) {
        // Lỗi biên dịch: Không có String constructor và gây rò rỉ heap nghiêm trọng!
        throw new Exception("Access Denied"); 
    }
    if (balance < 0) {
        // CẤM: Không gọi new ISOException!
        throw new ISOException(ISO7816.SW_CONDITIONS_NOT_SATISFIED); 
    }
}

// ✅ ĐÚNG: Ném ngoại lệ chuẩn qua phương thức tĩnh throwIt không tốn heap
public void checkPermission() {
    if (!isAuthenticated) {
        // Ném mã trạng thái SW trực tiếp về đầu đọc thẻ: 0x6982
        ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
    }
    if (balance < 0) {
        // Ném mã trạng thái SW trực tiếp: 0x6985
        ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
    }
}
```

---

## 3. TIÊU CHUẨN LẬP TRÌNH & ĐẶT TÊN (CODING STANDARDS)

### 3.1. Quy ước Đặt Định Danh Ứng Dụng (AID Naming Conventions)
Cấu trúc AID tuân thủ nghiêm ngặt tiêu chuẩn **ISO/IEC 7816-5**:

$$\text{AID} = \text{RID (5 bytes)} + \text{PIX (0 đến 11 bytes)}$$

- **RID (Registered Application Provider Identifier)**: Gồm chính xác **5 bytes**, do tổ chức tiêu chuẩn hóa quốc tế (ISO) cấp cho nhà phát hành thẻ.
  - RID kiểm thử quốc tế của Java Card Forum: `(byte)0xA0, (byte)0x00, (byte)0x00, (byte)0x00, (byte)0x62`.
- **PIX (Proprietary Application Identifier Extension)**: Từ **0 đến 11 bytes**, do đơn vị phát triển tự định nghĩa để phân biệt ứng dụng hoặc phiên bản.
  - Ví dụ PIX cho Package: `(byte)0x01, (byte)0x01`
  - Ví dụ PIX cho Applet Instance: `(byte)0x01, (byte)0x01, (byte)0x01`
- **Quy tắc độ dài**: Tổng độ dài AID bắt buộc nằm trong khoảng từ **5 đến 16 bytes**. Bất kỳ độ dài nào nhỏ hơn 5 hoặc lớn hơn 16 sẽ bị JCRE từ chối (`SystemException.ILLEGAL_VALUE`).

### 3.2. Quy ước Mã Lớp (CLA), Mã Lệnh (INS) và Status Words (SW)
- **Mã lớp CLA**:
  - `(byte)0x00`: Lệnh tiêu chuẩn liên vận theo ISO 7816-4 (như SELECT FILE).
  - `(byte)0x80` hoặc `(byte)0x84`: Lệnh riêng biệt do ứng dụng tự định nghĩa (Proprietary Commands, bảo mật thông thường hoặc Secure Messaging).
- **Mã lệnh INS**:
  - Đặt tên theo mẫu hằng số: `INS_<VERB_NOUN>`.
  - Phải được ép kiểu tường minh về `(byte)`:
    ```java
    public static final byte INS_VERIFY_PIN     = (byte)0x20;
    public static final byte INS_CHANGE_PIN     = (byte)0x22;
    public static final byte INS_CREDIT         = (byte)0x30;
    public static final byte INS_DEBIT          = (byte)0x40;
    public static final byte INS_GET_BALANCE    = (byte)0x50;
    public static final byte INS_GET_SERIAL     = (byte)0x52;
    ```
- **Bảng Tra Cứu Status Words Chuẩn Khuyến Nghị**:

| Hằng số trong `ISO7816` | Mã Hex | Ý nghĩa kỹ thuật |
| :--- | :---: | :--- |
| `SW_NO_ERROR` | `0x9000` | Lệnh thực thi thành công hoàn toàn. |
| `SW_BYTES_REMAINING_00` | `0x6100` | Còn dữ liệu chờ lấy (dùng trong giao thức T=0). |
| `SW_CORRECT_LENGTH_00` | `0x6C00` | Sai độ dài Le; byte thấp chỉ định độ dài chính xác thẻ yêu cầu. |
| `SW_WRONG_LENGTH` | `0x6700` | Độ dài dữ liệu Lc hoặc Le không chính xác. |
| `SW_SECURITY_STATUS_NOT_SATISFIED` | `0x6982` | Điều kiện bảo mật chưa thỏa mãn (chưa xác thực PIN hoặc xác thực thất bại). |
| `SW_FILE_INVALID` | `0x6983` | Tập tin/Applet đã bị khóa hoặc hết hạn. |
| `SW_CONDITIONS_NOT_SATISFIED` | `0x6985` | Điều kiện thực hiện lệnh không hợp lệ (ví dụ: tài khoản không đủ số dư). |
| `SW_COMMAND_NOT_ALLOWED` | `0x6986` | Lệnh không được phép trong trạng thái hiện tại. |
| `SW_APPLET_SELECT_FAILED` | `0x6999` | Phương thức `select()` từ chối kích hoạt applet. |
| `SW_WRONG_DATA` | `0x6A80` | Dữ liệu tham số trong Payload C-APDU sai định dạng. |
| `SW_FUNC_NOT_SUPPORTED` | `0x6A81` | Tính năng chưa được hỗ trợ. |
| `SW_FILE_NOT_FOUND` | `0x6A82` | Không tìm thấy tập tin / AID yêu cầu. |
| `SW_RECORD_NOT_FOUND` | `0x6A83` | Không tìm thấy bản ghi. |
| `SW_INCORRECT_P1P2` | `0x6A86` | Giá trị tham số P1 hoặc P2 không chính xác. |
| `SW_WRONG_P1P2` | `0x6B00` | Cặp tham số P1-P2 không hợp lệ. |
| `SW_INS_NOT_SUPPORTED` | `0x6D00` | Mã lệnh INS không được Applet hỗ trợ. |
| `SW_CLA_NOT_SUPPORTED` | `0x6E00` | Mã lớp lệnh CLA không được Applet hỗ trợ. |
| `SW_UNKNOWN` | `0x6F00` | Lỗi nội bộ không xác định (Internal system fault). |

### 3.3. Tiêu Chuẩn Thao Tác Mảng Với `javacard.framework.Util`
Thay vì duyệt vòng lặp `for` tốn chu kỳ CPU, bắt buộc sử dụng các hàm tối ưu hóa cấp thấp của lớp `Util`:

1. **Khi nào dùng `Util.arrayCopy` (Atomic Copy)**:
   - Khi mảng đích nằm trên **EEPROM** và thao tác sao chép cần được bảo vệ tính nguyên tử (tự động rollback nếu xảy ra xé thẻ hoặc ném ngoại lệ trong transaction).
   - Ví dụ: Cập nhật dữ liệu hồ sơ cá nhân của người dùng trên EEPROM.
2. **Khi nào dùng `Util.arrayCopyNonAtomic` (Non-Atomic Copy)**:
   - Khi mảng đích nằm trên **RAM** (mảng Transient hoặc APDU buffer). Bộ nhớ RAM không có cơ chế rollback, nên dùng `arrayCopyNonAtomic` để **tăng tốc độ thực thi gấp nhiều lần** và không làm đầy bộ đệm Commit Buffer của transaction.
   - Khi sao chép các khối dữ liệu lớn trong EEPROM mà nghiệp vụ chấp nhận không cần rollback để tối ưu hiệu năng.
3. **Các hàm tiện ích khác**:
   - `Util.arrayCompare(src, srcOff, dest, destOff, len)`: So sánh 2 mảng byte (nhanh hơn tự so sánh bằng vòng lặp).
   - `Util.arrayFillNonAtomic(buf, off, len, val)`: Điền giá trị đồng nhất vào mảng.
   - `Util.getShort(buf, off)`: Ghép 2 byte liên tiếp Big-Endian thành kiểu `short`.
   - `Util.setShort(buf, off, sValue)`: Tách số `short` thành 2 byte liên tiếp Big-Endian trong mảng.
   - `Util.makeShort(b1, b2)`: Ghép 2 byte thành 1 số `short` không qua mảng.

---

## 4. LƯU Ý KỸ THUẬT & HƯỚNG DẪN THỰC THI CHO CÁC PHIÊN LÀM VIỆC TIẾP THEO

### 4.1. Pre-Converter Checklist (Kiểm Tra Trước Khi Build CAP File)
Trước khi gọi trình biên dịch và Java Card Converter để đóng gói file CAP, lập trình viên và Agent bắt buộc phải rà soát mã nguồn qua bảng kiểm tra 7 điểm sau:

- [ ] **1. Kiểu dữ liệu (Primitive Audit)**: Đảm bảo không có bất kỳ khai báo `char`, `float`, `double`, `long`, `String` hay mảng đa chiều `[][]` nào trong mã nguồn.
- [ ] **2. Ép kiểu tường minh (Casting Audit)**: Mọi biểu thức số học (`+`, `-`, `*`, `/`, `<<`,...) đều được bọc trong `(short)(...)` hoặc `(byte)(...)`. Mọi chỉ số mảng và kích thước mảng đều được ép kiểu về `(short)`. Mọi phép đọc byte không dấu đều có mặt nạ `& 0xFF`.
- [ ] **3. Cấp phát bộ nhớ (Zero Runtime Heap Audit)**: Xác nhận không có từ khóa `new` nào nằm trong `process()`, `select()`, `deselect()` hay các phương thức con xử lý lệnh. Toàn bộ đối tượng phải được tạo trong `install()` hoặc Constructor.
- [ ] **4. Bộ nhớ Tạm (Transient Audit)**: Các mảng lưu khóa phiên, cờ đăng nhập và bộ đệm nháp đều được tạo bằng `JCSystem.makeTransientByteArray(..., JCSystem.CLEAR_ON_DESELECT)`.
- [ ] **5. Giao dịch nguyên tử (Transaction Audit)**: Mọi thao tác cập nhật đồng thời từ 2 trường EEPROM trở lên đều được bọc trong `JCSystem.beginTransaction()` ... `commitTransaction()`, có khối `catch` gọi `abortTransaction()`. Xác nhận không có khối transaction lồng nhau.
- [ ] **6. Kỷ luật APDU (Offset & Flow Audit)**: Phương thức `process()` bắt đầu bằng `if (selectingApplet()) return;`. Các chỉ số mảng header APDU sử dụng hằng số `ISO7816.OFFSET_...`. Đọc dữ liệu bằng `setIncomingAndReceive()`, gửi dữ liệu bằng `setOutgoingAndSend()` hoặc bộ 3 hàm tuần tự.
- [ ] **7. Ngoại lệ (Exception Audit)**: Ngoại lệ APDU chỉ ném bằng `ISOException.throwIt(sw)`. Tuyệt đối không dùng `throw new ...`.

### 4.2. Cách Tra Cứu và Áp Dụng Agent Skill `skills/javacard-dev/`
Khi cần thực hiện các tác vụ chuyên biệt trong các phiên làm việc tiếp theo, hãy tra cứu các tài liệu tham chiếu tương ứng trong Agent Skill:

```
skills/javacard-dev/
├── SKILL.md                          <- File hướng dẫn tổng quan, workflow 5 bước và các checklist
└── references/
    ├── language-features.md          <- Tra cứu chi tiết tập con Java, ép kiểu số học và 5 trường hợp không gán
    ├── api-reference.md              <- Tra cứu chi tiết Vòng đời Applet, APDU I/O, AID và Status Words
    ├── transactions-transient.md     <- Tra cứu chi tiết cơ chế Transaction ACID, Card Tearing và RAM Transient
    └── applet-patterns.md            <- Tra cứu mẫu Applet Skeleton công nghiệp, Command Dispatcher và SIO
```

**Bản đồ Tra Cứu Nhanh Theo Nhu Cầu**:
- **Cần cấu trúc khung sườn Applet chuẩn hoặc lệnh APDU**: Đọc `references/applet-patterns.md`.
- **Gặp lỗi chuyển đổi kiểu dữ liệu hoặc thăng cấp số học**: Đọc `references/language-features.md`.
- **Cần xử lý I/O truyền dữ liệu dài (chunking) qua APDU**: Đọc `references/api-reference.md`.
- **Cần thiết kế ví điện tử an toàn chống rút thẻ đột ngột**: Đọc `references/transactions-transient.md`.
- **Cần chia sẻ thông tin an toàn giữa hai Applet**: Đọc phần Shareable Interface trong `references/applet-patterns.md`.
