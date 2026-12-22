# Bài thực hành Java Card

Code của 6 bài thực hành môn Java Card, viết cho Java Card Classic 2.2.2. Mỗi bài có applet, script APDU để kiểm tra và một lệnh chung để biên dịch, tạo file CAP rồi chạy trên thẻ mô phỏng.

| Bài | Nội dung |
|---|---|
| [BaiThucHanh1](BaiThucHanh1) | Làm quen với APDU: máy tính bỏ túi, in chuỗi, tính diện tích, hồ sơ sinh viên, APDU dài |
| [BaiThucHanh2](BaiThucHanh2) | Đối tượng liên tục và tạm thời, xác thực PIN, bộ đệm thông tin sinh viên |
| [BaiThucHanh3](BaiThucHanh3) | Thao tác nguyên tố và giao dịch |
| [BaiThucHanh4](BaiThucHanh4) | Tham số cài đặt trong `install()`, quản lý điểm thi |
| [BaiThucHanh5](BaiThucHanh5) | Chia sẻ đối tượng giữa các applet, tường lửa |
| [BaiThucHanh6](BaiThucHanh6) | SHA-1, chữ ký RSA, mã hóa AES, số ngẫu nhiên |

Câu trả lời lý thuyết của bài 2 ở [TRA_LOI.md](BaiThucHanh2/TRA_LOI.md).

## Cài đặt

Cần Windows, Git và Python 3 (đã chạy với 3.13). SDK, JDK 8 và thẻ mô phỏng nặng khoảng 150 MB nên không nằm trong repo. Tải về thư mục `tools` theo [tools/README.md](tools/README.md).

## Chạy

Chạy ở thư mục gốc:

```powershell
python run_tests.py                                           # tất cả, khoảng 10 giây
python run_tests.py BaiThucHanh4                              # một bài
python run_tests.py -v BaiThucHanh4/scripts/test_diemthi.scr  # một script, in từng APDU
python run_tests.py --build BaiThucHanh6                      # chỉ tạo file CAP
```

File CAP nằm trong `dist` của từng bài. Cú pháp script `.scr` được mô tả ở đầu file [run_tests.py](run_tests.py).

Bài 2 đến 6 có sẵn `build.xml` cho Ant và NetBeans: target `dist` tạo CAP, `run` chạy script. Cách debug bài 1 bằng NetBeans có trong [HUONG_DAN_DEBUG_NETBEANS.md](BaiThucHanh1/HUONG_DAN_DEBUG_NETBEANS.md).

## AID và mã lệnh

Bài 1 dùng `CLA A0`, trừ `APDU_Extended`. Các applet còn lại dùng `CLA 00`.

### Bài 1

| Applet | AID | INS |
|---|---|---|
| `Calculator` | `11223344550000` | `00` cộng, `01` trừ, `02` nhân, `03` chia; hai số ở P1, P2 |
| `Bai1Applet` | `11223344550101` | `01` in lời chào |
| `Bai2Applet` | `11223344550201` | `01` họ tên, `02` ngày sinh, `03` cả hai |
| `Bai3Applet` | `11223344550301` | `01` hình vuông (cạnh ở P1), `02` hình chữ nhật (hai cạnh ở P1, P2) |
| `Bai4Applet` | `11223344550401` | `01` nhập hồ sơ, `02` in (P1 = 0 cả chuỗi, 1 đến 4 từng trường) |
| `APDU_Extended` | `11223344550701` | `01` nhập tới 1024 byte, `02` xuất lại |

### Bài 2 đến 6

| Applet | AID | INS |
|---|---|---|
| `bai2_Object.Applet1` | `11223344550201` | `00` đọc giá trị, `01` cập nhật |
| `bai2_Object.XacThucPIN` | `11223344550202` | `00` xác thực, `01` số lần nhập sai |
| `bai2_Object.NhapSinhVien` | `11223344550203` | `00` nhập, `01` in rồi xóa bộ đệm |
| `bai3_Transaction.Applet1` | `11223344550301` | `00` chạy giao dịch, `01` đọc kết quả |
| `bai3_Transaction.Applet2` | `11223344550302` | `00` hủy giao dịch và đọc kết quả |
| `bai4_InstallMethod.Applet2` | `11223344550402` | `00` in tham số cài đặt |
| `bai4_InstallMethod.DiemThi` | `11223344550403` | `00` nhập, `01` in, `02` sửa, `03` xóa, `04` xem tham số cài đặt |
| `masterPack.masterApp` | `1122334455050000` | cung cấp đối tượng chia sẻ |
| `slavePack.slaveApp` | `1122334455050101` | `00` lấy mảng, `01` truyền mảng riêng, `02` tính điểm |
| `slavePack.slaveApp1` | `1122334455050102` | `00` tính điểm qua lớp `sinhVien` |
| `bai6_Crypto.Applet1`, `Applet2` | `11223344550601`, `11223344550602` | `00` tính SHA-1 |
| `bai6_Crypto.Applet3_RSA` | `11223344550603` | `00` ký, `01` kiểm tra chữ ký |
| `bai6_Crypto.Applet4_Cipher` | `11223344550604` | `00` mã hóa, `01` giải mã |
| `bai6_Crypto.Applet5_Random` | `11223344550605` | `00` sinh 10 byte ngẫu nhiên |

### Ví dụ

| Applet | Gửi | Nhận |
|---|---|---|
| `Calculator`, 2 + 3 | `A0000203` | `0005 9000` |
| `XacThucPIN`, PIN `1234` | `000000000431323334` | `9000` |
| `DiemThi`, môn 1 được 8, môn 2 được 6 | `000000000401080206` | `01080206 9000` |
| `Applet4_Cipher`, mã hóa | `00000102` | `0892085605BE8F349F584AF993DF11F8 9000` |

## Lưu ý khi nạp thẻ

- AID của bài 2, 3, 4 trùng với `Bai2`, `Bai3`, `Bai4` của bài 1, nên không cài chung trên một thẻ.
- Bài 4 cài với AID `4449454D5F544849` và tham số `5356303109` (sinh viên `SV01`, 9 môn). `Applet2` và `DiemThi` dùng chung AID này nên mỗi lần chỉ cài một applet.
- Bài 5 phải cài `masterApp` trước. `slaveApp` trả `6F00` ở INS `01` là đúng: tường lửa chặn `masterApp` ghi vào mảng của `slaveApp`.

## Thẻ mô phỏng

Script chạy trên `cref` của Oracle, có hoàn tác giao dịch, tường lửa và EEPROM giữ qua reset. RSA-1024, AES-ECB và APDU dài chạy trên jCardSim vì `cref` không hỗ trợ.
