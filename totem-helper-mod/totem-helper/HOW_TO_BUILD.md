# Totem Helper — Build & Install Guide

## Requirements
- Java 21 (comes with Minecraft launcher)
- Fabric Loader installed for 1.21.1
- Fabric API in your mods folder

---

## Easy Build (Windows / Mac / Linux)

### Step 1 — Get Gradle (one-time setup)
Download the Gradle binary from https://gradle.org/releases/ → pick **gradle-8.8-bin.zip**  
Extract it anywhere, e.g. `C:\gradle-8.8\`

### Step 2 — Build the mod
Open a terminal in this folder and run:

**Windows:**
```
C:\gradle-8.8\bin\gradle.bat build
```

**Mac/Linux:**
```
/path/to/gradle-8.8/bin/gradle build
```

Or if you have Gradle on your PATH just:
```
gradle build
```

### Step 3 — Install
Copy `build/libs/totem-helper-1.0.0.jar` into your `.minecraft/mods/` folder.

---

## What this mod does (singleplayer only)

| Situation when you open inventory | Action |
|---|---|
| No totem in offhand | Moves totem from inventory/hotbar → offhand |
| Totem in offhand + totem in hotbar | Selects that hotbar slot (no replacement) |
| Totem in offhand, none in hotbar | Does nothing |

All logic runs client-side only. No server interaction.
