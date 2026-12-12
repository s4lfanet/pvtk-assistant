# Game architecture (read-only findings)

Scope: `PVTK English.apk`, package `cmn.phongvan.truyenky.en`. Only static inspection of the APK file listing, `AndroidManifest.xml`, `jad.properties` and string occurrences in `classes.dex`. Full decompilation was not performed (blocked in this session), so no method body has been read.

## Confirmed from the file
- `jad.properties`: `MIDlet-Name=WorldOL`, `MIDlet-Class=com.hz.GameMIDlet`, `MicroEdition-Profile=MIDP-2.0`, `MIDlet-Version=35.5`. So this is a Java ME game wrapped for Android.
- Resources are custom (`common/*.fr`, `*.png`, `ani/*.pd`, `map/`, `ui/`), not Android layouts. This strongly suggests custom canvas rendering, i.e. few or no accessibility nodes. **Unverified**: confirm on a device with a UI hierarchy dump while the game is running.
- Permissions: INTERNET, network/wifi state, READ_PHONE_STATE, storage, BILLING. No exported service/provider that offers a control interface was seen in the manifest strings (file provider only).
- `classes.dex` contains every identifier you listed as a string: `doAcceptMissionMsg doSubmitMissionMsg doMissionAutoPathMsg checkPlayerMissionStatus getMissionStatus isMissionFinish isComplete updateKillMission doAutoFight selectAutoFightTarget doBattleRoundLogic updatePlayerHpMpInfo logicRound doAutoMove findPath searchPath doSpriteGuideAutoMove isAutoMove clearAutoMoveList`, and class references `com/hz/core/Mission com/hz/core/RandomMission com/hz/battle/Battle com/hz/battle/BattlePanel com/hz/battle/BattleAniEngine com/hz/main/GameWorld com/hz/map/GameMap com/hz/actor/Player`. A string in the DEX proves the name exists, nothing more.

## Not established
- What any of these methods do at runtime, their arguments, or whether they run on the server or client.
- Any cross-process interface. Method names inside the game's DEX are **not callable** from the Assistant (separate Android process, no exported component). Nothing in this work assumes otherwise.
- Where HP, MP, EXP, Copper, bag capacity, quest progress or battle round can be read. Present sources: none verified.

## Data availability (honest table)
| Datum | Source today | Status |
|---|---|---|
| Installed / version | PackageManager | Available |
| Foreground | UsageStats + accessibility event | Available (heuristic) |
| Name, level, HP/MP, EXP, Copper, bag, quest, battle, map | none | UNAVAILABLE |
| Tap on a visible control | AccessibilityService gesture at user-calibrated point | Delivery only, result not verifiable |

## Possible sources for the unavailable data (not implemented)
1. A permitted test client or server-side/test adapter that exposes state (implement as another `GameAdapter`; best option).
2. MediaProjection screen reading with user consent plus template matching/OCR (needs reference captures from the real game; not started).
3. Accessibility node text, only if the device dump shows nodes.

No bypass of authentication, anti-cheat, server checks or app protection is part of this design.
