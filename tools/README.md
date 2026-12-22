# Công cụ dùng cho bài thực hành

`run_tests.py` ở thư mục gốc cần các bản tải sẵn trong thư mục này.

| Thư mục | Nội dung | Nguồn |
|---|---|---|
| `sdks/jc222_kit` | Java Card SDK 2.2.2: `api.jar`, converter, scriptgen | github.com/martinpaljak/oracle_javacard_sdks |
| `sdks/jc305u4_kit` | Thẻ mô phỏng `cref_t0.exe` cho Windows | cùng repo trên |
| `jdk8` | Temurin JDK 8, vì converter 2.2.2 không đọc được class của JDK mới | adoptium.net |
| `jcardsim` | jCardSim 3.0.6.0 và cầu nối `JcsRunner.java` | Maven Central, `com.klinec:jcardsim` |

Tải lại khi cần:

```powershell
git clone --depth 1 --filter=blob:none --sparse https://github.com/martinpaljak/oracle_javacard_sdks.git tools/sdks
git -C tools/sdks sparse-checkout set jc222_kit jc305u4_kit
```

JDK 8 là bản zip `OpenJDK8U-jdk_x64_windows_hotspot`, giải nén vào `tools/jdk8`. File `jcardsim-3.0.6.0.jar` đặt vào `tools/jcardsim`.

## Hai thẻ mô phỏng

- **cref** (mặc định) nạp đúng file CAP và chạy như thẻ thật: có hoàn tác giao dịch, tường lửa applet, EEPROM giữ qua reset. Không có RSA trên 512 bit và AES-ECB.
- **jCardSim** có đủ thuật toán nhưng `abortTransaction` không hoàn tác dữ liệu, nên chỉ dùng cho hai applet RSA và AES của lab 6.
