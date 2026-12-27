# Spec: Loginars carry urns

First release of the loginar storage helper. Target: **26.4-1.9.0** on `master`, then a port to 1.21.1.

Status: design settled. Everything in the build order is implemented on 26.4. The 1.21.1 port is not started.

## 1. Summary

A tamed loginar can carry up to four loginar urns. When its owner looks at it while holding an item that is already in one of those urns, the loginar lifts that urn up. Right-clicking stores the held stack, and sneaking and right-clicking takes more of the item out.

### In this release

- Four urn slots on every tamed adult loginar, free to use from the moment it is tamed
- A screen to add, remove and open carried urns
- One carried urn rendered at a time
- Presenting, depositing and withdrawing
- Urns drop safely when the loginar dies
- A fix for urns filling an empty slot before a matching partial stack

### Not in this release

- Urn upgrades working while carried. Upgrades stay in the urn but do nothing until it is placed or taken back.
- The Sorter upgrade, assigning a loginar to a home, sorting, unloading and fetching
- Loginars picking up items from the ground

## 2. The main rule

> **If the loginar is lifting an urn, your click goes to the urn. Otherwise, everything works as it does now.**

The player can always see what a click will do. This matters because right-click already heals, breeds, dyes, equips armor and toggles sitting.

It also decides the food conflict. `wantsFood()` is true for nearly every healthy adult, because a loginar that can breed counts as wanting food. If feeding always won, a carried urn could almost never accept coal or charcoal. So:

| Holding food (coal, charcoal, fire charge) | Result |
|---|---|
| Loginar is hurt | Never presents. The click heals it. |
| Healthy, and a carried urn contains that item | Presents. The click deposits. |
| Healthy, and no carried urn contains it | Breeds, as now |

The same applies to dye: it goes into the urn if the urn is lifted, and onto the armor if not. To breed or dye with an item that is in a carried urn, take that urn out first.

## 3. Controls

All of these require the owner, a tamed adult loginar and the **main hand**. The offhand never triggers an urn action. Checks run in this order, and the first match wins:

| # | Condition | Result |
|---|---|---|
| 1 | Presenting, not sneaking | Deposit the held stack |
| 2 | Presenting, sneaking | Withdraw |
| 3 | Holding an urn | Add it to the first free slot. If all four are full, show a message. |
| 4 | Sneaking with an empty hand | Open the loginar's urn screen |
| 5 | Within the grace period (below) | Do nothing |
| 6 | Anything else | Existing behavior, unchanged |

**Grace period.** Depositing a whole stack empties the player's hand, so the next click of a quick double-click, or of holding the button down, would make the loginar sit. For 10 ticks after a deposit or withdrawal, clicks that would reach rows 4 to 6 are ignored. Each ignored click restarts the timer, because holding right-click repeats faster than that.

The game handles leads, name tags and shears before `mobInteract`, unless they have nothing to do. Section 4 keeps the loginar from presenting for any of them.

## 4. Presenting

### Starts when all of these are true

- The loginar is tamed, an adult and alive, and has no attack target
- The owner is within 5 blocks, is not a spectator, and has line of sight
- The owner's look direction hits the loginar's bounding box, inflated by 0.3 blocks
- The owner's main hand item can be stored (`UrnHelper.canUrnStore`) and is not in the tag `loginar:loginars_ignore`
- The item is not food while the loginar is hurt
- At least one carried urn contains the item

"Contains" means the same item **and** the same components (`ItemStack.isSameItemSameComponents`), so it agrees with what can stack. Holding a Potion of Healing finds healing potions, not any potion. Damaged tools rarely match, and are moved through the screen instead.

The 5 block range is longer than the player's reach, so the urn is usually up before the player can click.

New item tag `loginar:loginars_ignore`: shears (`#c:tools/shear`), leads and name tags. Pack makers can add to it.

### Stops when

- The held item changes to something that does not match: immediately
- The owner looks away or moves out of range: after 10 ticks, so the urn does not flicker
- The loginar gets a target, dies, or loses the matching urn: immediately

### Which urn is presented

