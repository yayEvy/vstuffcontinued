---
title: ReactionWheelBlockEntity
sidebar_label: ReactionWheelBlockEntity
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>ReactionWheelBlockEntity</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/reactionwheel/ReactionWheelBlockEntity.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.reactionwheel.ReactionWheelBlockEntity`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">ReactionWheelBlockEntity</span> <span class="dm-kw">extends</span> <span class="dm-type">KineticBlockEntity</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public ReactionWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)`

---

## Fields

<!-- docletmd:field -->
### `protected ReactionWheelData reactionWheelData`

---

<!-- docletmd:field -->
### `public float visualRPM`

---

<!-- docletmd:field -->
### `public float visualAngle`

---

## Methods

<!-- docletmd:method -->
### `public void initialize()`

---

<!-- docletmd:method -->
### `public void onSpeedChanged(float prevSpeed)`

---

<!-- docletmd:method -->
### `public void write(CompoundTag compound, boolean clientPacket)`

---

<!-- docletmd:method -->
### `public void read(CompoundTag compound, boolean clientPacket)`

---

<!-- docletmd:method -->
### `public void tick()`

---
