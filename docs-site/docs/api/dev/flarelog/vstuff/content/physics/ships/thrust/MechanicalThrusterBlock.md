---
title: MechanicalThrusterBlock
sidebar_label: MechanicalThrusterBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>MechanicalThrusterBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/thrust/MechanicalThrusterBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.thrust.MechanicalThrusterBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">MechanicalThrusterBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalAxisKineticBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IBE&lt;MechanicalThrusterBlockEntity&gt;</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public MechanicalThrusterBlock(Properties properties)`

---

## Methods

<!-- docletmd:method -->
### `public BlockEntity newBlockEntity(BlockPos pos, BlockState state)`

---

<!-- docletmd:method -->
### `public BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)`

---

<!-- docletmd:method -->
### `public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving)`

---

<!-- docletmd:method -->
### `public boolean canHarvestBlock(BlockState state, BlockGetter world, BlockPos pos, Player player)`

---

<!-- docletmd:method -->
### `public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)`

---

<!-- docletmd:method -->
### `public InteractionResult onWrenched(BlockState state, UseOnContext context)`

---

<!-- docletmd:method -->
### `public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving)`

---

<!-- docletmd:method -->
### `protected Direction getFacingForPlacement(BlockPlaceContext context)`

---

<!-- docletmd:method -->
### `public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `public Class<MechanicalThrusterBlockEntity> getBlockEntityClass()`

---

<!-- docletmd:method -->
### `public BlockEntityType<? extends MechanicalThrusterBlockEntity> getBlockEntityType()`

---
