
package de38_datchonhahang.model;

import de38_datchonhahang.luutru.LuuTruException;
import de38_datchonhahang.luutru.LuuTruTrangThai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class LuuTruTrangThaiTest {

    @TempDir
    Path thuMucTam;

    private DatCho taoDatCho(String maDat, String tenKhach) {
        return new DatCho(
                maDat,
                tenKhach,
                new Ban("B01", 4),
                new KhungGio(18),
                3
        );
    }

    private Path taoDuongDan(String tenTep) {
        return thuMucTam.resolve(tenTep);
    }

    @Test
    void luuVaNapLaiDanhSachDatCho() throws LuuTruException {
        Path duongDan = taoDuongDan("trangthai.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> banDau = List.of(
                taoDatCho("DC01", "Nguyen Van A"),
                taoDatCho("DC02", "Tran Thi B")
        );

        luuTru.luu(banDau);

        List<DatCho> ketQua = luuTru.nap();

        assertEquals(banDau, ketQua);
    }

    @Test
    void napKhiTepChuaTonTaiThiTraVeDanhSachRong()
            throws LuuTruException {
        Path duongDan = taoDuongDan("chua_co.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> ketQua = luuTru.nap();

        assertNotNull(ketQua);
        assertTrue(ketQua.isEmpty());
    }

    @Test
    void luuDanhSachRong() throws LuuTruException {
        Path duongDan = taoDuongDan("rong.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        luuTru.luu(List.of());

        assertTrue(luuTru.nap().isEmpty());
    }

    @Test
    void luuMoiGhiDeDuLieuCu() throws LuuTruException {
        Path duongDan = taoDuongDan("ghi_de.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> duLieuCu = List.of(
                taoDatCho("DC01", "Nguyen Van A")
        );

        List<DatCho> duLieuMoi = List.of(
                taoDatCho("DC02", "Tran Thi B"),
                taoDatCho("DC03", "Le Van C")
        );

        luuTru.luu(duLieuCu);
        luuTru.luu(duLieuMoi);

        assertEquals(duLieuMoi, luuTru.nap());
    }

    @Test
    void constructorTuChoiDuongDanNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LuuTruTrangThai(null)
        );
    }

    @Test
    void constructorTuChoiDuongDanRong() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LuuTruTrangThai("")
        );
    }

    @Test
    void constructorTuChoiDuongDanChiCoKhoangTrang() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LuuTruTrangThai("   ")
        );
    }

    @Test
    void luuTuChoiDanhSachNull() throws LuuTruException {
        Path duongDan = taoDuongDan("null.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        assertThrows(
                LuuTruException.class,
                () -> luuTru.luu(null)
        );
    }

    @Test
    void luuTuChoiPhanTuNull() throws LuuTruException {
        Path duongDan = taoDuongDan("phan_tu_null.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> danhSach = new java.util.ArrayList<>();
        danhSach.add(taoDatCho("DC01", "Nguyen Van A"));
        danhSach.add(null);

        assertThrows(
                LuuTruException.class,
                () -> luuTru.luu(danhSach)
        );
    }

    @Test
    void napTepBiHongThiNemLuuTruException()
            throws IOException {
        Path duongDan = taoDuongDan("hong.dat");

        Files.write(
                duongDan,
                new byte[]{1, 2, 3, 4, 5}
        );

        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        assertThrows(
                LuuTruException.class,
                luuTru::nap
        );
    }

    @Test
    void napDuLieuKhongPhaiDanhSachThiNemLuuTruException()
            throws IOException {
        Path duongDan = taoDuongDan("sai_kieu.dat");

        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(duongDan))) {
            out.writeObject("Day khong phai danh sach DatCho");
        }

        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        assertThrows(
                LuuTruException.class,
                luuTru::nap
        );
    }

    @Test
    void napDanhSachChuaPhanTuSaiKieuThiNemLuuTruException()
            throws IOException {
        Path duongDan = taoDuongDan("sai_phan_tu.dat");

        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(duongDan))) {
            out.writeObject(List.of("Khong phai DatCho"));
        }

        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        assertThrows(
                LuuTruException.class,
                luuTru::nap
        );
    }

    @Test
    void duLieuCuVanConSauKhiLuuDanhSachKhongHopLe()
            throws LuuTruException {
        Path duongDan = taoDuongDan("bao_ve_du_lieu.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> duLieuCu = List.of(
                taoDatCho("DC01", "Nguyen Van A")
        );

        luuTru.luu(duLieuCu);

        List<DatCho> khongHopLe = new java.util.ArrayList<>();
        khongHopLe.add(null);

        assertThrows(
                LuuTruException.class,
                () -> luuTru.luu(khongHopLe)
        );

        assertEquals(duLieuCu, luuTru.nap());
    }

    @Test
    void luuThanhCongTaoRaTepDuLieu() throws LuuTruException {
        Path duongDan = taoDuongDan("kiem_tra_ton_tai.dat");
        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        luuTru.luu(List.of(
                taoDatCho("DC01", "Nguyen Van A")
        ));

        assertTrue(Files.exists(duongDan));
    }

    @Test
    void haiLuongCungLuuThiTepCuoiCungVanHopLe() throws Exception {
        Path duongDan = taoDuongDan("dong_thoi.dat");

        LuuTruTrangThai luuTru = new LuuTruTrangThai(
                duongDan.toString()
        );

        List<DatCho> danhSachA = List.of(
                taoDatCho("DC01", "Nguyen Van A")
        );

        List<DatCho> danhSachB = List.of(
                taoDatCho("DC02", "Tran Thi B"),
                taoDatCho("DC03", "Le Van C")
        );

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch batDau = new CountDownLatch(1);

        try {
            Future<?> luongA = pool.submit(() -> {
                batDau.await();

                for (int i = 0; i < 50; i++) {
                    luuTru.luu(danhSachA);
                }

                return null;
            });

            Future<?> luongB = pool.submit(() -> {
                batDau.await();

                for (int i = 0; i < 50; i++) {
                    luuTru.luu(danhSachB);
                }

                return null;
            });

            batDau.countDown();

            luongA.get();
            luongB.get();

            List<DatCho> ketQua = luuTru.nap();

            assertTrue(
                    ketQua.equals(danhSachA)
                    || ketQua.equals(danhSachB)
            );

        } finally {
            pool.shutdownNow();
        }
    }
}
