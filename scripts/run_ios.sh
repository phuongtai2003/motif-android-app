#!/bin/sh
set -eu

simulator="${1:-iPhone 18 Pro}"

cd "$(dirname "$0")/../iosApp"

xcodebuild \
    -project iosApp.xcodeproj \
    -scheme iosApp \
    -configuration Debug \
    -destination "platform=iOS Simulator,name=$simulator" \
    -derivedDataPath build \
    build

xcrun simctl bootstatus "$simulator" -b
xcrun simctl install "$simulator" build/Build/Products/Debug-iphonesimulator/Motif.app
xcrun simctl launch "$simulator" dev.taiphuong.motif
