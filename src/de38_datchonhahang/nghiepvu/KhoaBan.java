
package de38_datchonhahang.nghiepvu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

import de38_datchonhahang.model.Ban;

// Phục vụ CN-14: mỗi bàn một ReentrantLock, tạo một lần lúc khởi động.
public class KhoaBan {

    private final Map<String, ReentrantLock> khoa;

    public KhoaBan(List<Ban> tatCaBan) {
        Objects.requireNonNull(tatCaBan, "Danh sách bàn không được null");

        Map<String, ReentrantLock> m = new HashMap<>();

        for (Ban ban : tatCaBan) {
            Objects.requireNonNull(ban, "Danh sách bàn không được chứa null");

            if (m.putIfAbsent(ban.ma(), new ReentrantLock()) != null) {
                throw new IllegalArgumentException(
                        "Mã bàn bị trùng: " + ban.ma());
            }
        }

        this.khoa = Map.copyOf(m);
    }

    public ReentrantLock lay(String maBan) {
        ReentrantLock khoaCuaBan = maBan == null ? null : khoa.get(maBan);

        if (khoaCuaBan == null) {
            throw new IllegalArgumentException(
                    "Không có khoá cho bàn: " + maBan);
        }

        return khoaCuaBan;
    }
}
