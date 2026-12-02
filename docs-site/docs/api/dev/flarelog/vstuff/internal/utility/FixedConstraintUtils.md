---
title: FixedConstraintUtils
sidebar_label: FixedConstraintUtils
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>FixedConstraintUtils</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/utility/FixedConstraintUtils.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.utility.FixedConstraintUtils`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">FixedConstraintUtils</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public FixedConstraintUtils()`

---

## Fields

<!-- docletmd:field:static -->
### `public static HashMap<Nail,JointAndId> nailToJoints`

---

## Methods

<!-- docletmd:method:static -->
### `public static VSFixedJoint makeFixedJoint(Level level, BlockPos posOne, Ship nailHead, Nail nail)`

---

<!-- docletmd:method:static -->
### `public static void createFixedConstraint(Level level, BlockPos posOne, Ship ship2, Nail nail)`

---

<!-- docletmd:method:static -->
### `public static void updateFixedConstraintRotation(Level level, Nail nail)`

---

<!-- docletmd:method:static -->
### `public static Vector3d getOffset(Direction direction)`

---

<!-- docletmd:method:static -->
### `public static Quaterniond getRotationOffset(Direction direction, Double rotation)`

---

<!-- docletmd:method:static -->
### `public static JointData dataFromJoint(VSJoint joint)`

---