1. An urn with a partial stack of the item
2. Otherwise, an urn with the item and an empty slot
3. Otherwise, any urn with the item. It is full, but withdrawing still works.

Ties go to the lowest slot. The choice is made again after every deposit or withdrawal.

### Behavior

- Works while sitting. The loginar stays seated.
- While presenting, or while its owner has its urn screen open, the loginar stops walking and looks at the owner. Following and wandering resume afterward. It keeps moving if it is in water, which hurts it.
- Presenting replaces begging when both apply.
- The server decides all of this. A click uses the item actually held at that moment, not a remembered match.

## 5. Depositing and withdrawing

### Deposit

1. Insert into the presented urn: fill partial stacks first, then empty slots.
2. If some is left, repeat for other carried urns that already contain the item.
3. Never put it in an urn that does not contain the item. Whatever is left stays in the player's hand.

### Withdraw

Moves up to one full stack of the item per click:

1. Top up the held stack to its maximum size.
2. If the held stack was already full, put up to one more stack in the player's inventory instead.
3. Take from the presented urn first, smallest stacks first, then from other carried urns.
4. Never drop items on the ground. Items that do not fit stay in the urn.

The player must be holding at least one of the item. With an empty hand, they use the screen.

Neither works while the player has a menu open, since an open urn menu must not have its contents changed. Depositing a whole stack does not count as using up the item, so supplier urns do not refill the hand.

### Feedback

| Event | Sound | Action bar |
|---|---|---|
| Deposit | Bundle insert | `Stored 64 Cobblestone (312 carried)` |
| Withdraw | Bundle remove | `Took 64 Cobblestone (248 carried)` |
| No room to deposit | Bundle insert fail | `No room for Cobblestone` |
| No room to withdraw | Bundle insert fail | `Your inventory is full` |
| Urn added | `URN_LID` | none |
| All slots full | none | `This loginar can't carry any more urns` |
| Urn with an unopened loot table | none | `Loginars can't carry urns that have never been opened` |

"Carried" is the total across all of this loginar's urns.

## 6. Urn screen

Opened by sneaking and right-clicking with an empty hand.

- Four urn slots in a row, each with an **Open** button below it. The button is disabled if the slot is empty.
- The player's inventory below. Shift-clicking an urn moves it in or out.
- Slots accept loginar urns only, one per slot.
- Urns with an unopened loot table (the `???????` dungeon urns) are refused, both here and by right-click. Their contents have not been generated, and must be opened as a block first.
- **Open** shows the existing urn inventory screen for that urn. No Backpack upgrade is needed.

Layout: 176 x 148, slots at x = 26, 62, 98, 134 and y = 20, 32 x 14 buttons centered below them at y = 38, player inventory at y = 66, hotbar at y = 124. New texture: `textures/gui/carried_urns.png`.

The screen closes if the loginar dies, unloads, stops being owned by the player, or is more than 8 blocks away. The opened urn's screen also closes if that urn is no longer in that slot.

This is how a new item is stored for the first time, since no urn matches it yet.

## 7. Appearance

**One urn is visible**, riding on top of the loginar's head like a water jar. This keeps it clear of the armor and all six tentacles, and works in the sitting poses.

- Normally it shows the last urn used: added, opened, deposited to or withdrawn from. If that urn is removed, it shows the first remaining one.
- While presenting, it shows the presented urn.
- It uses the urn's real model and its clay and gem colors.

**Presenting animation**, 6 ticks each way: the urn tips forward about 25 degrees and rises 2 pixels, while the front tentacles reach forward as in the begging pose, without the pawing. When sitting, only the urn moves.

Scale 0.6, centered on the head and 2 pixels toward the back. Checked in game: no urn size clips the antennae. Name tags move up to stay above the urn.

**Antenna color:** new state `FRIENDLY_PRESENTING`, pale gold (`0xFFF2B0`), no pulse. Priority: hurt, combat, presenting, begging, idle.

## 8. Item safety

