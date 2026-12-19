# bltzTeams

Plugin team cho máy chủ Minecraft **Spigot/Paper 1.20.1**, chạy trên **Java 17**.

## Tính năng

- Tạo, tham gia, rời, giải tán và đổi tên team.
- Lời mời có thời hạn, cooldown chống spam và lệnh `/team accept`.
- Home team, teleport có đếm ngược và chống task trùng.
- Team chat, chat spy và cooldown.
- Phân quyền thành viên qua GUI.
- Team ender chest dùng chung.
- Liên minh team và yêu cầu liên minh có thời hạn.
- Điểm team, bảng xếp hạng và PlaceholderAPI.
- GUI team, thành viên, đồng minh và e-chest có phân trang/ánh xạ slot.
- Lưu dữ liệu bằng H2 hoặc YAML.
- Tin nhắn tiếng Việt và tiếng Anh.

## Yêu cầu

- Java 17
- Spigot hoặc Paper 1.20.1
- PlaceholderAPI (tùy chọn)

H2 và SignGUI được đóng gói trong JAR khi build bằng Maven Shade.

## Build

```bash
mvn clean verify
```

JAR nằm tại:

```text
target/bltzTeams-1.1.0.jar
```

GitHub Actions cũng build và đính kèm JAR cho mỗi push/PR.

## Cài đặt

1. Copy JAR vào thư mục `plugins` của server.
2. Khởi động server.
3. Cấu hình được tạo tại `plugins/bltzTeams/config.yml`.
4. Tin nhắn được tạo tại `plugins/bltzTeams/messages/`.

## Lệnh

| Lệnh | Mô tả |
| --- | --- |
| `/team create <tên>` | Tạo team |
| `/team join <tên>` | Tham gia team bằng lời mời |
| `/team accept [tên]` | Chấp nhận lời mời, chọn team gần nhất nếu bỏ trống |
| `/team leave` | Rời team |
| `/team invite <người chơi>` | Mời người chơi |
| `/team kick <người chơi>` | Kick thành viên |
| `/team disband` | Giải tán team |
| `/team home` | Về home team |
| `/team sethome` | Đặt home team |
| `/team delhome` | Xóa home team |
| `/team chat [tin nhắn]` | Bật/tắt hoặc gửi team chat |
| `/team info [người chơi]` | Xem thông tin team |
| `/team rename <tên>` | Đổi tên team |
| `/team setdisplayname <tên>` | Đổi tên hiển thị |
| `/team ally` | Mở GUI đồng minh |
| `/team echest` | Mở team ender chest |
| `/team list [trang]` | Danh sách team |
| `/team members <tên>` | Danh sách thành viên |
| `/team points` | Điểm và hạng của team |
| `/team top [1-10]` | Bảng xếp hạng điểm |
| `/teamad reload` | Reload config, ngôn ngữ và database |
| `/teamad points <tên> <số>` | Chỉnh điểm team |
| `/teamad purge confirm` | Xóa toàn bộ team |

Các lệnh admin home/delete/join/leave/chatspy vẫn khả dụng qua `/teamad`.

## Quyền

| Quyền | Mặc định | Mô tả |
| --- | --- | --- |
| `bltzteams.use` | `true` | Dùng lệnh team cơ bản |
| `bltzteams.admin` | `op` | Dùng toàn bộ lệnh admin |

Quyền trong team được quản lý riêng cho echest, home, invite, PvP, teleport, chat, rename, display name, ally và members.

## Cấu hình chính

```yaml
language: vi

database:
  type: h2
  filename: bltzteams_data

team:
  max-members: 45
  invite-expiry-seconds: 300
  ally-request-expiry-seconds: 300
  invite-cooldown-seconds: 5
  chat:
    cooldown-seconds: 2
```

- `database.type: h2`: dữ liệu nằm trong thư mục plugin.
- `database.type: yaml`: dữ liệu nằm tại `teams_data.yml`.
- Lời mời và yêu cầu liên minh mới được giữ trong bộ nhớ và tự hết hạn; restart sẽ xóa chúng.
- Nên sao lưu toàn bộ thư mục `plugins/bltzTeams` trước khi nâng cấp hoặc đổi database.

## PlaceholderAPI

| Placeholder | Giá trị |
| --- | --- |
| `%bltzteams_team%` | Tên team |
| `%bltzteams_team_display%` | Tên hiển thị |
| `%bltzteams_team_owner%` | Chủ team |
| `%bltzteams_team_members%` | Số thành viên |
| `%bltzteams_team_online%` | Số thành viên đang online |
| `%bltzteams_team_points%` | Điểm team |
| `%bltzteams_team_rank%` | Hạng theo điểm |
| `%bltzteams_team_pvp%` | ON/OFF |
| `%bltzteams_team_allies%` | Số đồng minh |
| `%bltzteams_team_home%` | Vị trí home |
| `%bltzteams_in_team%` | true/false |
| `%bltzteams_team_role%` | Vai trò của người chơi |

## Phát triển

```bash
mvn test
mvn clean package
```

Cấu trúc source:

- `commands/`: lệnh người chơi và admin.
- `database/`: H2 và YAML provider.
- `gui/`: inventory GUI.
- `listeners/`: chat, inventory và bảo vệ team.
- `managers/`: cache, lời mời, liên minh, rate limit.
- `models/`: model team.
- `placeholders/`: PlaceholderAPI expansion.

File `bltzTeams-src-fixed3.zip` được giữ lại để tham chiếu bản gốc; source đang phát triển nằm trong `src/`.

## Thay đổi 1.1.0

- Giải nén source thành project Maven chuẩn và thêm CI.
- Sửa quyền admin và action bar trên Spigot.
- Thêm transaction H2, reload/shutdown an toàn và lưu e-chest khi tắt plugin.
- Thêm thời hạn lời mời/liên minh và cooldown.
- Thêm list/members/points/top, admin points và placeholder mới.
- Sửa phân trang GUI, sắp xếp thành viên và slot e-chest.
- Thêm 14 unit test.
