# Nuclear-Module

## Project and scope

Build a standalone Minecraft 1.12.2 Forge add-on for Precision-Modules. The repository is
[Precision-Modules/Nuclear-Module](https://github.com/Precision-Modules/Nuclear-Module). Do not require Precision-Core, Parallel-Module or IC2.
IC2 rods are explicitly out of scope. For changes to progression or new mechanics, present
the balance implications and get the owner's approval first.

Use `git@github.com:GregTech-Precision/Precision-Core.git`, branch `nuclear-new`,
commit `b3c16e907fad1a72d145f06f4f7f0fe8990df468` for the original game implementation.
Look under `src/main/java/precisioncore/` at `api/capability/impl/ReactorLogic.java`,
`common/metatileentities/multi/nuclear/`, `common/items/behaviors/NuclearFuelBehavior.java`
and `loaders/recipes/multi/AdvancedTurbineRecipes.java`. Preserve the three structure
patterns, per-hatch and global rod controls, heat ramp, fuel wear and dynamic hatch artwork.
The decisions below supersede the old direct-steam reactor, explosion and turbine recipes.
Check permission for redistribution of the source artwork before public release.

## Approved gameplay

| Reactor | Layout (width × depth × height) | Fuel hatches | Highest fuel | Target EU/t |
| --- | --- | ---: | --- | ---: |
| EV | 5 × 5 × 4 | 1 | Uranium | 8,192 |
| LuV | 7 × 7 × 6 | 9 | MOX | 131,072 |
| ZPM | 9 × 9 × 6 | 25 | Naquadah | 524,288 |

Targets are for full load before turbine efficiency. Accept lower-tier fuel. Each fuel
comes in single, dual and quad rods at 25%, 50% and 100% power. Insertion uses ten
steps. At full insertion a fresh rod lasts 100 minutes (120,000 ticks) or 50 minutes
in fast decay. Spent rods go to a GT centrifuge for 25% material recovery. Never
let repacking or recycling restore worn fuel.

1. The reactor only heats coolant. Normal mode uses custom coolant. Fast decay uses
   custom super coolant with double output and double wear. Sodium-potassium was
   considered and dropped. The owner chose custom coolant without specifying which
   mode the power targets apply to. Use normal mode as the working assumption.
2. The Heat Exchanger takes hot coolant and water, returns cold coolant and produces
   GT steam. Hot super coolant gives back super coolant and superheated steam.
   Treat “overheated” as the same grade as “superheated”. Accept distilled water for reuse.
3. The Advanced Heat Exchanger takes 20,480 L superheated steam and 1 L GT helium
   plasma, yielding 20,480 L plasma steam and 1 L helium. Helium is the first recipe.
4. GT turbines handle regular steam. Build separate Superheated Steam and Plasma
   Steam turbine multiblocks. Return 1 L distilled water per 160 L of steam.
   Superheated steam carries 1 EU/L and plasma steam 5 EU/L. The upgrade adds
   81,920 EU, exactly GT's 40 ticks × 2,048 EU/t per L of helium plasma on both
   targets. Preserve this budget and check the whole loop for duplication or free EU.
5. Emergency shutdown must latch on low coolant, missing exchanger water or blocked
   output. Require a manual reset. Check output space before draining inputs, including
   simultaneous outputs into empty tanks. Save trips, heat, insertion and wear across
   reloads. Machines connected only by pipes can signal trouble through backpressure.

## Development

Primary compatibility target is [VoidStudioMC/GregTech](https://github.com/VoidStudioMC/GregTech)
`master` at `17bf427ef7358f87d16a8476dc39205a272f6f86` (2.9.0-voidstudio).
Also support stock GTCEu 2.8.10-beta (CurseForge file 5519022). The sibling
`Parallel-Module` is the build reference. Use one Java 8 source tree with separate jars
because the GT APIs differ, including recipe EU/t parameter types and tank interfaces.
Use Forge texture stitching and the shared legacy GT GUI. VoidStudio also needs ModularUI.

Run from the module root on macOS with Gradle 9.7.1, RFG 2.0.4 and an Azul 8 toolchain.

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
./gradlew build
./gradlew build -PgtDevJar=libs/gregtech-1.12.2-2.9.0-voidstudio-dev.jar
```

The local ignored dev jar was built from the pinned fork with JDK 17 and
`./gradlew jar`. On another checkout copy the resulting `build/libs/*-dev.jar` into
`libs/`. Deliverables go under `build/gtceu/libs/` and `build/voidstudio/libs/`.
Do not distribute the dev dependencies. Verify both builds after API changes.
Compilation alone cannot establish in-game compatibility.

## Handoff

Update this section after meaningful changes. Keep unverified work explicit.

### Implementation as of 2026-12-27

- [x] Default branch `master`, remote `origin`. Main Java package is `com.precision.nuclear`.
  Keep Forge lifecycle in `NuclearModule`, logic in `api/capability/impl`, and content
  in `common`. `NuclearMetaTileEntities` registers IDs 11200–11209. Keep IDs stable for saved worlds.
  The fork requires its own MTE registry before pre-init. Only that build includes
  `src/voidstudio/java/com/precision/nuclear/VoidStudioRegistry.java`.
- [x] `NuclearReactor` uses the three source layouts. `FuelHatch` handles insertion
  and worn/spent items. `ReactorLogic` accumulates fractional coolant and caps warm-up
  at 1,200 ticks. Lower-tier rods halve power per tier. These are initial tuning
  choices. An empty slot contributes zero and a higher-tier rod trips the controller.
- [x] `NuclearFluids`, `ProcessHatch`, `HeatExchanger`, `SteamTurbine` and `SteamBalance`
  implement the two coolant loops, both exchangers, two turbines and shutdown.
  Both exchangers and both turbines need rebuilding in older saves (see README).
  The large ports use GT's fluid hatches with 2,000,000,000 L capacity and accept
  general fluids. Each exchanger reserves two distinct output tanks. Trips are local.
  A water shortage trips the exchanger. The reactor stops when coolant runs out or
  its output fills. A full dynamo pauses generation.
- [x] `NuclearRecipeLoader` registers machine-specific assembler recipes, coolant
  mixing and fuel recycling. Keep English and Russian keys in sync under
  `src/main/resources/assets/nuclear-module` alongside the ported artwork.
  See README.md for the operating sequence.
- [x] Both targets compiled and loaded through Forge and JEI. Five JUnit tests
  per target cover steady-state power, fuel tiers, insertion, wear, warm-up,
  cooldown, reset and plasma accounting. Full-life energy equality was tested
  starting at operating temperature. Cold starts spend part of the fuel warming up.

### Integration verification

Run the two `-PplantSmoke runClient` commands in README.md. Each creates a fresh
flat world on the integrated server, builds the GT preview layouts with process
hatches and a ZPM dynamo for each turbine, then exits. The Gradle task checks for
a success marker. Keep the test mod in `src/smoke` and out of production jars.
Keep `run/gtceu` and `run/voidstudio` separate because the worldgen settings differ.

- [x] Form all seven multiblocks. Check reactor hatch counts, normal and fast
  coolant production, low coolant shutdown, wear and insertion after an NBT round
  trip, spent rod extraction and rejection, and assembler and recycling recipes.
- [x] Check exchanger inputs and outputs, helium recovery, turbine energy stored
  in the dynamo, distilled water return, low water shutdown, reset and a blocked
  second output. Use direct tank transfers and explicit controller ticks.
- [x] Check JEI categories, catalysts and layout creation for all nine fluid recipes
  in `integration/jei`. Verify the ten controller and hatch crafts and all nine rods.
- [ ] Manually check GUI controls, JEI presentation, hatch and rotor rendering,
  connected pipes under load, chunk unloading, inventory drops and disk reload.
- [ ] Check a dedicated server and remote client synchronization. The integrated
  server checks do not establish multiplayer behavior or long-term pack balance.
