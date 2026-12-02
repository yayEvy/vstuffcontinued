---
title: AttachmentUtils
sidebar_label: AttachmentUtils
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>AttachmentUtils</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/internal/utility/AttachmentUtils.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.internal.utility.AttachmentUtils`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">AttachmentUtils</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public AttachmentUtils()`

---

## Methods

<!-- docletmd:method:static -->
### `public static A getOrCreateAttachment(Level level, BlockPos pos, Class<A> attachmentClass, Supplier<A> factory)`

---

<!-- docletmd:method:static -->
### `public static A getOrCreateAttachment(LoadedServerShip ship, Class<A> attachmentClass, Supplier<A> factory, Consumer<A> doWithAttachment)`

---

<!-- docletmd:method:static -->
### `public static A getOrCreateAttachment(Level level, BlockPos pos, Class<A> attachmentClass, Supplier<A> factory, Consumer<A> doWithAttachment)`

---

<!-- docletmd:method:static -->
### `public static A getOrCreateAttachment(LoadedServerShip ship, Class<A> attachmentClass, Supplier<A> factory, Consumer<A> doWithAttachment, Predicate<A> removalPredicate)`

---

<!-- docletmd:method:static -->
### `public static A getOrCreateAttachment(Level level, BlockPos pos, Class<A> attachmentClass, Supplier<A> factory, Consumer<A> doWithAttachment, Predicate<A> removalPredicate)`

---

<!-- docletmd:method:static -->
### `public static A getAttachment(Level level, BlockPos pos, Class<A> attachmentClass)`

---

<!-- docletmd:method:static -->
### `public static A getAttachment(LoadedServerShip ship, Class<A> attachmentClass, Consumer<A> doWithAttachment)`

---

<!-- docletmd:method:static -->
### `public static A getAttachment(Level level, BlockPos pos, Class<A> attachmentClass, Consumer<A> doWithAttachment)`

---

<!-- docletmd:method:static -->
### `public static A getAttachment(LoadedServerShip ship, Class<A> attachmentClass, Consumer<A> doWithAttachment, Predicate<A> removalPredicate)`

---

<!-- docletmd:method:static -->
### `public static A getAttachment(Level level, BlockPos pos, Class<A> attachmentClass, Consumer<A> doWithAttachment, Predicate<A> removalPredicate)`

---

<!-- docletmd:method:static -->
### `public static void removeAttachment(Level level, BlockPos pos, Class<A> attachmentClass)`

---
