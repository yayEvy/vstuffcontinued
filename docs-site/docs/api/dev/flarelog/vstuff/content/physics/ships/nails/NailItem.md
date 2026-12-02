---
title: NailItem
sidebar_label: NailItem
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>NailItem</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/nails/NailItem.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.nails.NailItem`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">NailItem</span> <span class="dm-kw">extends</span> <span class="dm-type">BlockItem</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public NailItem(NailBlock pBlock, Properties pProperties)`

---

## Fields

<!-- docletmd:field:static -->
### `public static SoundEvent[] boxOfNailSounds`

---

<!-- docletmd:field:static -->
### `public static Supplier<SoundEvent> boxSupplier`

---

<!-- docletmd:field:static -->
### `public static HashMap<BlockPos,BlockPos> posMap`

---

<!-- docletmd:field:static -->
### `public static Direction coolDirection`

---

<!-- docletmd:field:static -->
### `public static BlockPos blockToBeNailedTo`

---

<!-- docletmd:field:static -->
### `public static ForgeSoundType nailSoundType`

---

## Methods

<!-- docletmd:method:static -->
### `public static SoundEvent getRandomNailFromBox()`

---

<!-- docletmd:method -->
### `public InteractionResult useOn(UseOnContext context)`

---

<!-- docletmd:method -->
### `public Nail getNail(Integer id)`

---
