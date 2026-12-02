---
title: IRopeActor
sidebar_label: IRopeActor
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>IRopeActor</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/util/IRopeActor.java" target="_blank">View source</a></div>

*`interface`*

`dev.flarelog.vstuff.content.ropes.util.IRopeActor`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">interface</span> <span class="dm-fn">IRopeActor</span></span></div>

## Fields

<!-- docletmd:field:static -->
### `public static final BooleanProperty CONNECTED`

---

## Methods

<!-- docletmd:method -->
### `public void connectRope(Integer rope)`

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

<!-- docletmd:method -->
### `public default boolean canAttach()`

---

<!-- docletmd:method -->
### `public default void blockConnect(BlockState state, Level level, BlockPos pos)`

---

<!-- docletmd:method -->
### `public default void blockRemove(BlockState state, Level level, BlockPos pos)`

---

<!-- docletmd:method:static -->
### `public static boolean canAttach(BlockEntity be)`

---

<!-- docletmd:method:static -->
### `public static IRopeActor getAt(ServerLevel level, BlockPos pos)`

---

<!-- docletmd:method:static -->
### `public static IRopeActor getAt(ServerLevel level, LocalPosAndBodyId posAndId)`

---
