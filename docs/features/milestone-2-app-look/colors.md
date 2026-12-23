# Milestone 2 colors

The eight color schemes of the four themes, ready to copy into code. Part 1 of `parts.md` uses this file (plan: `plan-part-1.md`).

## How the values were made

Computed on 23 December 2026 with a small script outside the repository, from Material's published color math (HCT: hue and chroma of CAM16, tone of CIELAB). It gives back Google's reference values for `#FF0000`, `#00FF00` and `#4285F4`.

- Each theme has a hue and a chroma for primary (P), secondary (S) and tertiary (T), read from the hand-picked values in `design.md`. Neutral colors (N) use the hue shown with chroma 6, and with chroma 8 for `surfaceVariant`, `onSurfaceVariant`, `outline` and `outlineVariant`. Error is hue 25, chroma 84 in every theme.
- Each role takes Material's tone. Light: main 40, container 90, text on a container 30, background 98. Dark: main 80, container 30, text on a container 90, background 6.
- The values stay close to the ones in `design.md`. For example the primary container of Lime Soda is `#C9F16C` here and was `#C9F06A` there.

## Contrast

Checked: each text role on its own background, `onSurface` and `onSurfaceVariant` on all ten surface roles, `primary` on the background and on a card, and `error` on a card. The lowest value in all eight schemes is 4.99 to 1 (`inversePrimary` on `inverseSurface`, Blueberry dark). The rule is 4.5 to 1 (AC-8).

## Lime Soda

Hue/chroma: P 126/58, S 230/33, T 359/48, N 120

| Role | Light | Dark |
|---|---|---|
| `primary` | `#4C6700` | `#ADD453` |
| `onPrimary` | `#FFFFFF` | `#263500` |
| `primaryContainer` | `#C9F16C` | `#394D00` |
| `onPrimaryContainer` | `#394D00` | `#C9F16C` |
| `inversePrimary` | `#ADD453` | `#4C6700` |
| `secondary` | `#25657F` | `#93CEEC` |
| `onSecondary` | `#FFFFFF` | `#003547` |
| `secondaryContainer` | `#BFE9FF` | `#004D65` |
| `onSecondaryContainer` | `#004D65` | `#BFE9FF` |
| `tertiary` | `#984062` | `#FFB0C9` |
| `onTertiary` | `#FFFFFF` | `#5E1134` |
| `tertiaryContainer` | `#FFD9E3` | `#7A294B` |
| `onTertiaryContainer` | `#7A294B` | `#FFD9E3` |
| `background` | `#FBFAED` | `#13140D` |
| `onBackground` | `#1B1C15` | `#E4E3D6` |
| `surface` | `#FBFAED` | `#13140D` |
| `onSurface` | `#1B1C15` | `#E4E3D6` |
| `surfaceVariant` | `#E4E3D3` | `#46483B` |
| `onSurfaceVariant` | `#46483B` | `#C7C7B7` |
| `surfaceTint` | `#4C6700` | `#ADD453` |
| `inverseSurface` | `#303129` | `#E4E3D6` |
| `inverseOnSurface` | `#F3F1E4` | `#303129` |
| `error` | `#BA1A1A` | `#FFB4AB` |
| `onError` | `#FFFFFF` | `#690004` |
| `errorContainer` | `#FFDAD5` | `#930009` |
| `onErrorContainer` | `#930009` | `#FFDAD5` |
| `outline` | `#77786A` | `#919283` |
| `outlineVariant` | `#C7C7B7` | `#46483B` |
| `scrim` | `#000000` | `#000000` |
| `surfaceBright` | `#FBFAED` | `#393A31` |
| `surfaceDim` | `#DCDACE` | `#13140D` |
| `surfaceContainer` | `#F0EEE2` | `#1F2018` |
| `surfaceContainerHigh` | `#EAE9DC` | `#2A2B22` |
| `surfaceContainerHighest` | `#E4E3D6` | `#35352D` |
| `surfaceContainerLow` | `#F5F4E7` | `#1B1C15` |
| `surfaceContainerLowest` | `#FFFFFF` | `#0E0F08` |
| `primaryFixed` | `#C9F16C` | `#C9F16C` |
| `primaryFixedDim` | `#ADD453` | `#ADD453` |
| `onPrimaryFixed` | `#141F00` | `#141F00` |
| `onPrimaryFixedVariant` | `#394D00` | `#394D00` |
| `secondaryFixed` | `#BFE9FF` | `#BFE9FF` |
| `secondaryFixedDim` | `#93CEEC` | `#93CEEC` |
| `onSecondaryFixed` | `#001F2B` | `#001F2B` |
| `onSecondaryFixedVariant` | `#004D65` | `#004D65` |
| `tertiaryFixed` | `#FFD9E3` | `#FFD9E3` |
| `tertiaryFixedDim` | `#FFB0C9` | `#FFB0C9` |
| `onTertiaryFixed` | `#3F001E` | `#3F001E` |
| `onTertiaryFixedVariant` | `#7A294B` | `#7A294B` |

