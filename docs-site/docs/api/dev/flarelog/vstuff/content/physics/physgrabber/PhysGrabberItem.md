---
title: PhysGrabberItem
sidebar_label: PhysGrabberItem
toc_max_heading_level: 3
hide_title: true
---

<div class="dm-class-header"><h1>PhysGrabberItem</h1><a class="docletmd-source-link" href="https://github.com/yayEvy/vstuffcontinued/blob/main/src/main/java/dev/flarelog/vstuff/content/physics/physgrabber/PhysGrabberItem.java" target="_blank">View source</a></div>

*`class`*

`dev.flarelog.vstuff.content.physics.physgrabber.PhysGrabberItem`

<div class="dm-decl"><span class="dm-code"><span class="dm-kw">public</span> <span class="dm-kw">class</span> <span class="dm-fn">PhysGrabberItem</span> <span class="dm-kw">extends</span> <span class="dm-type">Item</span> <span class="dm-kw">implements</span> <span class="dm-type">CustomArmPoseItem</span></span></div>

## Constructors

<!-- docletmd:constructor -->
### `public PhysGrabberItem(Properties props)`

---

## Methods

<!-- docletmd:method -->
### `public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)`

---

<!-- docletmd:method -->
### `public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)`

---

<!-- docletmd:method -->
### `public boolean onDroppedByPlayer(ItemStack item, Player player)`

---

<!-- docletmd:method -->
### `public UseAnim getUseAnimation(ItemStack stack)`

---

<!-- docletmd:method -->
### `public void initializeClient(Consumer<IClientItemExtensions> consumer)`

---

<!-- docletmd:method -->
### `public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand)`

---

<!-- docletmd:method -->
### `public boolean canAttackBlock(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer)`

---
