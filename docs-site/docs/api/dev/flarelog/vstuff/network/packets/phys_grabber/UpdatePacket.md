---
title: UpdatePacket
sidebar_label: UpdatePacket
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>UpdatePacket</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/network/packets/phys_grabber/UpdatePacket.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.network.packets.phys_grabber.UpdatePacket`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">UpdatePacket</span> <span class="dm-kw">extends</span> <span class="dm-type">SimplePacketBase</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public UpdatePacket(long shipId, Vec3 vec3, boolean creative)`

---

<!-- docletmd:constructor -->
### `public UpdatePacket(long shipId, double x, double y, double z, boolean creative)`

---

<!-- docletmd:constructor -->
### `public UpdatePacket(FriendlyByteBuf buffer)`

---

## Methods

<!-- docletmd:method -->
### `public void write(FriendlyByteBuf buffer)`

---

<!-- docletmd:method -->
### `public boolean handle(Context context)`

---