## Bubblegum

Hue/chroma: P 353/52, S 290/36, T 173/26, N 355

| Role | Light | Dark |
|---|---|---|
| `primary` | `#993D6D` | `#FFAFD1` |
| `onPrimary` | `#FFFFFF` | `#5F0A3D` |
| `primaryContainer` | `#FFD8E6` | `#7C2554` |
| `onPrimaryContainer` | `#7C2554` | `#FFD8E6` |
| `inversePrimary` | `#FFAFD1` | `#993D6D` |
| `secondary` | `#5C5891` | `#C6C0FF` |
| `onSecondary` | `#FFFFFF` | `#2E295F` |
| `secondaryContainer` | `#E4DFFF` | `#454078` |
| `onSecondaryContainer` | `#454078` | `#E4DFFF` |
| `tertiary` | `#386757` | `#9FD1BD` |
| `onTertiary` | `#FFFFFF` | `#01382A` |
| `tertiaryContainer` | `#BBEDD9` | `#1F4F40` |
| `onTertiaryContainer` | `#1F4F40` | `#BBEDD9` |
| `background` | `#FFF8F8` | `#191114` |
| `onBackground` | `#21191C` | `#EEDFE2` |
| `surface` | `#FFF8F8` | `#191114` |
| `onSurface` | `#21191C` | `#EEDFE2` |
| `surfaceVariant` | `#F1DEE3` | `#514348` |
| `onSurfaceVariant` | `#514348` | `#D5C2C7` |
| `surfaceTint` | `#993D6D` | `#FFAFD1` |
| `inverseSurface` | `#372E31` | `#EEDFE2` |
| `inverseOnSurface` | `#FDEDF0` | `#372E31` |
| `error` | `#BA1A1A` | `#FFB4AB` |
| `onError` | `#FFFFFF` | `#690004` |
| `errorContainer` | `#FFDAD5` | `#930009` |
| `onErrorContainer` | `#930009` | `#FFDAD5` |
| `outline` | `#837378` | `#9D8C91` |
| `outlineVariant` | `#D5C2C7` | `#514348` |
| `scrim` | `#000000` | `#000000` |
| `surfaceBright` | `#FFF8F8` | `#40373A` |
| `surfaceDim` | `#E6D6DA` | `#191114` |
| `surfaceContainer` | `#FAEAEE` | `#261D20` |
| `surfaceContainerHigh` | `#F4E4E8` | `#30282A` |
| `surfaceContainerHighest` | `#EEDFE2` | `#3C3235` |
| `surfaceContainerLow` | `#FFF0F3` | `#21191C` |
| `surfaceContainerLowest` | `#FFFFFF` | `#130C0F` |
| `primaryFixed` | `#FFD8E6` | `#FFD8E6` |
| `primaryFixedDim` | `#FFAFD1` | `#FFAFD1` |
| `onPrimaryFixed` | `#3D0025` | `#3D0025` |
| `onPrimaryFixedVariant` | `#7C2554` | `#7C2554` |
| `secondaryFixed` | `#E4DFFF` | `#E4DFFF` |
| `secondaryFixedDim` | `#C6C0FF` | `#C6C0FF` |
| `onSecondaryFixed` | `#19124A` | `#19124A` |
| `onSecondaryFixedVariant` | `#454078` | `#454078` |
| `tertiaryFixed` | `#BBEDD9` | `#BBEDD9` |
| `tertiaryFixedDim` | `#9FD1BD` | `#9FD1BD` |
| `onTertiaryFixed` | `#002117` | `#002117` |
| `onTertiaryFixedVariant` | `#1F4F40` | `#1F4F40` |

