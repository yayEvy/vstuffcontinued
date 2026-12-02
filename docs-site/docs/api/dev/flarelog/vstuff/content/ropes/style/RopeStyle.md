---
title: RopeStyle
sidebar_label: RopeStyle
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>RopeStyle</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/ropes/style/RopeStyle.java" target="_blank">View source</a></div>

*`record`*

`dev.flarelog.vstuff.content.ropes.style.RopeStyle`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">final</span> <span class="dm-kw">record</span> <span class="dm-fn">RopeStyle</span>(<span class="dm-type">Component</span> <span class="dm-param">name</span>, <span class="dm-type">String</span> <span class="dm-param">rawName</span>, <span class="dm-type">List&lt;Holder&lt;RopeCategory&gt;&gt;</span> <span class="dm-param">categories</span>, <span class="dm-type">Holder&lt;RopeRendererType&gt;</span> <span class="dm-param">renderer</span>, <span class="dm-type">JsonObject</span> <span class="dm-param">rendererParams</span>, <span class="dm-type">SoundEvent</span> <span class="dm-param">placeSound</span>, <span class="dm-type">SoundEvent</span> <span class="dm-param">breakSound</span>)</span></div>

## Constructors

<!-- docletmd:constructor -->
### `public RopeStyle(Component name, String rawName, List<Holder<RopeCategory>> categories, Holder<RopeRendererType> renderer, JsonObject rendererParams, SoundEvent placeSound, SoundEvent breakSound)`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<RopeStyle> CODEC`

---

## Methods

<!-- docletmd:method:static -->
### `public static Tag keyToTag(ResourceKey<RopeStyle> style)`

---

<!-- docletmd:method:static -->
### `public static ResourceKey<RopeStyle> tagToKey(Tag tag)`

---

<!-- docletmd:method -->
### `public IRopeRenderer createRenderer()`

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
### `public Component name()`

---

<!-- docletmd:method -->
### `public String rawName()`

---

<!-- docletmd:method -->
### `public List<Holder<RopeCategory>> categories()`

---

<!-- docletmd:method -->
### `public Holder<RopeRendererType> renderer()`

---

<!-- docletmd:method -->
### `public JsonObject rendererParams()`

---

<!-- docletmd:method -->
### `public SoundEvent placeSound()`

---

<!-- docletmd:method -->
### `public SoundEvent breakSound()`

---

## Builder

*`class`*

`dev.flarelog.vstuff.content.ropes.style.RopeStyle.Builder`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">static</span> <span class="dm-kw">class</span> <span class="dm-fn">Builder</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public Builder()`

---

## Methods

<!-- docletmd:method -->
### `public Builder name(String rawName)`

---

<!-- docletmd:method -->
### `public Builder categories(List<Holder<RopeCategory>> categories)`

---

<!-- docletmd:method -->
### `public Builder category(Holder<RopeCategory> category)`

---

<!-- docletmd:method -->
### `public Builder category(BootstapContext<RopeStyle> ctx, ResourceLocation category)`

---

<!-- docletmd:method -->
### `public Builder category(BootstapContext<RopeStyle> ctx, String category)`

---

<!-- docletmd:method -->
### `public Builder uncategorized(BootstapContext<RopeStyle> ctx)`

---

<!-- docletmd:method -->
### `public Builder defaultCategory(BootstapContext<RopeStyle> ctx)`

---

<!-- docletmd:method -->
### `public Builder renderer(Holder<RopeRendererType> renderer)`

---

<!-- docletmd:method -->
### `public Builder renderer(BootstapContext<RopeStyle> ctx, ResourceLocation renderer)`

---

<!-- docletmd:method -->
### `public Builder renderer(BootstapContext<RopeStyle> ctx, String renderer)`

---

<!-- docletmd:method -->
### `public Builder defaultRenderer(BootstapContext<RopeStyle> ctx)`

---

<!-- docletmd:method -->
### `public Builder rendererParams(JsonObject rendererParams)`

---

<!-- docletmd:method -->
### `public Builder sounds(SoundEvent placeSound, SoundEvent breakSound)`

---

<!-- docletmd:method -->
### `public RopeStyle build()`

---
