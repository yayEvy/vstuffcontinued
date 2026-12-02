---
title: RopeType
sidebar_label: RopeType
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeType</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/type/RopeType.java" target="_blank">View source</a></div>

*`record`*

`dev.flarelog.vstuff.content.ropes.type.RopeType`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">RopeType</span>(<span class="dm-type">List&lt;ObjectNode&gt;</span> <span class="dm-param">endJoints</span>, <span class="dm-type">List&lt;ObjectNode&gt;</span> <span class="dm-param">connectingJoints</span>, <span class="dm-type">BodyData</span> <span class="dm-param">bodyData</span>, <span class="dm-type">boolean</span> <span class="dm-param">selfCollision</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeType(List<ObjectNode> endJoints, List<ObjectNode> connectingJoints, BodyData bodyData, boolean selfCollision)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<RopeType> CODEC`

---

## Methods

<!-- docletmd:method:static -->
### `public static RopeType create(Object joint, BodyData bodyData, boolean selfCollision)`

---

<!-- docletmd:method:static -->
### `public static RopeType create(Object endJoint, Object connectingJoint, BodyData bodyData, boolean selfCollision)`

---

<!-- docletmd:method -->
### `public List<VSJoint> getEndJointsWith(Long shipId0, VSJointPose pose0, Long shipId1, VSJointPose pose1, JointValuesContext ctx)`

---

<!-- docletmd:method -->
### `public List<VSJoint> getConnectingJointsWith(Long shipId0, VSJointPose pose0, Long shipId1, VSJointPose pose1, JointValuesContext ctx)`

---

<!-- docletmd:method -->
### `public final String toString()`

---

<!-- docletmd:method -->
### `public final int hashCode()`

---

<!-- docletmd:method -->
### `public final boolean equals(Object o)`

---

<!-- docletmd:method -->
### `public List<ObjectNode> endJoints()`

---

<!-- docletmd:method -->
### `public List<ObjectNode> connectingJoints()`

---

<!-- docletmd:method -->
### `public BodyData bodyData()`

---

<!-- docletmd:method -->
### `public boolean selfCollision()`

---

## BodyData

*`record`*

`dev.flarelog.vstuff.content.ropes.type.RopeType.BodyData`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">static</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">BodyData</span>(<span class="dm-type">ObjectNode</span> <span class="dm-param">shape</span>, <span class="dm-type">double</span> <span class="dm-param">mass</span>, <span class="dm-type">double</span> <span class="dm-param">staticFriction</span>, <span class="dm-type">double</span> <span class="dm-param">dynamicFriction</span>, <span class="dm-type">double</span> <span class="dm-param">restitution</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public BodyData(ObjectNode shape, double mass, double staticFriction, double dynamicFriction, double restitution)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<BodyData> CODEC`

---

## Methods

<!-- docletmd:method -->
### `public BodyShapeData getShape()`

---

<!-- docletmd:method:static -->
### `public static BodyData create(BodyShapeData shapeData, double mass, double staticFriction, double dynamicFriction, double restitution)`

---

<!-- docletmd:method -->
### `public final String toString()`

---

<!-- docletmd:method -->
### `public final int hashCode()`

---

<!-- docletmd:method -->
### `public final boolean equals(Object o)`

---

<!-- docletmd:method -->
### `public ObjectNode shape()`

---

<!-- docletmd:method -->
### `public double mass()`

---

<!-- docletmd:method -->
### `public double staticFriction()`

---

<!-- docletmd:method -->
### `public double dynamicFriction()`

---

<!-- docletmd:method -->
### `public double restitution()`

---
