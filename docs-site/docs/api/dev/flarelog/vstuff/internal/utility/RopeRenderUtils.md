---
title: RopeRenderUtils
sidebar_label: RopeRenderUtils
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeRenderUtils</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/utility/RopeRenderUtils.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.utility.RopeRenderUtils`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeRenderUtils</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeRenderUtils()`

---

## Fields

<!-- docletmd:field:constant -->
### `public static final int ROPE_CURVE_SEGMENTS = 32`

---

<!-- docletmd:field:constant -->
### `public static final float NORMAL_ROPE_V_SCALE = 2.5f`

---

<!-- docletmd:field:constant -->
### `public static final float CHAIN_ROPE_V_SCALE = 0.5f`

---

<!-- docletmd:field:constant -->
### `public static final float ROPE_SAG_FACTOR = 1.02f`

---

<!-- docletmd:field:constant -->
### `public static final float WIND_STRENGTH = 0.02f`

---

<!-- docletmd:field:constant -->
### `public static final float ORIENTATION_SMOOTH_FACTOR = 0.15f`

---

## Methods

<!-- docletmd:method:static -->
### `public static float getRopeWidth()`

---

<!-- docletmd:method:static -->
### `public static Vector3d[] computeCurve(Vector3d startRelative, Vector3d endRelative, double sagAmount, float windOffset, float stableGameTime)`

---

<!-- docletmd:method:static -->
### `public static int[] computeLighting(Vector3d[] curve, Level level, Vec3 cameraPos)`

---

<!-- docletmd:method:static -->
### `public static double computeSag(double actualLength, double maxLength)`

---

<!-- docletmd:method:static -->
### `public static float computeWindOffset(float stableGameTime)`

---

<!-- docletmd:method:static -->
### `public static Vector3d right(Vector3d direction, Vector3d upOut)`

---

<!-- docletmd:method:static -->
### `public static Vector3d neg(Vector3d v)`

---

<!-- docletmd:method:static -->
### `public static Vector3d v3dAddAdd(Vector3d v, Vector3d a, Vector3d b)`

---

<!-- docletmd:method:static -->
### `public static Vector3d v3dSubAdd(Vector3d v, Vector3d sub, Vector3d add)`

---

<!-- docletmd:method:static -->
### `public static Vector3d v3dSubSub(Vector3d v, Vector3d a, Vector3d b)`

---

<!-- docletmd:method:static -->
### `public static void renderFace(VertexConsumer consumer, Matrix4f matrix, Vector3d v1, Vector3d v2, Vector3d v3, Vector3d v4, float vStart, float vEnd, int lightStart, int lightEnd, Vector3d normal)`

---

<!-- docletmd:method:static -->
### `public static void renderFace(VertexConsumer consumer, Matrix4f matrix, Vector3d v1, Vector3d v2, Vector3d v3, Vector3d v4, float vStart, float vEnd, int lightStart, int lightEnd, Vector3d normal, float uMax)`

---

<!-- docletmd:method:static -->
### `public static void addRopeVertex(VertexConsumer consumer, Matrix4f matrix, Vector3d pos, float u, float v, int light, Vector3d normal)`

---

<!-- docletmd:method:static -->
### `public static void addRopeVertex(VertexConsumer consumer, Matrix4f matrix, Vector3d pos, float u, float v, int light, Vector3d normal, int alpha)`

---
