# Bảo mật

- **Mật khẩu**: BCrypt (cost 12); 8–72 ký tự gồm chữ hoa, chữ thường và số.
- **Phiên**: JWT HS256 ngắn hạn; refresh token xoay vòng, chỉ lưu mã băm SHA-256. Đổi hoặc đặt lại mật khẩu sẽ thu hồi mọi refresh token.
- **CSRF**: request mang cookie refresh phải gửi kèm `X-Client: web`, header mà trang khác nguồn không thể thêm nếu không qua CORS preflight; cookie cũng là `SameSite=Strict`.
- **Lưu token**: web giữ access token trong bộ nhớ và refresh token trong cookie HttpOnly; Android mã hóa bằng khóa Keystore; iOS dùng Keychain.
- **Đặt lại mật khẩu**: mã 6 số, được băm, sống 10 phút, tối đa 5 lần thử, cách 60 giây giữa hai email; sau đó cấp reset token dùng một lần. Phản hồi giống nhau dù tài khoản có tồn tại hay không.
- **Giới hạn tần suất**: 20 yêu cầu mỗi phút cho mỗi IP và mỗi endpoint đăng nhập/đặt lại.
- **Liên kết tài khoản Google**: email không được xác minh khi đăng ký, nên lần đăng nhập Google (hoặc đặt lại mật khẩu) đầu tiên là bằng chứng sở hữu. Mật khẩu đặt trước đó sẽ bị Google xóa và các phiên của nó bị kết thúc.
- **Phân quyền**: mọi truy vấn gắn với người đang đăng nhập; id của người khác trả về 404.
- **Trình duyệt**: Content-Security-Policy chặt chẽ và các header liên quan từ nginx.
- **Chuỗi cung ứng**: Dependabot, CodeQL, quét image bằng Trivy, SBOM và provenance khi phát hành.

## Đã sửa so với phiên bản cũ
Endpoint `change-password` cũ nhận email và mật khẩu mới **không hề xác minh**, nên ai cũng chiếm được bất kỳ tài khoản nào. Luồng mới bắt buộc mã gửi qua email. Nếu bản cũ từng được người khác truy cập, hãy coi các mật khẩu đó đã lộ. Mật khẩu cơ sở dữ liệu cũ đã nằm trong Git; đừng dùng lại.

## Giới hạn đã biết
- Giới hạn tần suất lưu trong bộ nhớ, tính theo từng instance API.
- Access token còn hiệu lực tối đa 15 phút sau khi đăng xuất hoặc đổi mật khẩu.
- Trang đăng ký cho biết email đã được dùng hay chưa.
