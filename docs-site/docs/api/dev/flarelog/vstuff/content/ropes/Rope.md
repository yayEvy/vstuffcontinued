---
title: Rope
sidebar_label: Rope
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>Rope</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/Rope.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.Rope`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">Rope</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `protected Rope(Integer ropeId, LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, List<RopeSegment> segments, float length)`

---

<!-- docletmd:constructor -->
### `protected Rope(LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, CopyOnWriteArrayList<RopeSegment> segments, float length)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<Rope> FULL_CODEC`

---

## Methods

<!-- docletmd:method -->
### `public Rope setRopeId(Integer to)`

---

<!-- docletmd:method -->
### `public boolean atBlockPos(BlockPos blockPos)`

---

<!-- docletmd:method -->
### `public RopeStyle getStyle(RegistryAccess regAccess)`

---

<!-- docletmd:method -->
### `public void cleanup(ServerLevel level)`

---

<!-- docletmd:method -->
### `public boolean isWorldToWorld()`

---

<!-- docletmd:method -->
### `public boolean isAttachedToShip(ServerLevel level)`

---

<!-- docletmd:method -->
### `public boolean isAttachedToBlockPos(BlockPos pos, ServerLevel level)`

---

<!-- docletmd:method -->
### `public boolean allJointsCreated()`

---

<!-- docletmd:method -->
### `public boolean allBodiesCreated(PhysLevel level)`

---

<!-- docletmd:method -->
### `public List<Long> getSegmentBodyIds()`

---

<!-- docletmd:method -->
### `public void setLength(float length)`

---

<!-- docletmd:method -->
### `public void physTick(VsiPhysLevel level)`

---
