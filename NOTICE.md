# Female Gender Mod — unofficial NeoForge 1.21.11 backport

Based on WildfireRomeo, celeste, pupnewfster and contributors' Female Gender Mod, snapshot ff6fa3f382669c6fa2f88dbfac52f120489ab1f2 and the armor stand mixin from tag 5.0.0.
https://github.com/FemaleGenderMod/FemaleGenderMod

Modified 2026-12-30 for Minecraft 1.21.11 and Java 21. Changes include build and loader metadata, GUI and rendering APIs, configuration initialization, connection checks, armor stand hooks, small-screen layout and test fixtures. This is an independent backport. Original authorship and resource credits are retained. See LICENSE (LGPL v3), COPYING (GPL v3) and assets/female_gender_mod/CREDITS.txt.

Backport 2 removes cloud synchronization, online contributor lookup and associated screens and settings. Local character files and direct Minecraft server synchronization remain.

Backport 3 aligns texture editor selection, borders and hover coordinates with the model, uses integer texture scaling and limits labels to the active layout.
