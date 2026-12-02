---
title: VStress
sidebar_label: VStress
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>VStress</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/infrastructure/config/VStress.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.infrastructure.config.VStress`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">VStress</span> <span class="dm-kw">extends</span> <span class="dm-type">ConfigBase</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public VStress()`

---

## Fields

<!-- docletmd:field -->
### `protected final Map<ResourceLocation,ConfigValue<Double>> impacts`

---

## Methods

<!-- docletmd:method -->
### `public void registerAll(Builder builder)`

---

<!-- docletmd:method -->
### `public String getName()`

---

<!-- docletmd:method -->
### `public DoubleSupplier getImpact(Block block)`

---

<!-- docletmd:method:static -->
### `public static NonNullUnaryOperator<BlockBuilder<B,P>> setNoImpact()`

---

<!-- docletmd:method:static -->
### `public static NonNullUnaryOperator<BlockBuilder<B,P>> setImpact(double value)`

---
