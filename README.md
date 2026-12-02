# YGEconomy 1.0.0 — hardened build

Source and release artifacts for the YGEconomy Paper economy plugin.

## Build

```bash
cd YGEconomy
mvn -B clean package
```

Requires Java 17+ and Paper API 1.20.4.

## Hardened fixes in this build

- Rejects non-finite economy amounts and synchronizes balance mutations.
- Prevents duplicate auction purchases and auction-ID collisions.
- Safely returns only real inventory leftovers instead of losing or duplicating items.
- Refunds a crate key when a crate has no valid reward.
- Ignores invalid or non-positive crate reward weights.
- Validates auction prices before removing the seller's item.
