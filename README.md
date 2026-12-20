# Black Knight

A Forge mod for **Minecraft 26.2** (Forge 65.1.10): a boss fight on top of a giant tower.

## The tower
- 54, 62 or 70 blocks tall. A spiral staircase winds up inside to a wide battlemented platform.
- Only generates in **plains**.
- There are only **24 towers in the whole world**, all within about 2,200 blocks of 0,0 (inside a 5000 x 5000 area around spawn). They sit on two rings around the world center, the same way strongholds are placed. A ring spot with no plains nearby gets no tower, so some worlds have a few less than 24.
- Find one: `/locate structure blackknight:knight_tower`

## The Black Knight
A huge armored knight (about 3.4 blocks tall) with his own model: massive shoulder plates, a horned great-helm with a glowing purple visor, a purple emblem, and a giant axe.
He's animated: he sleeps with his head bowed and his axe planted in the ground, raises the axe high over his head before a slam, and bends over with the blade buried in the ground when he misses.

## The fight
- The Black Knight stands **asleep** on top of the tower. No boss bar.
- Hit him **1 to 5 times** (random) and he **wakes up**: the boss bar appears and he attacks.
- **Your attacks do nothing to him**: his armor just clanks. You can only hurt him while he's **bent over with his axe in the ground**. Three of his attacks give you that chance:

| Attack | When | How to dodge | Your chance to hit |
|---|---|---|---|
| **Axe Slam** | you're close | He raises his axe and **red marks** appear where you stand. Move away! | Axe stuck in the ground for **4 s** |
| **Shadow Charge** | you're far away | He scrapes the ground, then charges in a straight line. **Sidestep!** | If he runs into a wall (like the battlements), he's **stunned for 3 s** |
| **Whirlwind** | you're close | Red marks circle him, then he **spins with his axe out**. **Back off!** | He's **dizzy for 2 s** afterwards |
| **Ground Rupture** | any distance | He drives his axe into the floor and a **soul-fire shockwave** races along the ground toward you. **Step sideways!** In phase 2 he sends **three** in a fan. | none, just survive |

- He has **50 hearts**. His armor is full netherite with **Protection IV**, so even when you can hit him, he takes reduced damage.
- Below half health he gets **faster** and attacks **more often**.
- He doesn't drop any armor. His armor is part of him.

## Reward: the Black Knight's Axe
- **20 attack damage**: twice a netherite axe (10)
- **4062 durability**: twice netherite
- **Mines only as fast as an iron axe**
- Fireproof, repaired with netherite ingots

Testing: `/summon blackknight:black_knight`

## Getting the .jar
Upload all files (including the hidden `.github` folder) to a GitHub repository. The **Actions** tab builds the mod. Download **blackknight-jar** from a green run.
