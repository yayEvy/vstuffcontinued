---
title: NailBlock
sidebar_label: NailBlock
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>NailBlock</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/nails/NailBlock.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.nails.NailBlock`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">NailBlock</span> <span class="dm-kw">extends</span> <span class="dm-type">DirectionalBlock</span> <span class="dm-kw">implements</span> <span class="dm-type">IWrenchable</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public NailBlock(Properties pProperties)`

---

## Fields

<!-- docletmd:field -->
### `public Integer nailId`

---

<!-- docletmd:field -->
### `public Long ShipID`

---

<!-- docletmd:field -->
### `public UUID randID`

---

## Methods

<!-- docletmd:method -->
### `public InteractionResult use(BlockState state, Level level, BlockPos theNailBlockPos, Player player, InteractionHand hand, BlockHitResult hit)`

---

<!-- docletmd:method -->
### `public InteractionResult onWrenched(BlockState state, UseOnContext context)`

---

<!-- docletmd:method -->
### `public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)`

---

<!-- docletmd:method:static -->
### `public static void setIDToBlockPos(Long ID, BlockPos pos)`

---

<!-- docletmd:method -->
### `public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `public BlockState getStateForPlacement(BlockPlaceContext pContext)`

---

<!-- docletmd:method -->
### `public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext)`

---

<!-- docletmd:method -->
### `protected void createBlockStateDefinition(Builder<Block,BlockState> builder)`

---

<!-- docletmd:method -->
### `public boolean canBeReplaced(BlockState pState, BlockPlaceContext pUseContext)`

---
