#!/bin/sh
set -eu

simulator="Motif Error Screen"
app="dev.taiphuong.motif"
shader_cache="./Library/Caches/$app/com.apple.metal/*"

if [ "$#" -ne 0 ]; then
    echo "Refused: this script takes no simulator. It works only on one that it makes itself." >&2
    exit 2
fi
if xcrun simctl list devices | grep -qF "    $simulator ("; then
    echo "Refused: there is a simulator \"$simulator\" that this run did not make. Delete it, then try again." >&2
    exit 2
fi

cd "$(dirname "$0")/.."
out="build/ios-error-screen"
rm -rf "$out"
mkdir -p "$out"

made=""
delete_simulator() {
    if [ -n "$made" ]; then
        xcrun simctl shutdown "$made" 2>/dev/null || true
        xcrun simctl delete "$made"
        echo "Deleted the simulator $made"
        made=""
    fi
}
trap delete_simulator EXIT
trap 'exit 130' INT TERM HUP

run_flow() {
    maestro --device "$made" test --test-output-dir "$out/maestro" ".maestro/$1.yaml"
}

write_sums() {
    container="$(xcrun simctl get_app_container "$made" "$app" data)"
    (cd "$container" && find . -type f ! -path "$shader_cache" -print0 | sort -z | xargs -0 shasum -a 256) > "$1"
}

made="$(xcrun simctl create "$simulator" "iPhone 18 Pro")"
echo "Made the simulator $made"

scripts/run_ios.sh "$simulator" > "$out/run_ios.txt" 2>&1
run_flow smoke

xcrun simctl terminate "$made" "$app"
xcrun simctl keychain "$made" reset
write_sums "$out/before.txt"
grep -q "/motif.db$" "$out/before.txt"

run_flow database-error-ios
write_sums "$out/after.txt"
diff "$out/before.txt" "$out/after.txt"
echo "No file changed on the error screen, apart from the shader cache of iOS: $(wc -l < "$out/after.txt") files compared"

run_flow start-fresh-ios
echo "Passed. The sums are in $out"
