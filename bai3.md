Phân tích lỗi sai & Hiện tượng:

Lỗi sai cốt lõi nằm ở cách cấu hình các tham số phân mảnh trong TokenTextSplitter(100, 0, 1, 1000, true):

Chunk Size quá nhỏ (chunkSize = 100 tokens): Kích thước 100 tokens (chỉ tương đương khoảng 60–80 từ tiếng Việt) là quá ngắn để chứa trọn vẹn một điều khoản hoặc quy trình bảo hành phức tạp. Một câu điều kiện đầy đủ như "Nếu thiết bị bị sọc màn hình trong vòng 7 ngày kể từ ngày mua, khách hàng được đổi mới 1-1; từ ngày thứ 8 trở đi áp dụng chính sách sửa chữa thay thế linh kiện" sẽ bị xé lẻ thành nhiều mảnh nhỏ.

Không có độ gối đầu (minChunkSizeChars / chunkOverlap = 0): Do tham số overlap bằng 0, tại ranh giới cắt giữa hai chunk (Chunk Boundary), ngữ cảnh bị đứt gãy hoàn toàn.

Hiện tượng xảy ra tại ranh giới cắt:

Chunk 1: "...Nếu thiết bị bị sọc màn hình sau 7 ngày mua thì"

Chunk 2: "được hỗ trợ sửa chữa miễn phí tại trung tâm bảo hành..."

Khi người dùng hỏi câu hỏi trên, câu truy vấn tìm kiếm vector (Cosine Similarity) không thể thu về một chunk nào chứa đầy đủ cả điều kiện (sọc màn hình, thời gian) và hành động (đổi mới hay sửa chữa). Kết quả retrieval bị đứt đoạn ngữ nghĩa, khiến LLM nhận ngữ cảnh thiếu hụt và báo "Tài liệu không đề cập đến thông tin này".

Giải pháp cấu hình Chunking tối ưu:

Tăng Chunk Size (chunkSize = 500 - 800 tokens): Độ dài này đủ để bao hàm trọn vẹn một mục, một bảng điều kiện hoặc một đoạn văn bản hướng dẫn nghiệp vụ bảo hành hoàn chỉnh mà không vượt quá cửa sổ ngữ cảnh.

Thêm Chunk Overlap (chunkOverlap = 100 - 150 tokens): Đảm bảo khoảng 15-20% nội dung của chunk trước được lặp lại ở đầu chunk sau. Việc này giúp giữ liền mạch thông tin tại các ranh giới cắt, bảo toàn trọn vẹn mối quan hệ giữa điều kiện và giải pháp.

Chuyển sang cấu trúc phân mảnh theo định dạng (Paragraph/Structure-aware Chunking): Vì tài liệu nguồn là Markdown, sử dụng TokenTextSplitter thuần túy dựa theo số lượng token sẽ cắt ngang giữa câu hoặc làm hỏng cú pháp Markdown (bảng, danh sách gạch đầu dòng). Giải pháp tối ưu là sử dụng splitter nhận biết cấu trúc Markdown hoặc cấu hình TokenTextSplitter với kích thước phù hợp hơn.