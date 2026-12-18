@echo off

cd /d "%~dp0"

"C:\Program Files (x86)\Java\jdk1.5.0_22\bin\jar.exe" cfm 9xCraftLauncher.jar manifest.txt NineXCraftLauncher*.class LogWindow*.class DarkMode*.class LauncherResources*.class LocalResourceServer*.class ModSupport*.class SkinWindow*.class ZoomSupport*.class AppletRunner*.class MicrosoftAuth*.class MiniJson*.class ModernLaunchEngine*.class ModernLaunchHelper*.class DiscordRichPresence*.class LauncherTextureWindow*.class ClassiCubeAuth*.class AssetLoader*.class *.pak
pause