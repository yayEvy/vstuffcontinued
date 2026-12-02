---
title: CodecUtil
sidebar_label: CodecUtil
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>CodecUtil</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/utility/CodecUtil.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.utility.CodecUtil`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">CodecUtil</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public CodecUtil()`

---

## Fields

<!-- docletmd:field:static -->
### `public static final Codec<ObjectNode> OBJECT_NODE`

---

<!-- docletmd:field:static -->
### `public static PrimitiveCodec<Component> COMPONENT_TRANSLATABLE`

---

<!-- docletmd:field:static -->
### `public static Codec<JsonElement> JSON_ELEMENT`

---

<!-- docletmd:field:static -->
### `public static final Codec<JsonObject> JSON_OBJECT`

---

<!-- docletmd:field:static -->
### `public static final Codec<Vector3d> VECTOR3D`

---

<!-- docletmd:field:static -->
### `public static final Codec<Object> ANY_CODEC`

Codec that works with almost anything :trollface:

---

<!-- docletmd:field:static -->
### `public static final Codec<Map<String,Object>> ANY_MAP_CODEC`

---

## Methods

<!-- docletmd:method:static -->
### `public static Tag encodeToTag(T object, Codec<T> codec)`

---

<!-- docletmd:method:static -->
### `public static T decodeFromTag(Tag tag, Codec<T> codec)`

---
