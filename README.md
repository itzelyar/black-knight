# Black Knight

A Forge mod for **Minecraft 26.2** (Forge 65.1.10): a boss fight on top of a giant tower.

## The tower
- 54, 62 or 70 blocks tall. A spiral staircase winds up inside to a wide battlemented platform.
- Only generates in **plains**.
- There are only **24 towers in the whole world**, all within about 2,200 blocks of 0,0 (inside a 5000 x 5000 area around spawn). They sit on two rings around the world center, the same way strongholds are placed. A ring spot with no plains nearby gets no tower, so some worlds have a few less than 24.
- Find one: `/locate structure blackknight:knight_tower`

## The Black Knight
A huge armored knight (about 4 blocks tall with his plume) with his own detailed model: a great helm with a cross-shaped visor and glowing eyes, a purple plume, layered pauldrons, a gold-trimmed breastplate, a purple tabard with a silver cross, a cape, chainmail, and a giant rune-etched axe.
He's animated: he sleeps with his head bowed and his axe planted, raises the axe before a slam, charges, spins, stabs the floor, and bends over with the blade stuck in the ground when you can hit him.

## The fight
- The Black Knight stands **asleep** on top of the tower. No boss bar.
- Hit him **1 to 5 times** (random) and he **wakes up**: the boss bar appears and he attacks.
- **Your attacks do nothing to him**: his armor just clanks. You can only hurt him while he's **bent over with his axe in the ground**. Three of his attacks give you that chance:

| Attack | When | How to dodge | Your chance to hit |
|---|---|---|---|
| **Axe Slam** | you're close | He raises his axe and **red marks** appear where you stand. Move away! | Axe stuck in the ground for **4 s** |
| **Shadow Charge** | you're far away | He scrapes the ground, then charges in a straight line. **Sidestep!** | If he runs into a wall (like the battlements), he's **stunned for 3 s** |
| **Whirlwind** | you're close | Red marks circle him, then he **spins with his axe out**. **Back off!** | He's **dizzy for 2 s** afterwards |
| **Summon** | any distance | He raises his axe and calls **Shadow Servants**: **5**, then **10** once he's lost half his health, **20** once he's lost three quarters. | none, deal with the servants |
| **Grab** | you're close | He reaches out and **picks you up**, holding you in the air. **Hit him 5 to 15 times** (random) to break free. Too slow (5 s) and he slams you into the ground. | Breaking free **staggers him for 2.5 s** |
| **Ground Rupture** | any distance | He drives his axe into the floor and a **soul-fire shockwave** races along the ground toward you. **Step sideways!** In phase 2 he sends **three** in a fan. | none, just survive |

- He has **50 hearts**. His armor is full netherite with **Protection IV**, so even when you can hit him, he takes reduced damage.
- Below half health he gets **faster** and attacks **more often**.
- He doesn't drop any armor. His armor is part of him.
- His hits do **not** give you the Wither effect.
- **He fights mobs too.** He goes after hostile mobs (zombies, skeletons, creepers...) and iron golems near him, and fights back against anything that hits him. All his attacks work on mobs: he can even grab a mob and slam it into the ground. A mob can wake him up just like you can. Players still come first.

## Shadow Servants
Black shadows, 1.5 blocks tall, with a hood, glowing purple eyes, a ragged cape and a black sword. They walk and attack with their sword.
- **Shadow Stab:** a servant **teleports right behind you** and stabs you (diamond-sword damage). You're **pinned for 3 seconds**: you can't move.
- While you're pinned, the other servants can still attack you, and **the Black Knight's hits do 1.5x damage**.
- All of one Black Knight's servants share **one stab cooldown: 15 seconds**. So you're never stabbed twice in a row.
- They can drop their sword: the **Shadow Sword** (same damage as a diamond sword, 20% drop chance).
- They help their Black Knight fight mobs too, and never hurt him or each other. Only players get pinned.
- They vanish when the Black Knight is gone.

## Reward: the Black Knight's Axe
- **20 attack damage**: twice a netherite axe (10)
- **4062 durability**: twice netherite
- **Mines only as fast as an iron axe**
- Fireproof, repaired with netherite ingots

Testing: `/summon blackknight:black_knight`

## Getting the .jar
Upload all files (including the hidden `.github` folder) to a GitHub repository. The **Actions** tab builds the mod. Download **blackknight-jar** from a green run.
