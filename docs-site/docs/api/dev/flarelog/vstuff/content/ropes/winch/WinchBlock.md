---
title: WinchBlock
sidebar_label: WinchBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>WinchBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/winch/WinchBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.winch.WinchBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">WinchBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalKineticBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IBE&lt;WinchBlockEntity&gt;</span>, <span class="dm-type">IWrenchable</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public WinchBlock(Properties properties)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final BooleanProperty POWERED`

---

## Methods

<!-- docletmd:method -->
### `public boolean canHarvestBlock(BlockState state, BlockGetter world, BlockPos pos, Player player)`

---

<!-- docletmd:method -->
### `public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)`

---

<!-- docletmd:method -->
### `protected void createBlockStateDefinition(Builder<Block,BlockState> builder)`

---

<!-- docletmd:method -->
### `public BlockState getStateForPlacement(BlockPlaceContext context)`

---

<!-- docletmd:method -->
### `public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face)`

---

<!-- docletmd:method -->
### `public Axis getRotationAxis(BlockState state)`

---

<!-- docletmd:method -->
### `public SpeedLevel getMinimumRequiredSpeedLevel()`

---

<!-- docletmd:method -->
### `public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)`

---

<!-- docletmd:method -->
### `public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `public Class<WinchBlockEntity> getBlockEntityClass()`

---

<!-- docletmd:method -->
### `public BlockEntityType<? extends WinchBlockEntity> getBlockEntityType()`

---

<!-- docletmd:method -->
### `public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving)`

---
