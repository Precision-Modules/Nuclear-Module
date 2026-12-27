# Precision Modules — Nuclear

Minecraft 1.12.2 Forge add-on for stock GTCEu 2.8.10-beta and VoidStudioMC GregTech
2.9.0-voidstudio. Install the matching Nuclear-Module jar alongside GregTech,
CodeChickenLib and MixinBooter 10.2 or later. The VoidStudio fork also needs
ModularUI 3.1.5. Use one target per instance. IC2 is unsupported.

## Upgrading an existing plant

Rebuild both heat exchangers and both custom turbines using the new JEI previews.
Reactor layouts and machine IDs are unchanged. Dimensions are width × depth × height.

| Machine | Size | Internal components |
| --- | --- | --- |
| EV Heat Exchanger | 3 × 3 × 5 | Titanium pipe casings |
| ZPM Advanced Heat Exchanger | 5 × 5 × 5 | Tungstensteel pipe and robust tungstensteel casings |
| LuV Superheated Steam Turbine | 3 × 5 × 3 | Titanium gearboxes and turbine casings |
| ZPM Plasma Steam Turbine | 5 × 7 × 3 | Tungstensteel gearboxes and turbine casings |

## Starting a plant

1. Use JEI to look up the assembler recipes and controller structure previews.
   Look up coolant or steam uses in JEI to see fluid ratios and compatible machines.
   The EV, LuV and ZPM reactors have 1, 9 and 25 fuel hatch positions respectively.
   Supply maintenance hatches if enabled in GregTech.
2. Mix reactor coolant from graphite dust and distilled water using circuit 14.
   For fast decay, mix that coolant with helium and tungsten dust using circuit 15.
   Route cold coolant to a reactor input and hot coolant to a Heat Exchanger.
3. Feed the exchanger water or distilled water on a second input. Provide separate
   outputs for steam and returned coolant. Pipe coolant back to the reactor.
4. Route normal steam to a GregTech steam turbine. Route superheated steam to the
   Superheated Steam Turbine or upgrade it in the Advanced Heat Exchanger with
   helium plasma. Send plasma steam to the Plasma Steam Turbine. Return distilled
   water to the exchanger. Provide an output for recovered helium.
5. Insert rods in the top hatches. Select the mode while stopped, lower rods with
   the down arrow, then enable the reactor. Shift-click an arrow for all ten steps.
   The controller adjusts all hatches together. Each hatch can also be adjusted
   individually. Warm-up takes 60 seconds at 20 TPS.
6. Correct low coolant, missing water or blocked output before pressing Reset on the
   affected controller. Re-enable a tripped reactor manually. Move spent rods to a
   centrifuge to recover one dust per cell.

| Reactor | Best fuel | Normal EU/t | Fast EU/t | Peak coolant L/t |
| --- | --- | ---: | ---: | ---: |
| EV | Uranium | 8,192 | 16,384 | 103 |
| LuV | MOX | 131,072 | 262,144 | 1,639 |
| ZPM | Naquadah | 524,288 | 1,048,576 | 6,554 |

These are fully warmed thermal equivalents with every slot holding a fully inserted
quad rod. Actual EU depends on turbine throughput, dynamo and fluid transfer. A single
rod gives 25% and a dual gives 50%. Each fuel tier below the reactor halves power.
At full insertion rods last 100 minutes in normal mode and 50 in fast mode.

Each litre of hot coolant and one litre of water produce 160 L steam and one litre
of cold coolant. Super coolant yields superheated steam at 1 EU/L. The advanced
exchanger combines 20,480 L superheated steam and 1 L helium plasma into 20,480 L
plasma steam at 5 EU/L and 1 L helium. Each custom turbine processes whole units
of 160 L, returning 1 L distilled water per unit. A full dynamo pauses generation.

## Development

See [AGENTS.md](AGENTS.md) for pinned sources, build commands, and verification status.
Use the same Gradle options with `runClient` for local testing. The two targets use
separate game directories. Install the jar without a `-dev` or `-sources` suffix.

### Integration checks

Run these from the repository root with a graphical desktop. The second command
requires the VoidStudio development jar described in [AGENTS.md](AGENTS.md).

```sh
./gradlew -PplantSmoke runClient
./gradlew -PplantSmoke runClient -PgtDevJar=libs/gregtech-1.12.2-2.9.0-voidstudio-dev.jar
```

Each command launches Minecraft, creates a new flat world named `NuclearSmoke-<uuid>`,
assembles the seven multiblocks from their previews and runs assertions on the
integrated server. It also checks JEI catalysts and builds all nine fluid recipe
layouts. Run `clean` with the same target flags after moving test packages to avoid
stale Forge mod classes. The client closes automatically. A missing success marker fails
the Gradle task. Test saves stay under the target's ignored `run/` directory.
The checks use direct tank transfers and controller ticks. They do not drive GUI
buttons or simulate a pipe network. Normal builds exclude the test mod.

The reactor layouts, controls and artwork are adapted from
[Precision-Core, nuclear-new](https://github.com/GregTech-Precision/Precision-Core/tree/b3c16e907fad1a72d145f06f4f7f0fe8990df468).
