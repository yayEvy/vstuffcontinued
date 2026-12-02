---
title: WinchBlockEntity
sidebar_label: WinchBlockEntity
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>WinchBlockEntity</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/winch/WinchBlockEntity.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.winch.WinchBlockEntity`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">WinchBlockEntity</span> <span class="dm-kw">extends</span> <span class="dm-type">KineticBlockEntity</span> <span class="dm-kw">implements</span> <span class="dm-type">BlockEntityPhysicsListener</span>, <span class="dm-type">IRopeActor</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public WinchBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state)`

---

## Methods

<!-- docletmd:method -->
### `public void connectRope(Integer ropeId)`

---

<!-- docletmd:method -->
### `public void removeRope(Integer ropeId)`

---

<!-- docletmd:method -->
### `public BlockState getActorBlockState()`

---

<!-- docletmd:method -->
### `public BlockPos getPos()`

---

<!-- docletmd:method:static -->
### `public static WinchBlockEntity create(BlockPos pos, BlockState state)`

---

<!-- docletmd:method -->
### `public String getDimension()`

---

<!-- docletmd:method -->
### `public void physTick(PhysShip physShip, PhysLevel physLevel)`

---

<!-- docletmd:method -->
### `public void setDimension(String s)`

---

<!-- docletmd:method -->
### `public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking)`

---

<!-- docletmd:method -->
### `protected void write(CompoundTag tag, boolean clientPacket)`

---

<!-- docletmd:method -->
### `protected void read(CompoundTag tag, boolean clientPacket)`

---

<!-- docletmd:method -->
### `public CompoundTag getUpdateTag()`

---

<!-- docletmd:method -->
### `public void handleUpdateTag(CompoundTag tag)`

---

<!-- docletmd:method -->
### `public void onRedstoneUpdate(boolean powered)`

---