## Tangerine

Hue/chroma: P 50/52, S 92/34, T 188/26, N 61

| Role | Light | Dark |
|---|---|---|
| `primary` | `#994700` | `#FFB68B` |
| `onPrimary` | `#FFFFFF` | `#522300` |
| `primaryContainer` | `#FFDBC8` | `#753400` |
| `onPrimaryContainer` | `#753400` | `#FFDBC8` |
| `inversePrimary` | `#FFB68B` | `#994700` |
| `secondary` | `#725C14` | `#E1C472` |
| `onSecondary` | `#FFFFFF` | `#3D2F00` |
| `secondaryContainer` | `#FFE08B` | `#574400` |
| `onSecondaryContainer` | `#574400` | `#FFE08B` |
| `tertiary` | `#336761` | `#9CD1C9` |
| `onTertiary` | `#FFFFFF` | `#003733` |
| `tertiaryContainer` | `#B7EDE5` | `#184F49` |
| `onTertiaryContainer` | `#184F49` | `#B7EDE5` |
| `background` | `#FFF8F5` | `#19120C` |
| `onBackground` | `#221A14` | `#EFE0D5` |
| `surface` | `#FFF8F5` | `#19120C` |
| `onSurface` | `#221A14` | `#EFE0D5` |
| `surfaceVariant` | `#F2DFD1` | `#51443A` |
| `onSurfaceVariant` | `#51443A` | `#D6C3B6` |
| `surfaceTint` | `#994700` | `#FFB68B` |
| `inverseSurface` | `#372F28` | `#EFE0D5` |
| `inverseOnSurface` | `#FEEEE3` | `#372F28` |
| `error` | `#BA1A1A` | `#FFB4AB` |
| `onError` | `#FFFFFF` | `#690004` |
| `errorContainer` | `#FFDAD5` | `#930009` |
| `onErrorContainer` | `#930009` | `#FFDAD5` |
| `outline` | `#837469` | `#9E8E82` |
| `outlineVariant` | `#D6C3B6` | `#51443A` |
| `scrim` | `#000000` | `#000000` |
| `surfaceBright` | `#FFF8F5` | `#413730` |
| `surfaceDim` | `#E6D7CD` | `#19120C` |
| `surfaceContainer` | `#FBEBE1` | `#261E18` |
| `surfaceContainerHigh` | `#F5E5DB` | `#312822` |
| `surfaceContainerHighest` | `#EFE0D5` | `#3C332C` |
| `surfaceContainerLow` | `#FFF1E8` | `#221A14` |
| `surfaceContainerLowest` | `#FFFFFF` | `#130D07` |
| `primaryFixed` | `#FFDBC8` | `#FFDBC8` |
| `primaryFixedDim` | `#FFB68B` | `#FFB68B` |
| `onPrimaryFixed` | `#331200` | `#331200` |
| `onPrimaryFixedVariant` | `#753400` | `#753400` |
| `secondaryFixed` | `#FFE08B` | `#FFE08B` |
| `secondaryFixedDim` | `#E1C472` | `#E1C472` |
| `onSecondaryFixed` | `#241A00` | `#241A00` |
| `onSecondaryFixedVariant` | `#574400` | `#574400` |
| `tertiaryFixed` | `#B7EDE5` | `#B7EDE5` |
| `tertiaryFixedDim` | `#9CD1C9` | `#9CD1C9` |
| `onTertiaryFixed` | `#00201D` | `#00201D` |
| `onTertiaryFixedVariant` | `#184F49` | `#184F49` |

