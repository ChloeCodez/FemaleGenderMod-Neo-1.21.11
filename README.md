# Female Gender Mod for NeoForge 1.21.11

Unofficial standalone backport of the upstream 5.0.0 Beta 4 development snapshot. See [NOTICE.md](NOTICE.md) for the source revision and changes. This project has no MFQM dependency or integration.

## AI Disclosure

I use AI only to help me write, debug and maintain the code for this fork. I believe creative work belongs in human hands, and I won’t use AI for art, textures, animations or any other creative work.

I’m responsible for what I release. Before every release, I’ll personally review and test everything that goes into it.

**This isn’t AI slop. This is tool-assisted coding.**

— ChloeCodez
## Play

Use Minecraft Java 1.21.11 with NeoForge 21.11.45 and Java 21. Put the Female-Gender-Mod-NeoForge JAR in the instance mods folder. Use just one FGM build in that instance. Press H in a world to open the mod. Backport 3 opens the wardrobe directly. Replace the previous FGM JAR before launching.

## Skin editor

Backport 3 uses the same skin coordinates as the player model. Each skin pixel fills a whole number of GUI pixels. Only the active body or jacket layout shows face labels. Hover for the name and coordinates of small faces. Left-click a face to select it and right-click a face to clear the selection. Existing UV maps are unchanged.

## Where your settings go

Character settings remain in the existing local profile files. On multiplayer servers running a compatible FGM build, normal Minecraft packets can still share character settings with the server and other players. On servers without FGM, this fork has no cloud fallback.

This fork no longer authenticates to the upstream cloud service, uploads or fetches profiles, or requests a remote contributor list. It does not change any profile already stored by the official service. The credits use the bundled contributor list. Normal Minecraft skin loading is unaffected.

## Build

Use the included Gradle wrapper with JDK 21. On Windows run `gradlew.bat build`. On Linux or macOS run `./gradlew build`. The installable mod is in build/libs. The source for the separate smoke-test fixture is excluded from the mod.

## Verify the installed JAR

With Python 3 and a graphical desktop available, run `gradlew.bat build exportRuns -Psmoke` first. Read the [Minecraft EULA](https://aka.ms/MinecraftEULA). Only if you agree, run `python check.py --accept-eula`. It creates a new temporary instance under build, starts a loopback-only dedicated server with the EULA accepted, then opens a graphical client using a fresh copy of the generated world metadata. The optional test fixture under build/checks automates that instance only. Never install the test fixture in a normal game.

The checks cover dedicated startup and shutdown, client world entry, configuration save and reload, third-person rendering, wardrobe, character customization and texture editor screenshots. The editor tests exercise pixel boundaries, face selection and clearing at GUI scales 2 and 1 in the default 854 × 480 test window. They use a development account. They do not validate two-player sync, full armor compatibility or third-party mods.

## Credits

[Female Gender Mod](https://github.com/FemaleGenderMod/FemaleGenderMod) by WildfireRomeo, celeste, pupnewfster and contributors. See LICENSE, COPYING, NOTICE.md and the resource credits under src/main/resources/assets/female_gender_mod.
