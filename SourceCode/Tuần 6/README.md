# Tuần 6 — REST API (Retrofit), Runtime Permissions & Coroutines Concurrency

## Cấu trúc thư mục `SourceCode/Tuần 6/`

### 1. `Bài 1 - UTH SmartTasks API`
Phát triển ứng dụng **UTH SmartTasks** kết nối trực tiếp REST API thực tế:
- **Endpoint**: `https://share.tryapps.store/mock/teach/tasks`
- **Header xác thực**: `Authorization: Bearer TuanTruong-uth-student`
- **Các luồng màn hình & API**:
  1. **Flow Trang chủ (`GET /mock/teach/tasks`)**: Thống kê tiến độ hôm nay (`2/4 việc · 50%`), thẻ nhóm `Học tập` & `Cuộc sống`, danh sách việc hôm nay, đo thời gian phản hồi API (ms).
  2. **Flow Danh sách (`GET /mock/teach/tasks`, `POST /mock/teach/tasks`)**: Tìm kiếm theo từ khóa, lọc `Tất cả / Học tập / Cuộc sống`, chia nhóm `CẦN LÀM` (kèm nhãn `Gấp` cho việc `high`) và `ĐÃ XONG`, nút `+` tạo công việc mới.
  3. **Flow Chi tiết (`GET / PATCH / DELETE /mock/teach/tasks/{id}`)**: Xem hạn chót, nhắc nhở, ghi chú, tiến độ `Việc nhỏ` (`subtasks`), thêm/xóa/tick việc nhỏ, sửa nội dung, đánh dấu hoàn thành (`PATCH`) và xóa công việc (`DELETE`).

### 2. `Nâng cao 1 - Xử lý quyền` (Runtime Permissions)
- Sử dụng `ActivityResultContracts.RequestMultiplePermissions()` và `RequestPermission()` xin 3 quyền thực tế từ hệ điều hành:
  1. **Location** (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)
  2. **Notification** (`POST_NOTIFICATIONS` trên Android 13+)
  3. **Camera** (`CAMERA`)
- Hỗ trợ `Allow / Turn on`, `Skip for now`, màn hình kiểm tra trạng thái cấp quyền trực tiếp và mở `App Settings` hệ thống.

### 3. `Nâng cao 2 - Crypto Retrofit Coroutines` (Concurrency | Asynchronous)
- **Asynchronous (Bất đồng bộ)**: Chuyển các tác vụ mạng HTTP sang `Dispatchers.IO` bằng `suspend fun` của **Retrofit**, giữ `Main UI Thread` luôn mượt 60fps.
- **Concurrency (Đồng thời / Song song)**: Sử dụng `supervisorScope` + `async` + `awaitAll()` bắn đồng thời nhiều request lấy tỷ giá `ETH`, `BTC`, `LTC`, `XMR` và tin tức `Breaking News` cùng lúc, hiển thị trực tiếp thời gian chạy song song so với tuần tự.

#### Các Real-Time Crypto API cung cấp Open Price & Live News (HTTP GET không cần API Key)
| API Provider | Sample HTTP GET Endpoint | Dữ liệu trả về nổi bật |
| :--- | :--- | :--- |
| **Binance 24hr Ticker** | `https://api.binance.com/api/v3/ticker/24hr?symbol=BTCUSDT` | `openPrice`, `lastPrice`, `priceChangePercent`, `highPrice`, `lowPrice`, `bidPrice`, `askPrice` |
| **CoinGecko Markets** | `https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&ids=bitcoin,ethereum,litecoin,monero` | `current_price`, `price_change_24h`, `price_change_percentage_24h`, `high_24h`, `low_24h` |
| **CryptoCompare Price & News** | `https://min-api.cryptocompare.com/data/v2/news/?lang=EN` | Tin tức thị trường trực tiếp (`Breaking News`) + `OPEN24HOUR`, `PRICE` |
| **Kraken Public Ticker** | `https://api.kraken.com/0/public/Ticker?pair=XXBTZUSD,XETHZUSD` | `o` (Today's Open Price), `c` (Last Trade), `a` (Ask), `b` (Bid) |
