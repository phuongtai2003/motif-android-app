# Our build of LiteRT's GPU library

Version 2.5.0-gentle is Google's `com.google.ai.edge.litert:litert-gpu` 2.5.0 with one changed file, `libLiteRtClGlAccelerator.so` for arm64. On a phone with an Adreno chip, Google's library converts all weights of a model in one long job, and nothing can be drawn meanwhile: about 1.6 seconds on the vivo. Ours cuts that job into small pieces. Mali, PowerVR and Broadcom chips convert on the CPU, so nothing changes there. Every other chip takes the new way too, for example Samsung's Xclipse, but only Adreno was tried.

- `litert.patch` and `ml-drift.patch` hold every change, for the commits that `build.sh` names. LiteRT, LiteRT-LM and ML Drift are Apache 2.0, and the licenses are in the package.
- `build.sh <empty folder>` builds the package again on a Mac. It needs about 15 GB and 15 minutes.

**When `litertlm` in `libs.versions.toml` changes:** look which `litert-gpu` it brings, put its commits into `build.sh`, build again and change the version in `libs.versions.toml` and `settings.gradle.kts`. Then load a model on a phone while Feed scrolls.

**When this folder can go:** as soon as Google's library lets the screen draw while a model loads ([issue 4315](https://github.com/google-ai-edge/LiteRT-LM/issues/4315)).
