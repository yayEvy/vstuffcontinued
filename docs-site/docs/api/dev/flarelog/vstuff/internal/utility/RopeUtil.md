---
title: RopeUtil
sidebar_label: RopeUtil
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeUtil</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/utility/RopeUtil.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.utility.RopeUtil`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeUtil</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeUtil()`

---

## Methods

<!-- docletmd:method:static -->
### `public static void addStyleToTag(ItemStack stack, ResourceKey<RopeStyle> style)`

---

<!-- docletmd:method:static -->
### `public static void createRopeDrop(Player player, ResourceKey<RopeStyle> style)`

---

<!-- docletmd:method:static -->
### `public static void createRopeDrop(ServerLevel serverLevel, BlockPos pos, ResourceKey<RopeStyle> style)`

---

<!-- docletmd:method:static -->
### `public static void createRopeDrop(ServerLevel serverLevel, BlockPos pos)`

---

<!-- docletmd:method:static -->
### `public static void resetTag(ItemStack stack)`

---

<!-- docletmd:method:static -->
### `public static Component getRopeItemNameWithStyle(Item item, ItemStack stack)`

---

<!-- docletmd:method:static -->
### `public static double getDistanceToRope(Vec3 eyePos, Vec3 lookVec, Vector3d ropeStart, Vector3d ropeEnd, double maxDistance)`

---

<!-- docletmd:method:static -->
### `public static Integer findRopeId(ServerLevel level, Player player)`

---

<!-- docletmd:method:static -->
### `public static Rope findPhysRope(ServerLevel level, Player player)`

---

<!-- docletmd:method:static -->
### `public static void playSound(ServerLevel serverLevel, BlockPos pos, SoundEvent sound)`

---

<!-- docletmd:method:static -->
### `public static void updateSegmentJoints(VsiPhysLevel level, RopeSegment s, List<VSJoint> joints)`

---

<!-- docletmd:method:static -->
### `public static List<VSJoint> buildJoints(RopeType type, RopeSegment s, boolean end, JointValuesContext ctx)`

---
