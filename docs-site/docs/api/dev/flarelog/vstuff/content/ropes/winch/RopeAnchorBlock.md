---
title: RopeAnchorBlock
sidebar_label: RopeAnchorBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeAnchorBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/winch/RopeAnchorBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.winch.RopeAnchorBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeAnchorBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IBE&lt;RopeAnchorBlockEntity&gt;</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeAnchorBlock(Properties pProperties)`

---

## Methods

<!-- docletmd:method -->
### `protected void createBlockStateDefinition(Builder<Block,BlockState> builder)`

---

<!-- docletmd:method -->
### `public BlockState getStateForPlacement(BlockPlaceContext context)`

---

<!-- docletmd:method -->
### `public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)`

---

<!-- docletmd:method -->
### `public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)`

---

<!-- docletmd:method -->
### `public BlockState rotate(BlockState state, Rotation rot)`

---

<!-- docletmd:method -->
### `public BlockState mirror(BlockState state, Mirror mirror)`

---

<!-- docletmd:method -->
### `public Class<RopeAnchorBlockEntity> getBlockEntityClass()`

---

<!-- docletmd:method -->
### `public BlockEntityType<? extends RopeAnchorBlockEntity> getBlockEntityType()`

---