- **Death:** all carried urns drop with their contents, colors and upgrades. They drop even when the `doMobLoot` rule (or its current name) is off, as equipment does.
- **Lava:** loginars walk on lava, so they often die over it. Urns dropped this way are invulnerable and do not despawn. Up to 432 stacks is too much to lose to one accident. Falling into the void still destroys them.
- **Saving:** urns are saved with the loginar, so they survive unloading, restarting and changing dimension.
- **Duplication:** when an urn leaves the loginar for any reason, clear the slot first and hand out a copy. Any open menu then fails its validity check.
- **Other players:** only the owner can use the urns. Others can still get them by killing the loginar, as with a donkey's chest.

## 9. Implementation

### New files

| File | Purpose |
|---|---|
| `entity/CarriedUrns.java` | The four slots, last used slot, matching, deposit, withdraw, save and load. No player input or rendering, so it is easy to test. |
| `entity/ai/goal/LoginarPresentUrnGoal.java` | Stops and looks at the owner while presenting or while the screen is open |
| `entity/CarriedUrnsMenu.java` | Menu for the four slots |
| `entity/CarriedUrnMenu.java` | Server-side subclass of `LoginarUrnBackpackMenu` with a real `stillValid` check |
| `client/CarriedUrnsScreen.java` | Screen for `CarriedUrnsMenu` |
| `client/renderer/layers/LoginarUrnLayer.java` | Draws the visible urn |

### `UrnHelper`

Add two methods that work on a plain slot list, so placed and carried urns share them:

```java
/** Fills matching stacks, then empty slots. Shrinks the given stack. Returns the amount inserted. */
static int insert(NonNullList<ItemStack> slots, ItemStack stack)

/** Takes up to max items matching the template, smallest stacks first. Returns the amount taken. */
static int extract(NonNullList<ItemStack> slots, ItemStack template, int max)
```

`insert` returns 0 if `canUrnStore` is false. `tryAddItem` becomes a call to `insert` that returns whether anything moved. This fixes the current bug, where the first empty slot is used even if a matching partial stack comes later. Vacuum urns get the fix too.

### `FriendlyLoginar`

- Holds a `CarriedUrns`. Changes to an urn go through its `CONTAINED_ITEMS` component, using the existing `getItemsMutableCopy` pattern.
- New synced data:
  - `DATA_VISIBLE_URN`: an `ItemStack` with **only** the urn type and its two colors. Never sync the contents this way, since every nearby player would receive up to 108 stacks on each change.
  - `DATA_PRESENTING`: boolean
- Saves the slots as `CarriedUrns` with `UrnHelper.saveAllItems`, and the last used slot as `LastUsedUrn`. Missing data loads as empty, so existing loginars need no migration.
- Presenting is evaluated in `customServerAiStep`, before the antenna state is chosen. Check the cheap conditions first. Cache the matching result, and search again only when the held item or an urn's contents component changes.
- `mobInteract` handles the rows in section 3 at the top of the server-side branch. The client-side result does not change.
- Override `dropEquipment` to drop the urns.

### Goals

`LoginarPresentUrnGoal` has priority 3 and only the `LOOK` flag, and stops navigation each tick. It must not use `MOVE`, because `SitWhenOrderedToGoal` holds that flag, which would stop a sitting loginar from looking at its owner. `LoginarFollowOwnerGoal` must not start or continue while the loginar is attending to its owner, or it would keep making new paths. Holding `LOOK` at priority 3 already blocks begging.

### Menus

- `CarriedUrnsMenu` is a new entry in `LsMenuTypes`. The client side uses a plain four-slot container, so no extra data is sent.
- **Open** uses `clickMenuButton` with IDs 0 to 3, so no new network payload is needed. The server checks the ID and the slot.
- `CarriedUrnMenu` reuses the `LOGINAR_URN_BACKPACK` menu type and screen, so it needs no client code. The urn is not in the player's inventory, so its slot is sent as -1. `stillValid` checks that the loginar is alive, owned by the player and within 8 blocks, and that the slot still holds the same `ItemStack` instance.

### Rendering

