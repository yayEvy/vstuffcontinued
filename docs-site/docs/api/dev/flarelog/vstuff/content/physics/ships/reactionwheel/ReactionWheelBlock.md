---
title: ReactionWheelBlock
sidebar_label: ReactionWheelBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>ReactionWheelBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/reactionwheel/ReactionWheelBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.reactionwheel.ReactionWheelBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">ReactionWheelBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalKineticBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IBE&lt;ReactionWheelBlockEntity&gt;</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public ReactionWheelBlock(Properties properties)`

---

## Methods

<!-- docletmd:method -->
### `public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face)`

---

<!-- docletmd:method -->
### `public Axis getRotationAxis(BlockState state)`

---

<!-- docletmd:method -->
### `public BlockState getStateForPlacement(BlockPlaceContext context)`

---

<!-- docletmd:method -->
### `public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)`

---

<!-- docletmd:method -->
### `public Class<ReactionWheelBlockEntity> getBlockEntityClass()`

---

<!-- docletmd:method -->
### `public BlockEntityType<? extends ReactionWheelBlockEntity> getBlockEntityType()`

---
