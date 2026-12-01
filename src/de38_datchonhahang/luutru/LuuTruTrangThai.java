
package de38_datchonhahang.luutru;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import de38_datchonhahang.model.DatCho;

// Phục vụ CN-16: tuần tự hoá, lưu danh sách đặt chỗ ra tệp và nạp lại khi khởi động.
public class LuuTruTrangThai {

    private final Path duongDan;

    // CN-16: khóa bảo vệ thao tác ghi tệp khi nhiều luồng cùng lưu.
    private final ReentrantLock khoaLuu = new ReentrantLock();

    public LuuTruTrangThai(String duongDan) {
        if (duongDan == null || duongDan.isBlank()) {
            throw new IllegalArgumentException(
                    "Đường dẫn tệp không được để trống");
        }

        this.duongDan = Path.of(duongDan);
    }

    public void luu(List<DatCho> danhSach) throws LuuTruException {
        khoaLuu.lock();

        try {
            if (danhSach == null) {
                throw new LuuTruException(
                        "Danh sách đặt chỗ không được null");
            }

            for (DatCho datCho : danhSach) {
                if (datCho == null) {
                    throw new LuuTruException(
                            "Danh sách chứa đặt chỗ null");
                }
            }

            Path tepTam = null;

            try {
                Path thuMuc = duongDan.toAbsolutePath().getParent();

                Files.createDirectories(thuMuc);

                tepTam = Files.createTempFile(
                        thuMuc,
                        "trangthai-",
                        ".tmp");

                try (ObjectOutputStream out = new ObjectOutputStream(
                        Files.newOutputStream(tepTam))) {

                    out.writeObject(new ArrayList<>(danhSach));
                }

                try {
                    Files.move(
                            tepTam,
                            duongDan,
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);

                } catch (AtomicMoveNotSupportedException e) {

                    // Nếu hệ thống không hỗ trợ di chuyển nguyên tử,
                    // sử dụng phương án di chuyển thông thường.
                    Files.move(
                            tepTam,
                            duongDan,
                            StandardCopyOption.REPLACE_EXISTING);
                }

                Files.deleteIfExists(tepTam);
                tepTam = null;

            } catch (IOException | RuntimeException e) {
                throw new LuuTruException(
                        "Không thể lưu trạng thái đặt chỗ: " + e.getMessage(),
                        e);
            } finally {
                if (tepTam != null) {
                    try {
                        Files.deleteIfExists(tepTam);
                    } catch (IOException ignored) {
                        // Không làm mất lỗi chính chỉ vì không xóa được tệp tạm.
                    }
                }
            }
        } finally {
            khoaLuu.unlock();
        }
    }

    public List<DatCho> nap() throws LuuTruException {
        if (!Files.exists(duongDan)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(
                Files.newInputStream(duongDan))) {

            Object duLieu = in.readObject();

            if (!(duLieu instanceof List<?> danhSach)) {
                throw new LuuTruException(
                        "Dữ liệu trong tệp không phải danh sách đặt chỗ");
            }

            List<DatCho> ketQua = new ArrayList<>();

            for (Object phanTu : danhSach) {
                if (!(phanTu instanceof DatCho datCho)) {
                    throw new LuuTruException(
                            "Dữ liệu trong tệp chứa phần tử không hợp lệ");
                }

                ketQua.add(datCho);
            }

            return ketQua;

        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            throw new LuuTruException(
                    "Không thể đọc trạng thái đặt chỗ: " + e.getMessage(),
                    e);
        }
    }
}
