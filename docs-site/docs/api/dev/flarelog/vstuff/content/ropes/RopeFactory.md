---
title: RopeFactory
sidebar_label: RopeFactory
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeFactory</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/RopeFactory.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.RopeFactory`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeFactory</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeFactory()`

---

## Fields

<!-- docletmd:field:static -->
### `public static float SEGMENT_LENGTH`

---

<!-- docletmd:field:static -->
### `public static double SAG_FACTOR`

---

<!-- docletmd:field:static -->
### `public static final Logger LOGGER`

---

## Methods

<!-- docletmd:method:static -->
### `public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, ResourceKey<RopeType> type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback, ResourceLocation dimId)`

---

<!-- docletmd:method:static -->
### `public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, ResourceKey<RopeType> type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback)`

---

<!-- docletmd:method:static -->
### `public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, RopeType type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback)`

---

<!-- docletmd:method:static -->
### `public static void createRope(RopeContext ctx, ResourceKey<RopeStyle> styleKey, RopeType type, Consumer<RopeResult> resultCallback)`

---

<!-- docletmd:method:static -->
### `public static CopyOnWriteArrayList<RopeSegment> createSegmentBodies(RopeContext ctx, int segmentCount, Vector3d spawnStart, Vector3d spawnEnd, RopeType type)`

---

<!-- docletmd:method:static -->
### `public static void removeAndCleanupRope(Integer ropeId, ServerLevel level)`

---

<!-- docletmd:method:static -->
### `public static void removeAndCleanupRope(Rope rope, ServerLevel level)`

---

## RopeContext

*`record`*

`dev.flarelog.vstuff.content.ropes.RopeFactory.RopeContext`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">static</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">RopeContext</span>(<span class="dm-type">ServerLevel</span> <span class="dm-param">level</span>, <span class="dm-type">LocalPosAndBodyId</span> <span class="dm-param">data0</span>, <span class="dm-type">LocalPosAndBodyId</span> <span class="dm-param">data1</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeContext(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1)`

---

## Methods

<!-- docletmd:method -->
### `public final String toString()`

---

<!-- docletmd:method -->
### `public final int hashCode()`

---

<!-- docletmd:method -->
### `public final boolean equals(Object o)`

---

<!-- docletmd:method -->
### `public ServerLevel level()`

---

<!-- docletmd:method -->
### `public LocalPosAndBodyId data0()`

---

<!-- docletmd:method -->
### `public LocalPosAndBodyId data1()`

---
