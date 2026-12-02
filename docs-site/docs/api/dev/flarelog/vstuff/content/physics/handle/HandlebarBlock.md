---
title: HandlebarBlock
sidebar_label: HandlebarBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>HandlebarBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/handle/HandlebarBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.handle.HandlebarBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">HandlebarBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IBE&lt;HandlebarBlockEntity&gt;</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public HandlebarBlock(Properties properties, DyeColor color)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final BooleanProperty ROTATED`

---

## Methods

<!-- docletmd:method -->
### `public DyeColor getColor()`

---

<!-- docletmd:method -->
### `protected void createBlockStateDefinition(Builder<Block,BlockState> builder)`

---

<!-- docletmd:method -->
### `public BlockState getStateForPlacement(BlockPlaceContext context)`

---

<!-- docletmd:method -->
### `public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)`

---

<!-- docletmd:method -->
### `public BlockState rotate(BlockState state, Rotation rot)`

---

<!-- docletmd:method -->
### `public BlockState mirror(BlockState state, Mirror mirror)`

---

<!-- docletmd:method -->
### `public Class<HandlebarBlockEntity> getBlockEntityClass()`

---

<!-- docletmd:method -->
### `public BlockEntityType<? extends HandlebarBlockEntity> getBlockEntityType()`

---

<!-- docletmd:method -->
### `public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)`

---
