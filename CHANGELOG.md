# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
### Added
- Tamed adult loginars can carry up to four loginar urns, one of which is shown on their head
  - Right-click your loginar with an urn to add it. Sneak and right-click with an empty hand to add, remove, or open its urns. The backpack upgrade is not needed.
  - Look at your loginar while holding an item that is in one of its urns, and it will hold up that urn. Right-click to store the held stack, or sneak and right-click to take more out.
  - If the loginar dies, its urns drop with their contents, and are safe from lava and despawning
  - Urn upgrades do nothing while carried
- Item tag `loginar:loginars_ignore`, for items that loginars will not hold up an urn for
- Advancement for giving an urn to a loginar
### Fixed
- Loginar eggs not following the time of day when hatching. They progress fastest in the late afternoon again, including after sleeping or changing the time.
- Vacuum urns putting items in an empty slot when a later slot has a matching stack with room
- Items being lost when stored in a backpack urn that was moved while it was open. The open urn can no longer be moved.
- Error when pressing the offhand swap key in the backpack urn screen

## [26.4-1.8.0] - 2026-12-22
- Ported to NeoForge 26.4 (requires NeoForge 26.4.0.25-beta+ and Silent Lib 14.0+)
### Added
- Armor for friendly loginars, in copper, iron, gold, diamond, and netherite. Right-click your tamed loginar to equip it, and use shears to remove it.
  - Body armor protects the loginar from rain (but not from being in water). The cloth portion can be dyed, either by crafting or by using dye on a loginar wearing it.
  - Boots for all six tentacles
- Water Walking enchantment for loginar boots, which lets the loginar walk across water
- Modular loginar body armor and boots, made from any Silent Gear material. Only available if Silent Gear 4.5+ is installed.
  - Like other Silent Gear items, they break instead of being destroyed. Broken armor has no armor value and does not protect from rain, and broken boots do not walk on water, until repaired.
- Advancement for equipping a loginar with both body armor and boots
- Tamed loginars can now be bred by feeding them coal, charcoal, or fire charges. One parent lays a loginar egg: on magma, the egg is placed and starts hatching. Anywhere else, it drops as an item.
- Friendly loginars beg when a nearby player is holding food they want
- Friendly loginars have one of three personalities, which changes how they sit and stand
- Friendly loginars' antennae glow pink when they are at low health
- Wild loginars raise their front tentacles as a warning before shooting fireballs
- New loginar animations, including eating, limping, fleeing, guarding a nest, being enraged, and walking on water
### Fixed
- Loginars sinking into lava instead of walking on it
- Crash when starting a dedicated server
- Upgraded loginar urns keeping the name and model of the old urn
- Huge loginar urn recipe not being unlocked in the recipe book

## [26.3-1.7.0] - 2026-12-06
### Added
- Loginar nests. Wild loginars will occasionally lay a nest of 1-5 loginar eggs (only one nest per chunk), making loginar eggs obtainable in survival mode.
  - The nesting loginar stays near its nest and furiously defends it, chasing down players who get too close
  - Right-click a nest to harvest all the eggs, or break it to destroy them. Either one enrages nearby wild loginars for a short time.
  - If the nesting loginar dies, the eggs will die off one at a time until the nest disappears

## [26.3-1.6.1] - 2026-12-04
- Ported to NeoForge 26.3 (requires Silent Lib 13.0+)

## [26.2-1.6.1] - 2026-12-03
- Ported to NeoForge 26.2 (requires Silent Lib 12.0+)

## [26.1.2-1.6.1] - 2026-04-18
### Added
- (Non-functional) Began work on armor for friendly loginars. Not obtainable or usable yet.
### Changed
- Urn coloring now uses the Mixbox algorithm, requiring Silent Lib 11.2.0+

## [26.1-1.6.0] - 2026-03-28
- Ported to NeoForge 26.1

## [1.21.11-1.6.0] - 2026-03-22
- Ported to NeoForge 1.21.11
- Crafting Rework! Some recipes were changed and some new items were added to make crafting multiple loginar urns much easier.
### Added
- Fire flowers, which generate occasionally on the surface. They can be used to craft tiny crystals, but tiny crystals can be obtained other ways as well.
- Crystal crafting items. They come in six sizes, which match up with loginar urn sizes.
  - Tiny crystal can be crafted from fire flowers or small crystals
  - Small crystals can be crafted from loginar antennae, tiny crystals, or "cloned" like others
  - All other crystals have a recipe using the previous crystal (similar to the old urn upgrade recipes), plus a "clone" recipe which is significantly cheaper.
  - The idea behind this change is that getting your first crystal/urn of a given size is difficult, while getting more of the same is easier.
### Changed
- Loginar urns and other container items (lunchbox, gem bag, etc.) now require crystals in place of loginar antennae
- Loginar urns are now upgraded by crafting them with a crystal, rather than the previous, complex recipes.

## [1.21.5-1.5.0] - 2025-08-22
- Ported to NeoForge 1.21.5
### Changed
- Lunch box now selects the best food (avoids overfilling hunger bar) and displays the next food to be eaten when held

## [1.21.1-1.4.7] - 2026-03-17
### Changed
- Increased the size of most urns
  - Tiny and small are the same
  - Medium: 9x3 -> 9x4
  - Large: 9x4 -> 9x6
  - Huge: 9x5 -> 9x9
  - Super: 9x6 -> 12x9

## [1.21.1-1.4.6] - 2025-07-10
### Added
- Missing recipe for the seed bag
- Friendly loginar and loginar egg (incomplete and not yet obtainable in survival mode)

## [1.21.1-1.4.5] - 2025-02-22
### Added
- The seed bag. It stores seeds, carrots, and potatoes by default. Use a filled seed bag to plant things from the bag.

