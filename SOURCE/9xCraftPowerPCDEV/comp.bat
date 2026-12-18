@echo off

cd /d "%~dp0"

"C:\Program Files (x86)\Java\jdk1.5.0_22\bin\javac.exe" -source 1.5 -target 1.5 NineXCraftLauncher.java LogWindow.java AppletRunner.java AssetLoader.java
pause