package de38_datchonhahang.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import de38_datchonhahang.model.Ban;
import de38_datchonhahang.model.KhungGio;
import de38_datchonhahang.nghiepvu.DatChoService;
import de38_datchonhahang.nghiepvu.KhoTrangThai;
import de38_datchonhahang.nghiepvu.KhoaBan;

// Test CN-10 (bổ sung): các lệnh XEM, DAT, HUY chạy xuyên qua BoXuLyLenh tới DatChoService thật.
class BoXuLyLenhThanhCongTest {

    // Ba bàn (B01 chứa 2, B02 chứa 4, B03 chứa 6), hai khung giờ 18 và 19.
    private BoXuLyLenh taoBoXuLy() {
        List<Ban> ban = List.of(new Ban("B01", 2), new Ban("B02", 4), new Ban("B03", 6));
        KhoTrangThai kho = new KhoTrangThai(ban, List.of(new KhungGio(18), new KhungGio(19)));
        return new BoXuLyLenh(new DatChoService(kho, new KhoaBan(ban), null));
    }

    private static void assertLoi(List<String> r, String maLoi) {
        assertEquals(2, r.size(), r.toString());
        assertTrue(r.get(0).startsWith("LOI " + maLoi + " "), r.get(0));
        assertEquals("END", r.get(1));
    }

    @Test
    void datThanhCongTraMaDatVaEnd() {
        assertEquals(List.of("OK DAT DC01", "END"), taoBoXuLy().xuLy("DAT B01 18 2 Nguyen An"));
    }

    @Test
    void lenhVietThuongVaThuaKhoangTrangVanChay() {
        assertEquals(List.of("OK DAT DC01", "END"), taoBoXuLy().xuLy("  dat   B02  18  3   Binh  "));
    }

    @Test
    void tenKhachNhieuTuDuocGiuNguyenVaHuyDungTen() {
        BoXuLyLenh b = taoBoXuLy();
        assertEquals(List.of("OK DAT DC01", "END"), b.xuLy("DAT B01 18 2 Nguyen Van An"));
        assertLoi(b.xuLy("HUY DC01 Nguyen Van"), "SAI_THAM_SO");
        assertEquals(List.of("OK HUY DC01", "END"), b.xuLy("HUY DC01 Nguyen Van An"));
    }

    @Test
    void datTrungBanCungGioBiTuChoiNhungKhacGioThiDuoc() {
        BoXuLyLenh b = taoBoXuLy();
        assertEquals(List.of("OK DAT DC01", "END"), b.xuLy("DAT B01 18 2 An"));
        assertLoi(b.xuLy("DAT B01 18 2 Binh"), "BAN_BAN");
        assertEquals(List.of("OK DAT DC02", "END"), b.xuLy("DAT B01 19 2 Binh"));
    }

    @Test
    void datBanLaGioLaHoacQuaSucChua() {
        BoXuLyLenh b = taoBoXuLy();
        assertLoi(b.xuLy("DAT B99 18 2 An"), "BAN_KHONG_TON_TAI");
        assertLoi(b.xuLy("DAT B01 7 2 An"), "GIO_KHONG_TON_TAI");
        assertLoi(b.xuLy("DAT B01 18 3 An"), "QUA_SUC_CHUA");
    }

    @Test
    void huyHaiLanLanSauBaoDatKhongTonTai() {
        BoXuLyLenh b = taoBoXuLy();
        b.xuLy("DAT B01 18 2 An");
        assertEquals(List.of("OK HUY DC01", "END"), b.xuLy("HUY DC01 An"));
        assertLoi(b.xuLy("HUY DC01 An"), "DAT_KHONG_TON_TAI");
    }

    @Test
    void huyXongThiBanDuocDatLai() {
        BoXuLyLenh b = taoBoXuLy();
        b.xuLy("DAT B01 18 2 An");
        b.xuLy("HUY DC01 An");
        assertEquals(List.of("OK DAT DC02", "END"), b.xuLy("DAT B01 18 2 Binh"));
    }

    @Test
    void xemMotGioThayBanDaDatVaTyLeLapDay() {
        BoXuLyLenh b = taoBoXuLy();
        b.xuLy("DAT B01 18 2 An");
        List<String> r = b.xuLy("XEM 18");
        assertEquals("OK XEM", r.get(0));
        assertEquals("END", r.get(r.size() - 1));
        assertTrue(r.contains("Khung giờ: 18:00"), r.toString());
        assertTrue(r.contains("Bàn B01 | Sức chứa: 2 | DA_DAT"), r.toString());
        assertTrue(r.contains("Bàn B02 | Sức chứa: 4 | TRONG"), r.toString());
        assertTrue(r.contains("Tỷ lệ lấp đầy: 33.33%"), r.toString());
    }

    @Test
    void xemKhongThamSoLietKeTatCaKhungGioVaTyLeCaNgay() {
        BoXuLyLenh b = taoBoXuLy();
        b.xuLy("DAT B01 18 2 An");
        List<String> r = b.xuLy("XEM");
        assertEquals("OK XEM", r.get(0));
        assertEquals("END", r.get(r.size() - 1));
        assertTrue(r.contains("Khung giờ: 18:00"), r.toString());
        assertTrue(r.contains("Khung giờ: 19:00"), r.toString());
        assertTrue(r.contains("Tỷ lệ lấp đầy cả ngày: 16.67%"), r.toString());
    }

    @Test
    void xemGioKhongTonTaiBaoLoi() {
        assertLoi(taoBoXuLy().xuLy("XEM 5"), "GIO_KHONG_TON_TAI");
    }
}