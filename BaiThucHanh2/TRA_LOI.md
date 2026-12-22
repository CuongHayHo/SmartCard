# Trả lời câu hỏi bài tập thực hành số 2

## Bài 1: xác thực mã PIN

**1. Biến `wrongTryCounter` nên là loại đối tượng nào? Tại sao?**

Nên lưu trong bộ nhớ liên tục (EEPROM). Trong bài, `wrongTryCounter` là một trường kiểu `byte` của applet. Applet được tạo bằng `new` nên bản thân nó là đối tượng tồn tại liên tục, và các trường của nó cũng nằm trong EEPROM.

Số lần nhập sai phải được nhớ qua nhiều phiên làm việc. Nếu để trong mảng tạm thời, người dò PIN chỉ cần rút thẻ rồi cắm lại là biến về 0 và được thử tiếp từ đầu.

**2. Giả sử thẻ bị reset giữa chừng, biến có mất không? Tại sao?**

Không mất. Reset chỉ xóa các mảng tạm thời (`CLEAR_ON_RESET`, `CLEAR_ON_DESELECT`), còn dữ liệu trong EEPROM giữ nguyên.

Nếu mất điện đúng lúc đang ghi, biến cũng không nhận giá trị rác. Cập nhật một trường đơn của đối tượng liên tục là thao tác nguyên tử, nên biến giữ giá trị cũ hoặc nhận trọn giá trị mới.

Kiểm tra: `scripts/test_xacthucpin.scr` nhập sai 2 lần, reset thẻ, đọc lại vẫn là 2.

## Bài 2: nhập thông tin sinh viên

**Biến lưu bộ đệm `byte[] tempBuffer` nên là loại đối tượng nào?**

Nên là mảng tạm thời loại `CLEAR_ON_DESELECT`, tạo một lần trong hàm tạo bằng `JCSystem.makeTransientByteArray`.

- Dữ liệu chỉ cần từ lúc nhập đến lúc in, không cần giữ khi mất điện.
- Ghi vào RAM nhanh hơn và không làm mòn EEPROM.
- Khi applet khác được chọn hoặc thẻ bị reset, JCRE tự xóa nội dung nên thông tin sinh viên không còn sót lại trên thẻ.

"Giải phóng bộ đệm" sau khi in là xóa nội dung mảng về 0 bằng `Util.arrayFillNonAtomic`. Vùng RAM vẫn thuộc về applet để dùng cho lần nhập sau, không tạo lại mảng trong `process()`.
