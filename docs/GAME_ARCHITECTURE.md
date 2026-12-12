# Game architecture (read-only findings)

Scope: `PVTK English.apk`, package `cmn.phongvan.truyenky.en`. Static, read-only inspection: file listing, manifest, `jad.properties`, and a jadx decompile (run with the user's permission; output kept outside the repository). Nothing from the game is committed. Decompiled code is used only to understand which interfaces exist. Nothing was run or modified.

## Confirmed from the file
- `jad.properties`: `MIDlet-Name=WorldOL`, `MIDlet-Class=com.hz.GameMIDlet`, `MicroEdition-Profile=MIDP-2.0`, `MIDlet-Version=35.5`. So this is a Java ME game wrapped for Android.
- Resources are custom (`common/*.fr`, `*.png`, `ani/*.pd`, `map/`, `ui/`), not Android layouts. This strongly suggests custom canvas rendering, i.e. few or no accessibility nodes. **Confirmed in decompiled code**: `javax.microedition.lcdui.Canvas` is an emulation layer whose `CanvasView` extends `SurfaceView`, and the game draws its own widgets (`GWidget`, `GLabel`). So buttons are not Accessibility nodes. A device UI dump is still worth doing to confirm.
- Permissions: INTERNET, network/wifi state, READ_PHONE_STATE, storage, BILLING. No exported service/provider that offers a control interface was seen in the manifest strings (file provider only).
- `classes.dex` contains every identifier you listed as a string: `doAcceptMissionMsg doSubmitMissionMsg doMissionAutoPathMsg checkPlayerMissionStatus getMissionStatus isMissionFinish isComplete updateKillMission doAutoFight selectAutoFightTarget doBattleRoundLogic updatePlayerHpMpInfo logicRound doAutoMove findPath searchPath doSpriteGuideAutoMove isAutoMove clearAutoMoveList`, and class references `com/hz/core/Mission com/hz/core/RandomMission com/hz/battle/Battle com/hz/battle/BattlePanel com/hz/battle/BattleAniEngine com/hz/main/GameWorld com/hz/map/GameMap com/hz/actor/Player`. A string in the DEX proves the name exists, nothing more.


## Findings from decompiled code
- **Quest accept/submit** (`com.hz.core.Mission.doAcceptMissionMsg`, `doSubmitMissionMsg`): they build a message with `MsgHandler.createTastAcceptMsg/createTaskDeliverMsg`, block in `MsgHandler.waitForRequest`, and only then update local state (`player.addMission`, `submitMission`) from the server's reply. The server decides success. They are static methods in the game's own process, so the Assistant (another process) cannot call them, and nothing here suggests a supported external interface.
- **Battle** (`com.hz.battle.BattlePanel`): the client has its own auto-fight (`doAutoFight`, flag `GameWorld.TAG_IS_AUTO_FIGHT_FLAG`, an AUTO icon/menu entry, a pet-auto toggle) and an "skip animation" option (`SlotManager.isAutoSkipEnabled`). The supported way to automate battles is therefore the in-game auto button, which can only be pressed through the screen (calibrated tap). `updatePlayerHpMpInfo` is a private method that updates the on-screen panel.
- **Navigation**: `GameMap.findPath` and `Player.isAutoMove` are in-process; the game's own click-to-move and quest auto-path are triggered from its UI.
- **State**: the character is `GameWorld.myPlayer`, a static in the game process. No IPC, ContentProvider, broadcast or exported service exposes it.
- Reading or calling any of this from the Assistant would mean hooking or injecting into the game process. That is outside what this project does and is not planned.

## Consequence
The only legitimate channels today are: (1) the screen (consented MediaProjection + recognition) for reading, (2) calibrated taps for pressing the game's own buttons, (3) a test client or server you control that exposes state. Until (1) or (3) exists, real telemetry stays N/A and quest verification stays BLOCKED. Pressing the in-game AUTO button is feasible as a tap, but its result can only be confirmed visually.

## Not established
- What any of these methods do at runtime, their arguments, or whether they run on the server or client.
- Any cross-process interface. Method names inside the game's DEX are **not callable** from the Assistant (separate Android process, no exported component). Nothing in this work assumes otherwise.
- Screen regions and pixels for HP/MP/EXP/Copper/bag/quest/battle round (needs real captures from your device).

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
