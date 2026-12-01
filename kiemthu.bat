@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

set "OUT=out"
set "JUNIT=lib\junit-platform-console-standalone-1.13.4.jar"
set "LOG=docs\ket-qua-kiem-thu.txt"
set "SRC_LIST=%TEMP%\dat_cho_sources_%RANDOM%_%RANDOM%.txt"

if not exist "docs" mkdir "docs"

if not exist "%JUNIT%" (
    echo HONG: Khong tim thay thu vien JUnit: %JUNIT%
    exit /b 1
)

> "%LOG%" echo === KIEM THU HE THONG DAT CHO NHA HANG ===
>> "%LOG%" echo Thoi gian: %DATE% %TIME%
>> "%LOG%" echo Muc tieu bien dich: Java 17 (--release 17)
>> "%LOG%" echo.
>> "%LOG%" echo === PHIEN BAN MOI TRUONG ===
java -version >> "%LOG%" 2>&1
javac -version >> "%LOG%" 2>&1

echo [1/2] Dang lam sach va bien dich src, test theo Java 17...

if exist "%OUT%" rmdir /s /q "%OUT%"

if exist "%OUT%" (
    echo HONG: Khong the xoa thu muc %OUT%.
    exit /b 1
)

mkdir "%OUT%"

if errorlevel 1 (
    echo HONG: Khong the tao thu muc %OUT%.
    exit /b 1
)

> "%SRC_LIST%" type nul

for /r "src" %%f in (*.java) do (
    set "P=%%f"
    set "P=!P:\=/!"
    >> "%SRC_LIST%" echo "!P!"
)

for /r "test" %%f in (*.java) do (
    set "P=%%f"
    set "P=!P:\=/!"
    >> "%SRC_LIST%" echo "!P!"
)

javac --release 17 -encoding UTF-8 -cp "%JUNIT%" -d "%OUT%" @"%SRC_LIST%" >> "%LOG%" 2>&1

if errorlevel 1 (
    del "%SRC_LIST%" >nul 2>&1
    echo HONG: Loi bien dich. Xem chi tiet tai %LOG%
    exit /b 1
)

del "%SRC_LIST%" >nul 2>&1

echo [2/2] Dang chay bo test 5 lan lien tiep...

for /L %%i in (1,1,5) do (
    echo --- Lan chay thu %%i/5 ---
    >> "%LOG%" echo.
    >> "%LOG%" echo --- Lan chay thu %%i/5 ---

    java -jar "%JUNIT%" execute --class-path "%OUT%" --scan-class-path >> "%LOG%" 2>&1

    if errorlevel 1 (
        echo HONG: Co test that bai o lan chay thu %%i.
        echo Xem chi tiet tai %LOG%
        exit /b 1
    )
)

>> "%LOG%" echo.
>> "%LOG%" echo === KET LUAN ===
>> "%LOG%" echo DAT: Ca 5 lan chay test deu thanh cong.

echo.
echo DAT: Bien dich Java 17 va 5 lan chay test deu thanh cong.
echo Log luu tai %LOG%

exit /b 0c