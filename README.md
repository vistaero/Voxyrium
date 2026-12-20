# Voxyrium

Voxyrium is a fork of [Voxy](https://github.com/MCRcortex/voxy) with native **OpenGL** and **Vulkan** renderers and an experimental **Blaze3D** compatibility renderer. It extends Voxy's long-distance, level-of-detail (LOD) terrain rendering while offering multiple graphics backends. Select the renderer in **Voxy → Rendering**.

> **Minecraft 26.4 port:** This branch adds a Minecraft 26.4 build target and native Vulkan integration with Iris. Development and in-game verification focused on **26.4**. Minecraft **26.2 and 26.3 remain selectable build targets, but their runtime compatibility has not been re-verified as part of this port**. Please do not interpret the existence of those targets as a claim that this change was tested on them.

## Features

- Native **Vulkan** renderer, based on [MCRcortex/voxy#614](https://github.com/MCRcortex/voxy/pull/614) by `cochcoder`.
- Native **OpenGL** renderer.
- Experimental **Blaze3D-only** renderer, independent of direct OpenGL or Vulkan calls.
- Intel Mac support alongside Apple Silicon, with additional MoltenVK-specific fixes inherited from Voxyrium.
- Fixes for gaps between blocks in flowing water and flowing lava in Voxy LOD chunks.
- **Minecraft 26.4 adaptation** of the rendering, texture, mixin, and dependency APIs.
- **Iris integration on the native Vulkan path for Minecraft 26.4**, including LOD depth handling, synchronization, and shader compatibility improvements.

## Minecraft 26.4: Status and Limitations

The Minecraft 26.4 port was tested on **Windows 11 with an NVIDIA RTX 3060**, using the native Vulkan backend, with and without Iris shaders. Testing included world loading, LOD generation and visibility, water, day/night and rain, camera movement, flight, and shader-enabled rendering.

The following configuration was used for the primary shader tests:

| Component | Tested configuration |
| --- | --- |
| Minecraft | 26.4 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.169.3+26.4 |
| Sodium | 0.9.4 for 26.4 |
| Iris | 1.12.4 for 26.4 |
| Shader pack | Complementary Reimagined r5.10.1 |
| Operating system / GPU | Windows 11 / NVIDIA RTX 3060 |
| Graphics backend | Native Vulkan |

**Known limitations and scope of verification:**

- The transparent-LOD fog compatibility adjustment is currently **specific to `ComplementaryReimagined_r5.10.1.zip`**. It is not a general fix for every shader pack, version, or renamed ZIP. Other shader packs and versions may require additional work.
- LOD terrain does not currently cast its own distant shadows in the Iris shadow pass. Standard Minecraft/shader shadows are not disabled by this limitation.
- Some minor distant-horizon or LOD-loading artifacts may remain, particularly outside already populated LOD cache regions.
- Full Vulkan Validation Layers testing was not completed because `VK_LAYER_KHRONOS_validation` was unavailable in the test environment. Build-time Vulkan checks and in-game logs were used, but these are not a substitute for validation-layer coverage.
- Long-duration stability, multiplayer, other operating systems and GPUs, and broad shader-pack compatibility **have not been verified for this port**.
- The **OpenGL and experimental Blaze3D backends were not regression-tested on Minecraft 26.4** during this Vulkan-focused work.
- **Minecraft 26.2 and 26.3 were not re-verified in-game after the 26.4 changes.** Their existing build configurations are retained; compatibility should be checked before relying on them.

This is a tested **26.4 Vulkan port**, **not** a claim of full cross-version or cross-platform compatibility.

## Building

**Java 25** is required for Minecraft 26.x targets. From the repository root:

Linux / macOS:

```bash
./gradlew -Pminecraft_version=26.4 build
```

Windows (PowerShell / cmd):

```powershell
.\gradlew.bat -Pminecraft_version=26.4 build
```

Build outputs are separated by target; for 26.4, find the resulting mod JAR under:

```text
build/minecraft-26.4/libs/
```

The same Gradle source tree retains targets for 26.2 and 26.3:

```bash
./gradlew -Pminecraft_version=26.2 build
./gradlew -Pminecraft_version=26.3 build
```

**Note:** These commands show how to select targets, **not** evidence of runtime compatibility with this port. The default `minecraft_version` in `gradle.properties` is still `26.2`; select `26.4` explicitly when building the port. Per-target dependencies are defined in [`gradle/minecraft-versions.gradle`](gradle/minecraft-versions.gradle).

### Minecraft version-specific source

Java, shader, mixin, and access-widener differences use conditional source markers such as `//? if MC_26_3`, `//? if MC_26_4`, `//? else`, and `//? endif` (`#?` for the access widener). `MC_26_3` covers the shared API used by 26.3 and 26.4, while `MC_26_4` selects 26.4-only code. Gradle preprocesses these sections before compilation and packaging.

**Edit the original files under `src/`, not the generated files under `build/`.** Each target has a separate build directory to prevent artifacts from different Minecraft APIs being mixed.

## Installation and Rendering Backend

1. Use a **Minecraft 26.4 Fabric** profile with a compatible Java 25 runtime.
2. Install the matching **Fabric API** and **Sodium** versions; install **Iris** if you want shaders.
3. Place the JAR produced by the 26.4 build in that profile's `mods` directory. Remove other Voxy/Voxyrium JARs from the same profile to avoid duplicate-mod conflicts.
4. Select **Vulkan** as the Minecraft graphics API. In **Voxy → Rendering**, select the **native Vulkan** renderer (the option may be labeled **Native**).
5. Test without shaders first, then enable a compatible shader pack if desired.

The version-specific dependency selections in the table above describe the tested build, not a promise that every newer version will work without changes.

## Rendering Backends

| Backend | Requirements | GPU-driven capabilities | Verification for this 26.4 port |
| --- | --- | --- | --- |
| **OpenGL** | Voxy's native OpenGL requirements | Full native pipeline | Not regression-tested |
| **Vulkan** | Vulkan-capable device/driver; MoltenVK where applicable | Full native pipeline | Tested on Windows 11 / RTX 3060 |
| **Blaze3D** | Minecraft-compatible graphics device | Limited by public Blaze3D API | Not regression-tested |

### Blaze3D Renderer (Experimental)

The Blaze3D backend uses Minecraft's public Blaze3D API rather than issuing direct OpenGL or Vulkan calls. It is intended as a **portable compatibility renderer**, not a replacement for the native GPU-driven backends. Its design targets machines that meet Minecraft's minimum graphics requirements, including older OpenGL 3.3 hardware where supported by the game.

The public API exposed in the original 26.2/26.3 implementation does not provide every capability needed to reproduce the native pipeline:

| GPU feature | Public Blaze3D API (26.2 / 26.3) | Limitation |
| --- | --- | --- |
| Vertex/index/uniform/copy buffers | Available | Usable |
| Indirect command buffers | Partial | One draw command per call |
| Multi-draw indirect | Not exposed | No native multi-draw equivalent |
| GPU-generated draw counts | Not exposed | No indirect-count equivalent |
| Compute shaders | Not exposed | No compute pipeline or dispatch |
| SSBO / storage buffers | Not exposed | No public storage-buffer abstraction |
| Storage images | Not exposed | No public image load/store |
| Explicit GPU synchronization | Not exposed | No programmable compute/storage/indirect barriers |
| GPU-driven Hi-Z traversal | Not fully exposed | Cannot drive the same compute traversal |

Consequently, more work must remain on the CPU and/or be submitted as separate draws. **The above capability analysis concerns the original 26.2/26.3 implementation; Blaze3D behavior on 26.4 was not verified as part of this port.**

## Compatibility Tools and Test Profiles

The scripts in [`scripts/`](scripts/) support compatibility builds, test-profile setup, and dependency management across Voxyrium's Minecraft branches, including older **1.20.x and 1.21.x** targets. They are useful for maintainers working across versions.

**Important:** The current `scripts/Build-CompatibilityMatrix.py` matrix still lists **26.2 and 26.3** for the `dev` branch; **26.4 has not been added to that script's matrix**. For the 26.4 port, use the direct Gradle command shown under [Building](#building). Do not assume that selecting `--versions 26.4` in the compatibility script will work without updating its matrix.

### Getting started

Run the interactive script menu from the repository root:

```text
Windows: scripts\Run-Scripts-Windows.bat
macOS:   scripts/Run-Scripts-macOS.command
Other:   python3 scripts/Run-Scripts.py
```

Python 3 and Git are required. Compilation requires matching JDKs: Java 17 for older 1.20.x targets, Java 21 for newer 1.20.x/1.21.x targets, and Java 25 for 26.x. `InstallJdkVersions.py` can install toolchains used by the compatibility builds. Run an individual script with `--help` for details.

| Script | Purpose |
| --- | --- |
| `Build-CompatibilityMatrix.py` | Build selected version/branch combinations; optionally prepare toolchains, dependencies, and test profiles. |
| `CreateUpdateProfiles.py` | Create or refresh launcher test profiles and their runtime setup. |
| `InstallJdkVersions.py` | Install Java toolchains for compatibility builds. |
| `UpdateProfileDependencies.py` | Update runtime mods and shader packs for prepared profiles. |
| `Find-Latest-Iris-Sodium.py` | Find published compatible Iris/Sodium pairs for 1.21.x; metadata checks are not in-game verification. |
| `Start-MinecraftOffline.py` | Launch prepared `voxy-test-*` profiles without Minecraft account authentication. |
| `ToggleVoxyFromProfiles.py` | Enable or disable Voxy in test profiles; `--dry-run` previews changes. |
| `test_runtime_updater_json_compat.py` | Focused Python unit tests for dependency metadata/profile updating. |

> **Worktree behavior:** `Build-CompatibilityMatrix.py` builds each selected target from a separate Git worktree at the selected branch's committed state. Commit relevant source changes locally before using it; uncommitted or untracked edits in your current working directory are not copied into those worktrees.

For example, a focused build of earlier supported versions can be started with:

```bash
python scripts/Build-CompatibilityMatrix.py --action compile --versions 1.20.1 1.20.6 1.21.1 1.21.11
```

Other scripts can be run directly:

```bash
python scripts/UpdateProfileDependencies.py --versions 1.20.1 1.20.6 1.21.1 1.21.11
python -m unittest scripts/test_runtime_updater_json_compat.py
```

Use `--branches` to choose source branches explicitly, or `--minecraft-directory` / `--profiles-directory` to choose non-default locations. By default, compatibility artifacts and logs go under `compatibility-builds/`, and launcher test profiles live under the Minecraft directory's `voxy-test-profiles/` folder.

**Compilation and metadata tests do not establish in-game compatibility.** Rendering and runtime behavior must be checked by launching the relevant Minecraft/Fabric profile.

## Credits and License

Original project: [MCRcortex/voxy](https://github.com/MCRcortex/voxy).

Native Vulkan support is based on [PR #614](https://github.com/MCRcortex/voxy/pull/614) by `cochcoder`. Additional rendering backends and platform work come from the Voxyrium project and its contributors.

See [LICENSE.md](LICENSE.md) for the existing project license and redistribution restrictions.