## [1.21.1-1.4.4] - 2025-02-17
### Added
- The wood rack. It collects logs and sticks. Much like the other container items, what it stores can be customized with a tag.
### Changed
- All container items now have the `loginar:filled` model property, which allows their model to be changed when they are not empty. Only the potion pouch and wood rack use this at this time, but the others will be updated eventually.

## [1.21-1.4.3] - 2024-10-05
### Added
- Supplier Urn Upgrade. Loginar urns with this upgrade will replace consumed items (such as a tool or stack of blocks). For example, the urn could contain multiple stacks of planks, and it will replace each stack in your hand as you use them up.
- Advancements
### Fixed
- Keybindings for Backpack and Swapper urns overriding other screens

## [1.21-1.4.2] - 2024-09-15
## Added
- The potion pouch. It stores up to 9 potions and can be used to drink or throw them. It has a half-second cooldown after use to prevent accidental throws.
- A keybinding (default I) to open the first backpack urn in the player's inventory
### Changed
- Increased drop rate for fire pearls
### Fixed
- Loginar dungeons not generating
- Swapper urn screen not showing item tooltips

## [1.21-1.4.1] - 2024-08-04
- IMPORTANT: Please read note for previous version if updating from an earlier Minecraft version!
### Fixed
- Loginars not spawning naturally

## [1.21-1.4.0] - 2024-08-04
- IMPORTANT: **If trying to update a world from an older Minecraft versions, make a backup first!** Try placing any loginar urns on the ground before updating. The block should retain its data, but the item will not.
- Ported to Minecraft 1.21 (Neoforge)
### Added
- A tag for items that cannot be stored inside urns (empty by default)
- Fire Pearl, a rare drop from loginars
- Fire Flinger, an item that throws fireballs
### Changed
- Urns can no longer store shulker boxes and vice versa

## [1.20.4-1.3.0] - 2024-06-18
- Ported to Minecraft 1.20.4

## [1.20.1-1.2.1] - 2023-09-03
### Fixed
- Crash when crafting an urn with a mod gem [#5]

## [1.20.1-1.2.0] - 2023-06-16
- Ported to Minecraft 1.20.1

## [1.19.4-1.2.0] - 2023-05-20
- Ported to Minecraft 1.19.4
### Added
- Gem bag, flower basket, and ore crate. These store and collect specific types of items specified by tags (`loginar:gem_bag_can_store`, `loginar:flower_basket_can_store`, and `loginar:ore_crate_can_store`). If you are familiar with the gem bag and flower basket in Silent's Gems, these work the same way.

## [1.19.3-1.1.0] - 2023-03-26
- Ported to Minecraft 1.19.3

## [1.1.0] - 2023-02-25
### Added
- Lunch box. It stores 9 stacks of food. You can eat straight from it without removing the food first.

## [1.0.0] - 2023-01-29
### Added
- Animations to the loginar model
- Vacuum urn upgrade now works. It pulls nearby items towards a placed urn like a magnet, and stores anything that gets close.
- Italian translation (giok3r)
### Removed
- The unimplemented "hotbar swapper upgrade". It may or may not appear in the mod someday.
### Changed
- Increased loginar base health from 20 to 30

## [0.2.3] - 2022-12-28
### Added
- Loginar urns now display their upgrades in their tooltip
### Fixed
- Crash when pressing the "Swap Urn Items" key when not in a world (main menu, etc.) [#3]
- Applying a second upgrade to an urn with an upgrade breaking all the upgrades [#2]
- Not being able to cook loginar calamari in a furnace
- Keybinding category localization
- Urn menu screens now display the urns actual name in all cases (backpack and swapper menus included)

## [0.2.2] - 2022-12-24
### Changed
- Each loginar urn size now has a unique model. The large urn retains the original model. Collision updated to match new models.

## [0.2.1] - 2022-12-22
### Added
- Item swapper upgrade. By pressing a key (default X), opens a menu that allows the player to swap their held item with a selected item from within the urn. Does not work when holding an urn.

## [0.2.0] - 2022-12-17
### Added
- Urn Upgrades. Craft them with an urn to apply. Urns have limited upgrade slots based on their size.
- Backpack Urn Upgrade. Allows the urn to be opened and used without placing it, like how many backpack mods work.
### Changed
- Urn GUI texture (it's loginar-colored now!)
### Fixed
- Urn items stacking together

## [0.1.7] - 2022-12-10
### Added
- Recipes for large, huge, and super loginar urns
### Fixed
- Some urn recipes not working correctly (failing to upgrade, changing gem color unintentionally) [#1]

## [0.1.6] - 2022-12-03
### Added
- Sound effects for the loginar (idle, hurt, death, and attack) and urns (opening sound)

## [0.1.5] - 2022-11-04
### Fixed
- Being able to store urns inside urns

## [0.1.4] - 2022-10-28
### Added
- A "loginar dungeon" structure that spawns underground below Y 0. Can contain up to three urns with loot in them.

## [0.1.3] - 2022-10-26
### Fixed
- Unable to connect to servers

## [0.1.2] - 2022-10-26
### Changed
- Improved Loginar AI. It now runs from players and fights back occasionally.
- Loginar's antenna lamp now glows in the dark

## [0.1.1] - 2022-10-23
### Added
- Urns can now acquire gem colors from Silent Gear materials (only if Silent Gear is installed)
- Urns can now have their clay parts dyed any color by crafting them with dyes
### Fixed
- Urns not having the correct colors when placed as blocks

## [0.1.0] - 2022-10-21
- First alpha release!
- Loginar mob (missing some AI, but it spawns and drops items)
- Loginar urns (missing upgrades and block colors are incorrect, but they work properly otherwise)
