# Charging Control QuickTile

A stealth Android QuickTile app for controlling LineageOS/CrDroid charging features directly from the Quick Settings panel.

## Features

🔋 **Quick Settings Tile**
- Toggle charging control on/off with a single tap
- Displays current charging mode (Auto/Time/Limit)
- Shows enabled/disabled status

⚡ **LineageOS Integration**
- Enable/Disable charging control via `service call lineagehealth 3`
- Set charging modes via `service call lineagehealth 5`
- Real-time status reading via `dumpsys lineagehealth`

👻 **Stealth Design**
- No launcher icon (hidden from app drawer)
- No UI activity (tile-only interaction)
- Long-press tile opens LineageOS Charging Control settings

## Charging Modes

- **Mode 1**: Automatic (Adaptive charging)
- **Mode 2**: Target Time (Time-based charging)
- **Mode 3**: Limit-Based (Manual limit charging)

## Requirements

- **Android 7.0+** (API 24+) for QuickTile support
- **LineageOS/CrDroid ROM** with charging control features
- **Root access** for system service calls

## Installation

1. Download the APK from [Releases](../../releases)
2. Install via ADB: `adb install -r app-debug.apk`
3. Grant root permissions when prompted
4. Add tile to Quick Settings panel

## Usage

### Adding the Tile
1. Pull down Quick Settings panel
2. Tap edit/pencil icon
3. Find "Charging Control" tile
4. Drag to active tiles area

### Controls
- **Tap**: Toggle charging control on/off
- **Long Press**: Open LineageOS Charging Control settings

## Building

```bash
git clone https://github.com/yourusername/charging-control-quicktile.git
cd charging-control-quicktile
./gradlew assembleDebug
```

## Technical Details

### Service Calls
```bash
# Enable charging control
su -c 'service call lineagehealth 3 i32 1'

# Disable charging control  
su -c 'service call lineagehealth 3 i32 0'

# Set charging mode (1=Auto, 2=Time, 3=Limit)
su -c 'service call lineagehealth 5 i32 X'

# Get status
dumpsys lineagehealth
```

### Status Parsing
The app parses `dumpsys lineagehealth` output:
```
Enabled: false
Mode: 3
Limit: 85
```

## Compatibility

Tested on:
- **Android 16** (CrDroid)
- **LineageOS 21+**

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Disclaimer

This app requires root access and modifies system charging behavior. Use at your own risk. The developer is not responsible for any damage to your device or battery.