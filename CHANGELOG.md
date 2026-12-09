# Changelog

## 17.0.2+26.3-fabric.4

- Fix curios UI and slots disappearing after changing dimension. Fabric API's attachment
  module transfers all attachments from the old client `LocalPlayer` to the recreated one
  on respawn (dimension changes keep non-persistent attachments), so the transferred
  `CurioInventory` still referenced the discarded player instance.
  `CuriosCapability.getInventory` then returned `null` (owner mismatch) forever, the
  client rejected every `SyncCurios` packet and the menu was built without slot data.
  The inventory is now rebound to the new entity instance instead of returning `null`.

## 17.0.2+26.3-fabric.3

- Fix curios being thrown into the world when clicking a slot / opening the menu:
  `syncPlayerData` no longer calls `loadDatapacks()` (`loadInventoryConfiguration`).
  That rebuild drops any stack failing validation into the world, and it was running
  on every join, menu open and client resync. Configuration is now rebuilt only when
  datapacks actually reload (`SYNC_DATA_PACK_CONTENTS` with `joined == false`), matching
  upstream. Ordinary syncs just send slot/inventory packets.

## 17.0.2+26.3-fabric.2

- Fix slot serialization: empty slots are now written with `ItemStack.OPTIONAL_CODEC`
  instead of `ItemStack.CODEC`, which rejected `0 minecraft:air` and compacted the
  `Items` list (causing items to shift slots or appear missing after sync/reload).
- Add a client-driven sync request (`curios:request_sync`) and a delayed initial
  sync after join so the client reliably receives slot data before building the GUI.
- Sync slot data/inventory immediately before opening the Curios menu.
- Copy the full curio inventory (sizes, modifiers, stacks) on respawn/dimension
  change instead of only stacks.
- Drop the crafting-grid contents on menu close instead of vanilla
  `clearContainer` / `placeItemBackInInventory` (StackPlus safety).
- Share one container per curio stack handler so dragging/quick-craft works across slots.

## 17.0.2+26.3-fabric.1

- Fabric port based on Curios 17.0.2+26.3 (NeoForge 26.3.0.97).
- NeoForge capabilities replaced with direct lookups and Fabric data attachments.
- NeoForge event bus replaced with Fabric events / targeted mixins.
- NeoForge payload registrar replaced with `PayloadTypeRegistry`.
- NeoForge `ModConfigSpec` replaced with a JSON config.
- NeoForge render-state modifiers replaced with a Fabric render layer + render state data keys.