- Add `LoginarUrnLayer` only in `FriendlyLoginarRenderer`.
- `LoginarRenderState` gets the urn's item render state and `presentAmount`. `LoginarAnimationTracker.tick` gets a `presenting` argument, which wild loginars pass as false.
- `LoginarModel` needs a method that applies the body's transform to a `PoseStack`, so the urn follows bobbing, sitting and hopping.
- Add `FRIENDLY_PRESENTING` at the end of `LoginarAntennaState`, since states are synced by ordinal.

### Data generation

- Tag `loginar:loginars_ignore`
- Language entries for the messages, screen title and button
- Advancement `urn_carrier`, child of `root`: "Tentacle Support". Granted by a custom trigger, `loginar:gave_urn_to_loginar`, when the loginar takes an urn by right-click or through its screen.

### Constants

No config, since the mod has none. In `CarriedUrns` or `FriendlyLoginar`: 4 slots, 5 block presenting range, 10 tick look-away delay, 10 tick grace period, 8 block menu range.

## 10. Tests

Game tests, added next to `LsGameTests`:

| Test | Checks |
|---|---|
| `urn_insert_merges_first` | A partial stack after an empty slot is filled first |
| `urn_insert_overflow` | Fills several stacks, and returns the right remainder |
| `urn_extract` | Takes smallest stacks first, and respects the maximum |
| `carried_urn_adding` | Owner only, adults only, four at most, loot table urns refused |
| `carried_urn_presenting` | Starts on a match, not for ignored items or other components, works while sitting |
| `carried_urn_presenting_food` | Hurt loginar heals; healthy loginar deposits stored coal; breeds if coal is not stored |
| `carried_urn_deposit` | Spreads to matching urns only, and the remainder stays in hand |
| `carried_urn_withdraw` | Tops up the hand, then the inventory; a full inventory loses nothing |
| `carried_urn_deposit_ignores_supplier` | A supplier urn does not refill the hand after a deposit |
| `carried_urn_holds_still` | Stops walking while presenting or while a screen is open |
| `carried_urn_grace_period` | Clicking again after a deposit does not make it sit |
| `carried_urn_advancement` | Granted by both ways of adding an urn, not when the urn is refused |
| `carried_urn_save_load` | Contents, colors, upgrades and last used slot survive |
| `carried_urn_death_drops` | Drops every urn intact, once, and they survive lava |
| `carried_urn_menu_validity` | Menus become invalid on death, removal and distance |

Tests that move items should also check that the total number of items is unchanged.

Check by hand:

- Every urn size with each armor type, personality and sitting pose
- Antennae clipping, and the presenting animation while walking up to the loginar
- Two players near the same loginar, and a dedicated server
- That accidental deposits while building are rare. If not, shorten the range or require a longer look.

## 11. Build order

1. `UrnHelper` insert and extract, with tests. This can ship by itself as a fix.
2. `CarriedUrns`, saving, death drops, adding by right-click
3. Both menus and the screen
4. The visible urn
5. Presenting, depositing, withdrawing, animation and antenna color
6. Advancement, language, changelog, README and store pages

After step 3 the feature works without any presenting. After step 5 it is complete.

## 12. Porting to 1.21.1

That branch already has begging, antenna states, the animation tracker and game tests, so most entity code should carry over. Expected differences:

- No entity render states, so the layer reads from the entity
- `CompoundTag` saving instead of `ValueInput` and `ValueOutput`
- Different item component and menu slot helpers
- The bundle insert fail sound may not exist there. Use the insert sound at a lower pitch.

## 13. Decisions

Settled on 2026-12-25:

1. **Four slots:** all four are available from the moment the loginar is tamed. None are earned.
2. **Visible urn:** it rides on the loginar's head.
3. **Opening carried urns:** no Backpack upgrade is needed, since the loginar has to be nearby.

## To confirm when implementing

The spec was written without the Minecraft 26.4 sources. Checked since then:

- Name tags and spawn eggs are handled before `mobInteract`.
- `dropEquipment` runs even when mob loot is disabled.
- `setPermanentlyInvulnerable` and `setUnlimitedLifetime` keep a dropped item safe in lava. A game test covers this.
- Leads and shears are also handled before `mobInteract`. Shears reach it if there is no armor or leash to remove, so `loginars_ignore` is needed.
