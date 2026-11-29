@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

if not exist "out" mkdir "out"
if not exist "docs" mkdir "docs"

set "LOG=docs\ket-qua-kiem-thu.txt"
> "%LOG%" echo === KIEM THU HE THONG DAT CHO NHA HANG ===
>> "%LOG%" echo Thoi gian: %DATE% %TIME%

set "SRC_LIST=%TEMP%\dat_cho_sources.txt"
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

echo [1/2] Dang bien dich src va test...
javac -encoding UTF-8 -cp "lib/junit-platform-console-standalone-1.13.4.jar" -d "out" @"%SRC_LIST%" >> "%LOG%" 2>&1
if errorlevel 1 (
    echo HONG: Loi bien dich. Xem chi tiet tai %LOG%
    exit /b 1
)

echo [2/2] Dang chay bo test 5 lan lien tiep...
for /L %%i in (1,1,5) do (
    echo --- Lan chay thu %%i/5 ---
    >> "%LOG%" echo.
    >> "%LOG%" echo --- Lan chay thu %%i/5 ---
    java -jar "lib/junit-platform-console-standalone-1.13.4.jar" --class-path "out" --scan-class-path >> "%LOG%" 2>&1
    if errorlevel 1 (
        echo HONG: Co test that bai o lan chay thu %%i. Xem chi tiet tai %LOG%
        exit /b 1
    )
)

echo DAT: Toan bo 5 lan chay test deu thanh cong. Log luu tai %LOG%
exit /b 0