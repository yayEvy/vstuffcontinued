---
title: RopeRendererType
sidebar_label: RopeRendererType
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeRendererType</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/rendering/RopeRendererType.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.rendering.RopeRendererType`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">class</span> <span class="dm-fn">RopeRendererType</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeRendererType(Function<JsonObject,IRopeRenderer> factory)`

---

<!-- docletmd:constructor -->
### `public RopeRendererType(Function<JsonObject,IRopeRenderer> factory, BiConsumer<GuiGraphics,JsonObject> previewRenderer)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<RopeRendererType> LOC_CODEC`

---

<!-- docletmd:field:static -->
### `public static final Codec<Holder<RopeRendererType>> CODEC`

---

## Methods

<!-- docletmd:method -->
### `public IRopeRenderer create(JsonObject params)`

---

<!-- docletmd:method -->
### `public void renderPreview(GuiGraphics guiGraphics, JsonObject params)`

---
