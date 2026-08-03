<img src="https://www.ryanliptak.com/images/appleskin.png" width="32" /> AppleSkin — Forge 1.21.1 port
===========

An unofficial [Forge](https://files.minecraftforge.net/) port of
[AppleSkin](https://github.com/squeek502/AppleSkin) for Minecraft 1.21.1.

Upstream AppleSkin dropped Forge after 1.20.1 and ships only NeoForge and Fabric
builds for 1.21.x. This branch exists because **OptiFine only runs on Forge**, so
a Forge build is the only way to use AppleSkin alongside it.

Ported from the upstream `1.21-neoforge` branch. AppleSkin is public domain
([The Unlicense](LICENSE)), so this port carries no additional restrictions.

### Features

Unchanged from upstream:

* Adds food value information to tooltips
* Adds a visualization of saturation and exhaustion to the HUD
* Adds a visualization of potential hunger/saturation restored while holding food
* Adds a visualization of potential health restored while holding food
* Adds hunger/saturation/exhaustion info to the debug overlay (F3)
* Syncs the value of saturation and exhaustion to the client

---

### Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Forge | **52.0.26** |
| Java | 21 |

The Forge version is pinned in `gradle.properties` and **should not be bumped
casually**. Two reasons:

1. OptiFine builds declare compatibility against a specific Forge build, and the
   whole point of this port is running alongside OptiFine.
2. Forge 52.0.26 does not contain the GUI-layer API (`AddGuiOverlayLayersEvent`,
   `ForgeLayeredDraw`) that later 52.x builds added. The HUD code here does not
   use it, but the reverse also holds: do not assume APIs visible on the
   MinecraftForge `1.21.1` GitHub branch exist in this build. Check the actual
   jar, for example with `javap -p -cp <mapped forge jar> net.minecraft.client.gui.Gui`.

---

### Differences from the NeoForge build

These are behavioural or API differences a user or a dependent mod may notice.

**No in-game config screen.** NeoForge provides a generated `ConfigurationScreen`;
Forge has no equivalent. Settings still work — edit
`config/appleskin-client.toml`.

**HUD overlays are driven by a Mixin.** The NeoForge build registers four GUI
layers against `VanillaGuiLayers.PLAYER_HEALTH` / `FOOD_LEVEL` and reads icon
offsets from NeoForge's patched `gui.leftHeight` / `gui.rightHeight`. None of
that exists on Forge: the `net.minecraftforge.client.gui.overlay` package is
absent from 52.0.26, and vanilla `Gui` has no left/right height fields at all.
Instead, `squeek.appleskin.mixin.GuiMixin` injects into `Gui#renderHearts`,
`Gui#renderFood` and `Gui#renderPlayerHealth`. Those vanilla methods receive the
y coordinate they are about to draw at, which is exactly the offset the overlays
need, so no layout is being reimplemented or guessed at.

**Cancellable API events use Forge's annotation.** Forge's event bus expresses
cancellability with `@Cancelable` rather than NeoForge's `ICancellableEvent`
interface. Listener code is unaffected — `isCanceled()` / `setCanceled()` are
identical — but the event classes are not binary-compatible with the NeoForge
build, so a mod compiled against the NeoForge AppleSkin API will not work here.

**Per-entity food properties are gone.** `FoodHelper` reads the vanilla
`DataComponents.FOOD` component, because NeoForge's
`ItemStack#getFoodProperties(LivingEntity)` is an `IItemStackExtension` method
with no Forge counterpart. Mods that want to alter displayed values can still do
so through `FoodValuesEvent`.

---

### Building

1. Clone the repository
2. Run `gradlew build`

The jar lands in `build/libs/`.

To give the build a version number, use `gradlew build -Pversion=<version>`
instead (example: `gradlew build -Pversion=1.0.0`).

Toolchain notes, since this is easy to get wrong:

* This uses **ForgeGradle 6** with the **Gradle 8.12** wrapper.
* Do not switch to ForgeGradle 7. It is not published to the Forge maven at all
  (`ForgeGradle/maven-metadata.xml` tops out at 6.0.54), it requires Gradle
  >= 9.3.0, and it then fails on Gradle 9.6.1 with
  `JvmVendorSpec does not have member field IBM_SEMERU`.

---

### For Mod Developers

> Note: These instructions are Forge-specific, and this is an unofficial port.
> For NeoForge or Fabric, use upstream AppleSkin and see the relevant branch there.

This port is not published to a Maven repository. To compile against its API,
build it locally and depend on the generated `:api` jar, or just copy the
`squeek.appleskin.api.event` package into your own project.

Once you are compiling against the AppleSkin API, create an event handler and
only register it when `appleskin` is loaded. In your `@Mod` annotated class:

```java
private void clientInit(final FMLClientSetupEvent event) {
    if (ModList.get().isLoaded("appleskin")) {
        MinecraftForge.EVENT_BUS.register(new AppleSkinEventHandler());
    }
}
```

and the `AppleSkinEventHandler` class:

```java
public class AppleSkinEventHandler
{
	@SubscribeEvent
	public void onPreTooltipEvent(TooltipOverlayEvent.Pre event) {
		// hide the tooltip for regular apples
		if (event.itemStack.getItem() == Items.APPLE) {
			event.setCanceled(true);
		}
	}
}
```

(see the `squeek.appleskin.api.event` package for all the possible events that
can be registered)
