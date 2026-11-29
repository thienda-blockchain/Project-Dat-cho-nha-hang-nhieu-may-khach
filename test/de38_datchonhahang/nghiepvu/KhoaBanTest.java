package de38_datchonhahang.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import de38_datchonhahang.model.Ban;

// Test CN-14: mỗi bàn đúng một khoá, tạo một lần.
class KhoaBanTest {

    private final KhoaBan khoaBan = new KhoaBan(List.of(new Ban("B01", 4), new Ban("B02", 2)));

    @Test
    void cungBanLuonCungMotKhoa() {
        assertSame(khoaBan.lay("B01"), khoaBan.lay("B01"));
    }

    @Test
    void haiBanKhacNhauCoHaiKhoaKhacNhau() {
        assertNotSame(khoaBan.lay("B01"), khoaBan.lay("B02"));
    }

    @Test
    void banKhongCoTrongCauHinhThiBaoLoiRo() {
        assertThrows(IllegalArgumentException.class, () -> khoaBan.lay("B99"));
        assertThrows(IllegalArgumentException.class, () -> khoaBan.lay(null));
    }

    @Test
    void danhSachBanNullThiBaoLoi() {
        assertThrows(NullPointerException.class, () -> new KhoaBan(null));
    }
}