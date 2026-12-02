---
title: ClientRopeStyle
sidebar_label: ClientRopeStyle
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>ClientRopeStyle</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/client/ClientRopeStyle.java" target="_blank">View source</a></div>

*`record`*

`dev.flarelog.vstuff.client.ClientRopeStyle`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">ClientRopeStyle</span>(<span class="dm-type">Holder&lt;RopeRendererType&gt;</span> <span class="dm-param">renderer</span>, <span class="dm-type">JsonObject</span> <span class="dm-param">rendererParams</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public ClientRopeStyle(Holder<RopeRendererType> renderer, JsonObject rendererParams)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<ClientRopeStyle> CODEC`

---

## Methods

<!-- docletmd:method -->
### `public IRopeRenderer createRenderer()`

---

<!-- docletmd:method:static -->
### `public static ClientRopeStyle fromStyle(RopeStyle style)`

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
### `public Holder<RopeRendererType> renderer()`

---

<!-- docletmd:method -->
### `public JsonObject rendererParams()`

---
