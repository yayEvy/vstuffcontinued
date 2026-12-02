---
title: RopeManager
sidebar_label: RopeManager
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeManager</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/RopeManager.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.ropes.RopeManager`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeManager</span> <span class="dm-kw">extends</span> <span class="dm-type">SavedData</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeManager()`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Logger LOGGER`

---

<!-- docletmd:field:constant -->
### `public static final String FORMAT_VERSION = "v1"`

---

## Methods

<!-- docletmd:method:static -->
### `public static RopeManager get(ServerLevel level)`

---

<!-- docletmd:method:static -->
### `public static RopeManager load(CompoundTag tag, ServerLevel level)`

---

<!-- docletmd:method -->
### `public CompoundTag save(CompoundTag tag)`

---

<!-- docletmd:method -->
### `public void removeRope(Integer id)`

---

<!-- docletmd:method -->
### `public boolean hasRope(Integer id)`

---

<!-- docletmd:method -->
### `public Rope getRope(Integer id)`

---

<!-- docletmd:method -->
### `public List<Rope> getRopeList()`

---

<!-- docletmd:method -->
### `public List<Integer> getIdList()`

---

<!-- docletmd:method -->
### `public void saveNow(ServerLevel level)`

---

<!-- docletmd:method:static -->
### `public static void syncAllRopesToPlayer(ServerPlayer player)`

---

<!-- docletmd:method -->
### `public void queue(Rope rope, Consumer<RopeResult> resultCallback)`

---

<!-- docletmd:method -->
### `public void physTick(PhysTickEvent event)`

---

<!-- docletmd:method:static -->
### `public static void physTicker(PhysTickEvent event)`

---
