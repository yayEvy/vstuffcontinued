---
title: JointValuesContext
sidebar_label: JointValuesContext
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>JointValuesContext</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/type/JointValuesContext.java" target="_blank">View source</a></div>

*`record`*

`dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">JointValuesContext</span>(<span class="dm-type">float</span> <span class="dm-param">maxDistance</span>, <span class="dm-type">int</span> <span class="dm-param">segments</span>, <span class="dm-type">double</span> <span class="dm-param">sag</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public JointValuesContext(float maxDistance, int segments, double sag)`

**Parameters:**

| Name | Description |
|------|-------------|
| `maxDistance` | It is spacing * (1 + SAG_FACTOR) where spacing is the gap between the bodies and sag factor is as given in [RopeFactory.SAG_FACTOR](../RopeFactory.md#public-static-double-sag_factor) |
| `segments` | Number of segments in the rope |
| `sag` | Value from [RopeFactory.SAG_FACTOR](../RopeFactory.md#public-static-double-sag_factor) |

---

## Fields

<!-- docletmd:field:static -->
### `public static final JointValuesContext SAMPLE`

---

## Methods

<!-- docletmd:method:static -->
### `public static JointValuesContext create(float maxDistance, int segments)`

---

<!-- docletmd:method -->
### `public Map<String,Object> toMap()`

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
### `public float maxDistance()`

---

<!-- docletmd:method -->
### `public int segments()`

---

<!-- docletmd:method -->
### `public double sag()`

---
