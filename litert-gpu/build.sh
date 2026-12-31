#!/bin/bash
# Builds litert-gpu 2.5.0-gentle from nothing and writes the AAR and the POM into maven/ beside this script.
# Only the arm64 library differs from the official package: it is built from the same sources with both patches.
#
# Usage: build.sh <new empty folder for the sources and the build, about 15 GB>
# Needs a Mac with an Apple chip, Xcode's command line tools and the Android SDK (ANDROID_HOME).
set -euo pipefail

VERSION=2.5.0
NEW_VERSION=2.5.0-gentle
LITERT_LM_TAG=v0.21.0
LITERT_LM_COMMIT=a38b9962f8f24a65b23d2d870770e43d7da2c8f6
LITERT_COMMIT=e12b78b3e474e4e6f35cb9d15258d3f4b6d9c765
ML_DRIFT_COMMIT=22c0ba79714537e735efaa5cbb79589f066d5c95
LIBRARY=libLiteRtClGlAccelerator.so
MAVEN=https://dl.google.com/android/maven2/com/google/ai/edge/litert/litert-gpu/$VERSION

HERE=$(cd "$(dirname "$0")" && pwd)
[ $# -eq 1 ] || { echo "Usage: $0 <new empty folder>"; exit 1; }
mkdir -p "$1"
WORK=$(cd "$1" && pwd)
[ -z "$(ls -A "$WORK")" ] || { echo "$WORK is not empty"; exit 1; }

download() {
  curl --fail --silent --show-error --location --retry 5 --output "$WORK/$2" "$1"
  echo "$3  $WORK/$2" | shasum -a 256 --check
}
download "https://github.com/bazelbuild/bazelisk/releases/download/v1.26.0/bazelisk-darwin-arm64" bazelisk \
  d1ca9911cc19e1f17483f93956908334f2b7f3dd13f20853417b68fc3c3eb370
download "https://dl.google.com/android/repository/android-ndk-r28b-darwin.zip" ndk.zip \
  76d33f698302dce31f59b86e9ed82e87b530f10cc52cbaeb44207473689be309
download "$MAVEN/litert-gpu-$VERSION.aar" official.aar \
  9556fb717c5b250be58ec49ddfc7f8e50b987ebc085ccaa11ee0a05b57a77cd6
download "$MAVEN/litert-gpu-$VERSION.pom" official.pom \
  2f4c7879d9abcdcf288db14ffc51c03753057e8bf111f800a7b06e462e94b3b8
chmod +x "$WORK/bazelisk"
unzip -q "$WORK/ndk.zip" -d "$WORK"

SOURCE=$WORK/LiteRT-LM
GIT_LFS_SKIP_SMUDGE=1 git -c advice.detachedHead=false clone --quiet --depth 1 --branch "$LITERT_LM_TAG" \
  https://github.com/google-ai-edge/LiteRT-LM.git "$SOURCE"
[ "$(git -C "$SOURCE" rev-parse HEAD)" = "$LITERT_LM_COMMIT" ]
grep -q "LITERT_REF = \"$LITERT_COMMIT\"" "$SOURCE/WORKSPACE"
grep -q "ML_DRIFT_COMMIT = \"$ML_DRIFT_COMMIT\"" "$SOURCE/WORKSPACE"

# LiteRT-LM downloads LiteRT and ML Drift at these commits. Bazel applies the patches to them.
cp "$HERE/litert.patch" "$HERE/ml-drift.patch" "$SOURCE/"
python3 -I - "$SOURCE/WORKSPACE" <<'EOF'
import sys
path = sys.argv[1]
text = open(path).read()
for repository, patch in (("litert", "litert.patch"), ("ml_drift", "ml-drift.patch")):
    name = f'    name = "{repository}",\n'
    assert text.count(name) == 1
    text = text.replace(name, name + f'    patches = ["@//:{patch}"],\n    patch_args = ["-p1"],\n')
open(path, "w").write(text)
EOF

export ANDROID_HOME=${ANDROID_HOME:-$HOME/Library/Android/sdk}
export ANDROID_NDK_HOME=$WORK/android-ndk-r28b
export BAZELISK_HOME=$WORK/cache/bazelisk XDG_CACHE_HOME=$WORK/cache/xdg
export PIP_CACHE_DIR=$WORK/cache/pip CARGO_HOME=$WORK/cache/cargo
cd "$SOURCE"
bazel() { "$WORK/bazelisk" --output_user_root="$WORK/bazel" "$@"; }
bazel build --config=android_arm64 --define=litert_runtime_link_mode=dynamic \
  --http_timeout_scaling=5.0 --experimental_repository_downloader_retries=5 \
  @litert//litert/runtime/accelerators/gpu:ml_drift_cl_gl_accelerator_so
cp "bazel-bin/external/litert/litert/runtime/accelerators/gpu/$LIBRARY" "$WORK/$LIBRARY"
bazel shutdown

OUT=$HERE/maven/com/google/ai/edge/litert/litert-gpu/$NEW_VERSION
mkdir -p "$OUT"
python3 -I - "$WORK" "$OUT/litert-gpu-$NEW_VERSION" "jni/arm64-v8a/$LIBRARY" "$VERSION" "$NEW_VERSION" <<'EOF'
import os, sys, zipfile
work, out, entry, version, new_version = sys.argv[1:]
library = open(os.path.join(work, os.path.basename(entry)), "rb").read()
with zipfile.ZipFile(f"{work}/official.aar") as old, zipfile.ZipFile(f"{out}.aar", "w") as new:
    assert entry in old.namelist()
    for info in old.infolist():
        new.writestr(info, library if info.filename == entry else old.read(info), info.compress_type)
pom = open(f"{work}/official.pom").read()
line = "<artifactId>litert-gpu</artifactId>\n  <version>%s</version>"
assert pom.count(line % version) == 1
open(f"{out}.pom", "w").write(pom.replace(line % version, line % new_version))
EOF
shasum -a 256 "$WORK/$LIBRARY" "$OUT"/*