## Blueberry

Hue/chroma: P 273/48, S 300/48, T 56/35, N 274

| Role | Light | Dark |
|---|---|---|
| `primary` | `#3F5AA9` | `#B5C4FF` |
| `onPrimary` | `#FFFFFF` | `#022978` |
| `primaryContainer` | `#DBE1FF` | `#254290` |
| `onPrimaryContainer` | `#254290` | `#DBE1FF` |
| `inversePrimary` | `#B5C4FF` | `#3F5AA9` |
| `secondary` | `#684FA4` | `#D0BCFF` |
| `onSecondary` | `#FFFFFF` | `#391E72` |
| `secondaryContainer` | `#E9DDFF` | `#50378A` |
| `onSecondaryContainer` | `#50378A` | `#E9DDFF` |
| `tertiary` | `#885122` | `#FFB781` |
| `onTertiary` | `#FFFFFF` | `#4F2500` |
| `tertiaryContainer` | `#FFDCC4` | `#6C3A0C` |
| `onTertiaryContainer` | `#6C3A0C` | `#FFDCC4` |
| `background` | `#FAF8FF` | `#121318` |
| `onBackground` | `#1A1B21` | `#E3E1E9` |
| `surface` | `#FAF8FF` | `#121318` |
| `onSurface` | `#1A1B21` | `#E3E1E9` |
| `surfaceVariant` | `#E2E1EC` | `#45464F` |
| `onSurfaceVariant` | `#45464F` | `#C6C6D0` |
| `surfaceTint` | `#3F5AA9` | `#B5C4FF` |
| `inverseSurface` | `#2F3036` | `#E3E1E9` |
| `inverseOnSurface` | `#F1F0F7` | `#2F3036` |
| `error` | `#BA1A1A` | `#FFB4AB` |
| `onError` | `#FFFFFF` | `#690004` |
| `errorContainer` | `#FFDAD5` | `#930009` |
| `onErrorContainer` | `#930009` | `#FFDAD5` |
| `outline` | `#767680` | `#8F909A` |
| `outlineVariant` | `#C6C6D0` | `#45464F` |
| `scrim` | `#000000` | `#000000` |
| `surfaceBright` | `#FAF8FF` | `#38393F` |
| `surfaceDim` | `#DAD9E0` | `#121318` |
| `surfaceContainer` | `#EEEDF4` | `#1E1F25` |
| `surfaceContainerHigh` | `#E9E7EF` | `#292A2F` |
| `surfaceContainerHighest` | `#E3E1E9` | `#34343A` |
| `surfaceContainerLow` | `#F4F3FA` | `#1A1B21` |
| `surfaceContainerLowest` | `#FFFFFF` | `#0D0E13` |
| `primaryFixed` | `#DBE1FF` | `#DBE1FF` |
| `primaryFixedDim` | `#B5C4FF` | `#B5C4FF` |
| `onPrimaryFixed` | `#00164D` | `#00164D` |
| `onPrimaryFixedVariant` | `#254290` | `#254290` |
| `secondaryFixed` | `#E9DDFF` | `#E9DDFF` |
| `secondaryFixedDim` | `#D0BCFF` | `#D0BCFF` |
| `onSecondaryFixed` | `#23005C` | `#23005C` |
| `onSecondaryFixedVariant` | `#50378A` | `#50378A` |
| `tertiaryFixed` | `#FFDCC4` | `#FFDCC4` |
| `tertiaryFixedDim` | `#FFB781` | `#FFB781` |
| `onTertiaryFixed` | `#301400` | `#301400` |
| `onTertiaryFixedVariant` | `#6C3A0C` | `#6C3A0C` |
