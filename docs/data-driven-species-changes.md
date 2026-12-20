# Data-driven species changes

Gravel's Extended Battles 2.0 lets a data pack change existing Pokémon without replacing their species files: their typing, abilities, drops, pre-evolution, evolutions and moves. Gravelmon uses this for its own changes to vanilla Pokémon, and any data pack can use it too.

- [How it works](#how-it-works)
- [Type changes](#type-changes) (`type_changes`)
- [Ability changes](#ability-changes) (`ability_changes`)
- [Drop changes](#drop-changes) (`drop_changes`)
- [Pre-evolution changes](#pre-evolution-changes) (`pre_evolution_changes`)
- [Additional evolutions](#additional-evolutions) (`additional_evolutions`)
- [Move additions](#move-additions) (`move_additions`)
- [Move substitutions](#move-substitutions) (`move_substitutions`)
- [Troubleshooting](#troubleshooting)

## How it works

Each change is one JSON file in a data pack:

```
data/<namespace>/<kind>/<any name>.json
```

| Kind | Folder | What it does |
| --- | --- | --- |
| Type changes | `type_changes` | Changes, adds or removes one type |
| Ability changes | `ability_changes` | Replaces the abilities |
| Drop changes | `drop_changes` | Replaces the drops |
| Pre-evolution changes | `pre_evolution_changes` | Sets what the Pokémon evolves from |
| Additional evolutions | `additional_evolutions` | Adds evolutions |
| Move additions | `move_additions` | Adds moves to the learnset |
| Move substitutions | `move_substitutions` | Swaps a move for another in every learnset and in the TMs, when a type is turned on |

**The recipient.** Every change except move substitutions names the Pokémon it is for in `recipient`, written as a Pokémon properties string, the way you would in a command: `"raichu"` for the Pokémon, `"raichu alolan"` for one of its forms. A change to a form changes only that form; a change to the base form changes the species.

**When changes are applied.** The files are read whenever data packs load, and applied once all Pokémon are loaded: when a world loads, and again after `/reload`. Applying them that late means a recipient, an evolution's `result` or a `preEvolution` always finds its Pokémon.

**What is skipped.**

- A change whose recipient is not in the game (left out of the Pokémon selection, banned, or misspelled) is skipped.
- A file that cannot be read or parsed is skipped with an error in the log that names it. The other files still apply, so one mistake never stops a world from loading.

Use your own namespace (`data/mypack/...`) and clear file names (`raichu_alolan.json`), so your files do not clash with Gravelmon's.

## Type changes

Folder: `type_changes`. Changes one of a Pokémon's types.

```json
{
  "recipient": "raichu alolan",
  "from": "psychic",
  "to": "cosmic"
}
```

| Field | | |
| --- | --- | --- |
| `recipient` | required | The Pokémon or form |
| `to` | required | The new type, or `null` to remove the secondary type (only with `"slot": "secondary"`) |
| `from` | optional | The type to change: the one the Pokémon has now |
| `slot` | optional | `"primary"` or `"secondary"`: the type to change, whatever it is. Takes precedence over `from` |

Which type is changed:

- with `slot`: the type in that slot;
- with `from`: the type that matches it (above, Psychic becomes Cosmic). If the Pokémon does not have that type, nothing changes;
- with neither: the missing secondary type is added, so a single-type Pokémon becomes dual-type.

Remove a secondary type:

```json
{ "recipient": "charizard", "slot": "secondary", "to": null }
```

`to` must be one of the config's `implementedTypes`, otherwise the change is skipped. By default that list has all 31 types: the 18 vanilla types and `cosmic`, `crystal`, `digital`, `light`, `nuclear`, `plastic`, `mystery`, `shadow`, `slime`, `sound`, `wind`, `eldritch` and `blood`.

## Ability changes

Folder: `ability_changes`. **Replaces** all of a Pokémon's abilities. `abilities` is written exactly as in a species file; `h:` marks the hidden ability.

```json
{
  "recipient": "pikachu",
  "abilities": ["static", "h:lightningrod"]
}
```

## Drop changes

Folder: `drop_changes`. **Replaces** a Pokémon's drops. `drops` is written exactly as in a species file.

```json
{
  "recipient": "cubone",
  "drops": {
    "amount": 1,
    "entries": [
      { "item": "minecraft:bone", "quantityRange": "1-2", "percentage": 50.0 }
    ]
  }
}
```

## Pre-evolution changes

Folder: `pre_evolution_changes`. Sets what a Pokémon evolves from, written exactly as in a species file.

```json
{
  "recipient": "abomasnow",
  "preEvolution": "snover"
}
```

## Additional evolutions

Folder: `additional_evolutions`. **Adds** evolutions to a Pokémon; the evolutions it already has stay. Each entry of `evolutions` is written exactly as in a species file, so every evolution variant and requirement Cobblemon supports works here.

```json
{
  "recipient": "eevee",
  "evolutions": [
    {
      "id": "eevee_sylveon_moonstone",
      "variant": "item_interact",
      "result": "sylveon",
      "consumeHeldItem": false,
      "learnableMoves": [],
      "requirements": [],
      "requiredContext": "cobblemon:moon_stone"
    }
  ]
}
```

- An evolution into a Pokémon that is not in the game is left out, so nothing can evolve into a Pokémon the player does not have.
- An evolution with the same `id` as one the Pokémon already has is not added again.
- An evolution that cannot be read is left out with a warning; the other evolutions in the file still apply.
- Added evolutions show in the Pokédex.
- The older field name `evolution` is still read.

## Move additions

Folder: `move_additions`. **Adds** moves to a Pokémon's learnset. Each entry of `learnsetEntries` is `<how>:<move>`, with the move's id (lower case, no spaces).

```json
{
  "recipient": "raichu alolan",
  "learnsetEntries": ["1:psychic", "36:psyshock", "tm:futuresight", "egg:wish"]
}
```

| `<how>` | Learned |
| --- | --- |
| a number (`36`) | at that level |
| `tm` | by TM |
| `egg` | as an egg move |
| `tutor` | from a move tutor |
| `legacy` | as a legacy move |
| `special` | as a special move |
| `form_change` | when changing into this form |

- A move the Pokémon already learns that way is not added twice, so a file can list a whole learnset.
- Moves added to a form are added to that form only, never to the base form.
- An entry with an unknown move is skipped.

## Move substitutions

Folder: `move_substitutions`. Swaps one move for another in **every** Pokémon's learnset (every way of learning it) and in the TMs, when a type is turned on. Gravel's Extended Battles ships these itself for moves that a fan game gave one of the new types, such as:

```json
{
  "variant": "type",
  "type": "cosmic",
  "originalMove": "asteroidbelt",
  "replacementMove": "asteroidbeltcosmic"
}
```

| Field | |
| --- | --- |
| `variant` | `"type"`, the only variant so far |
| `type` | The type that turns the substitution on |
| `originalMove` | The move to replace (its id) |
| `replacementMove` | The move learned instead (its id) |

When `cosmic` is in the config's `implementedTypes`, every Pokémon that learns Asteroid Belt learns its Cosmic version instead. Take the type out of the list and they keep the original move. A substitution has no recipient.

## Troubleshooting

- **Did my files load?** After a world loads, the log has a line `Applied <n> <kind> files` for each kind, such as `Applied 3 type_changes files`.
- **A file is broken.** It is logged as an error that names the file, with the reason. Check the JSON, and the field names above.
- **A change did nothing.** Its recipient probably does not exist: check the spelling of the Pokémon and its form, for example in game with `/pokespawn raichu alolan`, and check it is in your Pokémon selection and not banned. Skipped recipients are only logged at debug level.
- **A type change did nothing.** Check that the new type is in `implementedTypes`, and that the Pokémon has the type in `from`.
