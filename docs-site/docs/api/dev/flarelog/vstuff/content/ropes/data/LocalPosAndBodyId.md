---
title: LocalPosAndBodyId
sidebar_label: LocalPosAndBodyId
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>LocalPosAndBodyId</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/data/LocalPosAndBodyId.java" target="_blank">View source</a></div>

*`record`*

`dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">LocalPosAndBodyId</span>(<span class="dm-type">Vector3d</span> <span class="dm-param">pos</span>, <span class="dm-type">Long</span> <span class="dm-param">id</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public LocalPosAndBodyId(Vector3d shipPos, ServerLevel level)`

---

<!-- docletmd:constructor -->
### `public LocalPosAndBodyId(Vector3d pos, Long id)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<LocalPosAndBodyId> CODEC`

---

## Methods

<!-- docletmd:method:static -->
### `public static LocalPosAndBodyId from(BlockPos pos, ServerLevel level)`

---

<!-- docletmd:method:static -->
### `public static Pair<LocalPosAndBodyId,LocalPosAndBodyId> create(ServerLevel level, BlockPos pos0, BlockPos pos1)`

---

<!-- docletmd:method -->
### `public boolean isWorld()`

---

<!-- docletmd:method -->
### `public Vector3d getWorldPos(ServerLevel level)`

---

<!-- docletmd:method -->
### `public BlockPos blockPos(ServerLevel level)`

---

<!-- docletmd:method -->
### `public boolean isShip(Level level)`

---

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
### `public Vector3d pos()`

---

<!-- docletmd:method -->
### `public Long id()`

---
