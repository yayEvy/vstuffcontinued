---
title: MechanicalThrusterBlockEntity
sidebar_label: MechanicalThrusterBlockEntity
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>MechanicalThrusterBlockEntity</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/ships/thrust/MechanicalThrusterBlockEntity.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.ships.thrust.MechanicalThrusterBlockEntity`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">MechanicalThrusterBlockEntity</span> <span class="dm-kw">extends</span> <span class="dm-type">KineticBlockEntity</span> <span class="dm-kw">implements</span> <span class="dm-type">IAirCurrentSource</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public MechanicalThrusterBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state)`

---

## Fields

<!-- docletmd:field:constant -->
### `public static final int BASE_MAX_THRUST = 100000`

---

<!-- docletmd:field:constant -->
### `protected static final int OBSTRUCTION_LENGTH = 10`

---

<!-- docletmd:field:constant -->
### `protected static final int TICKS_PER_ENTITY_CHECK = 5`

---

<!-- docletmd:field -->
### `protected ThrusterData thrusterData`

---

<!-- docletmd:field -->
### `protected int emptyBlocks`

---

<!-- docletmd:field -->
### `protected float smoothedObstructionEffect`

---

## Methods

<!-- docletmd:method -->
### `public void initialize()`

---

<!-- docletmd:method -->
### `public void tick()`

---

<!-- docletmd:method -->
### `public void updateThrust(BlockState currentBlockState)`

---

<!-- docletmd:method -->
### `public void addBehaviours(List<BlockEntityBehaviour> behaviours)`

---

<!-- docletmd:method -->
### `protected String getGoggleStatus()`

---

<!-- docletmd:method -->
### `public ThrusterData getThrusterData()`

---

<!-- docletmd:method -->
### `protected void addSpecificGoggleInfo(List<Component> tooltip, boolean isPlayerSneaking)`

---

<!-- docletmd:method -->
### `protected float calculateObstructionEffect()`

---

<!-- docletmd:method -->
### `public void calculateObstruction(Level level, BlockPos pos, Direction forwardDirection)`

---

<!-- docletmd:method -->
### `public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking)`

---

<!-- docletmd:method -->
### `protected void write(CompoundTag compound, boolean clientPacket)`

---

<!-- docletmd:method -->
### `protected void read(CompoundTag compound, boolean clientPacket)`

---

<!-- docletmd:method -->
### `public void onLoad()`

---

<!-- docletmd:method -->
### `public float getMaxDistance()`

---

<!-- docletmd:method -->
### `public AirCurrent getAirCurrent()`

---

<!-- docletmd:method -->
### `public Level getAirCurrentWorld()`

---

<!-- docletmd:method -->
### `public BlockPos getAirCurrentPos()`

---

<!-- docletmd:method -->
### `public Direction getAirflowOriginSide()`

---

<!-- docletmd:method -->
### `public boolean isSourceRemoved()`

---

<!-- docletmd:method -->
### `public Direction getAirFlowDirection()`

---
