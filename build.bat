@echo off
setlocal
cd /d "%~dp0"

echo === Membersihkan build lama ===
if exist out rmdir /s /q out
if exist dist rmdir /s /q dist
mkdir out
mkdir dist

echo === Kompilasi (semua kelas yang dipakai App) ===
javac -encoding UTF-8 -cp "lib/*" -sourcepath src -d out src\App.java
if errorlevel 1 (
  echo Kompilasi GAGAL. Periksa pesan error di atas.
  exit /b 1
)

echo === Membuat JAR ===
jar --create --file dist\PeminjamanInventarisOSIS.jar --main-class App -C out .

echo === Menyalin pendukung (lib, reports, db.properties) ===
xcopy /e /i /y lib dist\lib >nul
xcopy /e /i /y reports dist\reports >nul
copy /y db.properties dist\db.properties >nul

(
echo @echo off
echo cd /d "%%~dp0"
echo start "" javaw -cp "PeminjamanInventarisOSIS.jar;lib/*" App
) > dist\jalankan.bat

echo.
echo Selesai. Folder "dist" siap dipindahkan ke komputer lain.
echo Jalankan aplikasi dengan menekan dua kali dist\jalankan.bat
