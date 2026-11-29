#!/bin/bash
cd "$(dirname "$0")"
"/usr/lib/jvm/java-8-openjdk/bin/jar" cfm 9xCraftLauncher.jar manifest.txt NineXCraftLauncher*.class LogWindow*.class DarkMode*.class LauncherResources*.class LocalResourceServer*.class ModSupport*.class SkinWindow*.class ZoomSupport*class AppletRunner*.class MicrosoftAuth*.class MiniJson*.class ModernLaunchEngine*.class ModernLaunchHelper*.class DiscordRichPresence*.class LauncherTextureWindow*.class  *.png *.jpg *.mid *.wav
