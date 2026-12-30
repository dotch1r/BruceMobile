# BRUCE MOBILE — Stage 1

A native Android companion-app foundation for Bruce-compatible devices.

## Stage 1 features
- Liquid-glass-inspired dark interface with lilac accents
- Dashboard, Wi-Fi, Device Manager, File Manager, Firmware, Logs and Settings
- Responsive navigation: bottom bar on phones, side rail on larger screens
- Clearly labelled demo connection state and placeholder device values
- GitHub Actions workflow for building a debug APK

## Build an APK
1. Open the **Actions** tab.
2. Select **Build Bruce Mobile APK**.
3. Run the workflow on the `main` branch.
4. Download the `BruceMobile-debug` artifact from the completed run.

## Current limitations
This stage is a UI foundation only. It does not yet communicate with Bruce hardware. Device values are placeholders. USB OTG, BLE and Wi-Fi transports will be added only after validating the relevant Bruce protocol and board compatibility.
