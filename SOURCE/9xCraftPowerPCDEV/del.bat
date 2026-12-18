@echo off

cd /d "%~dp0"

del /f /q 9xCraftLauncher.jar

del /f /q NineXCraftLauncher*.class

del /f /q LogWindow*.class

del /f /q AppletRunner*.class

del /f /q DarkMode*.class

del /f /q LauncherResources*.class

del /f /q LocalResourceServer*.class

del /f /q ModSupport*.class

del /f /q SkinWindow*.class

del /f /q ZoomSupport*.class

del /f /q LauncherTextureWindow*.class
del /f /q ClassiCubeAuth*.class
del /f /q ClassiCubeJson*.class

del /f /q AssetLoader*.class
pause