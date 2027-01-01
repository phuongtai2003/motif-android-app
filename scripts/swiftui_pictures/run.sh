#!/bin/sh
set -eu

simulator="${1:-iPhone 18 Pro}"
bundle=dev.motif.pictures

cd "$(dirname "$0")/../../core/render"

designs=src/androidHostTest/swift
screenshots=src/screenshots
build=build/swiftui-pictures-app
app=$build/Pictures.app
pictures=build/swiftui-pictures

rm -rf "$build" "$pictures"
mkdir -p "$app" "$pictures"

{
    echo "import SwiftUI"
    echo
    echo "@MainActor let designs: [(name: String, view: AnyView)] = ["
    for file in "$designs"/*.swift; do
        name=$(basename "$file" .swift)
        view=$(sed -n 's/^struct \(.*\): View {$/\1/p' "$file")
        title=$(echo "${view%View}" | sed -E 's/([a-z0-9])([A-Z])/\1_\2/g' | tr '[:upper:]' '[:lower:]')
        sample=$screenshots/iosSimulatorArm64/blocks.sample_$title.png
        exported=$screenshots/androidHostTest/exported.$(echo "$name" | tr '[:upper:]' '[:lower:]').png
        if [ -f "$sample" ]; then
            cp "$sample" "$app/$name.png"
        else
            cp "$exported" "$app/$name.both.png"
        fi
        echo "    (\"$name\", AnyView($view())),"
    done
    echo "]"
} > "$build/Designs.swift"

xcrun swiftc \
    -sdk "$(xcrun --sdk iphonesimulator --show-sdk-path)" \
    -target arm64-apple-ios17.0-simulator \
    -swift-version 5 \
    -parse-as-library \
    "$designs"/*.swift "$build/Designs.swift" ../../scripts/swiftui_pictures/Pictures.swift \
    -o "$app/Pictures"

cat > "$app/Info.plist" <<P
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0"><dict>
<key>CFBundleIdentifier</key><string>$bundle</string>
<key>CFBundleExecutable</key><string>Pictures</string>
<key>CFBundleName</key><string>Pictures</string>
<key>CFBundleVersion</key><string>1</string>
<key>CFBundleShortVersionString</key><string>1.0</string>
<key>MinimumOSVersion</key><string>17.0</string>
<key>UILaunchScreen</key><dict/>
</dict></plist>
P

xcrun simctl bootstatus "$simulator" -b
xcrun simctl install "$simulator" "$app"
xcrun simctl launch --console-pty "$simulator" "$bundle"
cp "$(xcrun simctl get_app_container "$simulator" "$bundle" data)"/Documents/*.png "$pictures/"
xcrun simctl uninstall "$simulator" "$bundle"
ls "$pictures"
