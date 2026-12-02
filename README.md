# YGEconomy 1.0.0 — hardened modular build

Source and release artifacts for the YGEconomy Paper economy plugin.

## Build

```bash
cd YGEconomy
mvn -B clean package
```

Requires Java 17+ and Paper API 1.20.4.

## Server configuration

On first start, YGEconomy creates a clean, commented configuration layout inside `plugins/YGEconomy/`. Every major feature is independently editable and `/ygeco reload` reloads all of them:

- `currency.yml` — symbol, decimals, starting and maximum balance
- `storage.yml` — auto-save interval
- `bank.yml` — bank toggle, interest, limits
- `shop-settings.yml` — shop toggle and sell multiplier
- `shop.yml` — categories, materials, buy/sell prices
- `auction.yml` — tax, listing limits and duration
- `crates-settings.yml` — crate toggle and starting keys
- `crates.yml` — crate definitions and weighted rewards
- `jobs.yml` — job toggle, cooldowns and payouts
- `daily.yml` — daily reward and cooldown
- `messages.yml` — all editable player-facing messages
- `permissions.yml` — permission reference

Existing servers with the old monolithic `config.yml` are migrated automatically when the new files are first created.

## Hardened fixes in this build

- Rejects non-finite economy amounts and synchronizes balance mutations.
- Prevents duplicate auction purchases and auction-ID collisions.
- Safely returns only real inventory leftovers instead of losing or duplicating items.
- Refunds a crate key when a crate has no valid reward.
- Ignores invalid or non-positive crate reward weights.
- Validates auction prices before removing the seller's item.


## Imported editable server assets

The release also creates these folders inside `plugins/YGEconomy/`:

- `CoinShop/` — the six uploaded CoinShop/DeluxeMenus files, preserved and editable.
- `EconomyShopGUI/` — the uploaded server shop config, sections, and shop catalogs, preserved and editable.

These are kept in their original formats. `CoinShop/` uses DeluxeMenus actions and external placeholders, so it is a compatibility asset; the native YGEconomy shop remains `shop.yml`.
