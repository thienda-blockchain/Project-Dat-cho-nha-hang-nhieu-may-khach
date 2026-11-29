package de38_datchonhahang.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import de38_datchonhahang.model.Ban;
import de38_datchonhahang.model.DatCho;
import de38_datchonhahang.model.KetQua;
import de38_datchonhahang.model.KhungGio;
import de38_datchonhahang.model.MaLoi;

// Test CN-15: nhiều luồng cùng gọi DatChoService; bất biến phải đúng sau mọi vòng lặp.
@Timeout(120)
class DatChoDongThoiTest {

    private static final int SO_LUONG = 32;
    private static final int SO_VONG = 200;
    private static final KhungGio GIO = new KhungGio(18);

    private static KhoTrangThai taoKho(int soBan) {
        List<Ban> ban = new ArrayList<>();
        for (int i = 1; i <= soBan; i++) {
            ban.add(new Ban(String.format("B%02d", i), 4));
        }
        return new KhoTrangThai(ban, List.of(GIO, new KhungGio(19)));
    }

    private static DatChoService taoService(KhoTrangThai kho) {
        return new DatChoService(kho, new KhoaBan(kho.tatCaBan()), null);
    }

    // Cho mọi luồng đứng ở vạch xuất phát rồi thả cùng lúc; ném lại lỗi của bất kỳ luồng nào.
    private static <T> List<T> chayCungLuc(int soLuong, java.util.function.IntFunction<T> viec) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(soLuong);
        try {
            CountDownLatch sanSang = new CountDownLatch(soLuong);
            CountDownLatch xuatPhat = new CountDownLatch(1);
            List<Future<T>> ketQua = new ArrayList<>();
            for (int i = 0; i < soLuong; i++) {
                int id = i;
                ketQua.add(pool.submit(() -> {
                    sanSang.countDown();
                    xuatPhat.await();
                    return viec.apply(id);
                }));
            }
            sanSang.await();
            xuatPhat.countDown();
            List<T> ra = new ArrayList<>();
            for (Future<T> f : ketQua) {
                ra.add(f.get(30, TimeUnit.SECONDS)); // luồng nào ném ngoại lệ thì test đỏ ở đây
            }
            return ra;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void haiMuoiKhachCungDatMotBanCungGioChiMotNguoiDuoc() throws Exception {
        for (int vong = 0; vong < SO_VONG; vong++) {
            KhoTrangThai kho = taoKho(1);
            DatChoService service = taoService(kho);

            List<KetQua<DatCho>> kq = chayCungLuc(SO_LUONG, id -> service.dat("B01", GIO, 2, "khach" + id));

            long thanhCong = kq.stream().filter(k -> k instanceof KetQua.ThanhCong).count();
            assertEquals(1, thanhCong, "vòng " + vong + ": đúng một người được đặt");
            kq.stream().filter(k -> k instanceof KetQua.ThatBai).forEach(k -> assertEquals(
                    MaLoi.BAN_BAN, ((KetQua.ThatBai<DatCho>) k).maLoi(), "người thua phải nhận BAN_BAN"));
            assertEquals(1, kho.banBan(GIO).size(), "vòng " + vong);
            assertEquals(1, kho.chupDatCho().size(), "vòng " + vong);
        }
    }

    @Test
    void khachDatCacBanKhacNhauCungGioDeuDuocVaKhongMatDuLieu() throws Exception {
        for (int vong = 0; vong < SO_VONG; vong++) {
            KhoTrangThai kho = taoKho(SO_LUONG);
            DatChoService service = taoService(kho);

            List<KetQua<DatCho>> kq = chayCungLuc(SO_LUONG,
                    id -> service.dat(String.format("B%02d", id + 1), GIO, 2, "khach" + id));

            assertEquals(SO_LUONG, kq.stream().filter(k -> k instanceof KetQua.ThanhCong).count(), "vòng " + vong);
            assertEquals(SO_LUONG, kho.banBan(GIO).size(), "vòng " + vong + ": không được mất bàn nào");
            assertEquals(SO_LUONG, kho.chupDatCho().size(), "vòng " + vong);
            assertEquals(SO_LUONG, kq.stream()
                    .map(k -> ((KetQua.ThanhCong<DatCho>) k).giaTri().maDat()).distinct().count(),
                    "mã đặt không được trùng");
        }
    }

    @Test
    void haiMuoiKhachCungHuyMotMaDatChiMotNguoiDuoc() throws Exception {
        for (int vong = 0; vong < SO_VONG; vong++) {
            KhoTrangThai kho = taoKho(1);
            DatChoService service = taoService(kho);
            DatCho dat = ((KetQua.ThanhCong<DatCho>) service.dat("B01", GIO, 2, "An")).giaTri();

            List<KetQua<DatCho>> kq = chayCungLuc(SO_LUONG, id -> service.huy(dat.maDat(), "An"));

            assertEquals(1, kq.stream().filter(k -> k instanceof KetQua.ThanhCong).count(), "vòng " + vong);
            kq.stream().filter(k -> k instanceof KetQua.ThatBai).forEach(k -> assertEquals(
                    MaLoi.DAT_KHONG_TON_TAI, ((KetQua.ThatBai<DatCho>) k).maLoi()));
            assertTrue(kho.banBan(GIO).isEmpty(), "bàn phải được trả");
            assertTrue(kho.chupDatCho().isEmpty());
        }
    }

    @Test
    void datVaHuyXenKeNhieuLuongRoiKhoSachVaXemKhongNemLoi() throws Exception {
        KhoTrangThai kho = taoKho(4);
        DatChoService service = taoService(kho);

        chayCungLuc(SO_LUONG, id -> {
            for (int i = 0; i < 300; i++) {
                String ban = String.format("B%02d", (id + i) % 4 + 1);
                KhungGio gio = (i % 2 == 0) ? GIO : new KhungGio(19);
                if (service.dat(ban, gio, 2, "khach" + id) instanceof KetQua.ThanhCong<DatCho> tc) {
                    // chỉ chính luồng này biết mã vừa đặt nên huỷ luôn phải thành công
                    assertTrue(service.huy(tc.giaTri().maDat(), "khach" + id) instanceof KetQua.ThanhCong);
                }
                service.xemTatCa(); // đọc trong lúc người khác ghi: không được ném ConcurrentModificationException
            }
            return null;
        });

        assertTrue(kho.chupDatCho().isEmpty(), "mọi lượt đặt đã được huỷ nên kho phải rỗng");
        assertTrue(kho.banBan(GIO).isEmpty());
        assertTrue(kho.banBan(new KhungGio(19)).isEmpty());
    }
}