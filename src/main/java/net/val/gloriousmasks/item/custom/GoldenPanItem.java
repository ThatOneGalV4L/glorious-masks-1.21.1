package net.val.gloriousmasks.item.custom;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.item.ModItemGroups;
import net.val.gloriousmasks.item.ModItems;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModDamageTypes;
import net.val.gloriousmasks.util.ModDeathSource;
import net.val.gloriousmasks.util.ModRarities;
import net.val.gloriousmasks.util.Reverb;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class GoldenPanItem extends SwordItem implements CustomHitSoundItem, ModDeathSource {
    private static final WeakHashMap<PlayerEntity, Float> fallStarts = new WeakHashMap<>();
    private static final Queue<Runnable> pendingSlams = new ConcurrentLinkedQueue<>();
    private static final Queue<Runnable> pendingKillChecks = new ConcurrentLinkedQueue<>();
    private static final WeakHashMap<PlayerEntity, Integer> lastHurtTime = new WeakHashMap<>();
    private static final WeakHashMap<PlayerEntity, Integer> hitsTaken = new WeakHashMap<>();
    private static final WeakHashMap<LivingEntity, FallSnapshot> recentFallData = new WeakHashMap<>();
    private static final WeakHashMap<PlayerEntity, SpeedTracker> speedTrackers = new WeakHashMap<>();

    private static final float MIN_FALL_DISTANCE = 2.5f;
    private static final float SLAM_SOUND_THRESHOLD = 11.0f;
    private static final float PLUMMET_MIN_FALL = 2.0f;
    private static final int PLUMMET_WINDOW_TICKS = 5;
    private static final float PLUMMET_ANVIL_THRESHOLD = 5.0f;

    private static final String DENTS_KEY = "MNG_Dents";
    private static final String LAST_REPAIR_KEY = "MNG_LastRepairTick";
    public static final int MAX_DENTS = 5;
    private static final long TICKS_PER_REPAIR = 500L;
    private static final long TICKS_PER_REPAIR_WATER = 100L;
    private static final float DENT_PENALTY = 0.08f;
    private static final int HITS_TO_REPAIR = 2;

    private static final String FLINGS_KEY = "MNG_FlingCharges";
    private static final int MAX_FLINGS = 5;

    private static final Map<UUID, Long> suppressHitSoundTick = new HashMap<>();

    private final float attackDamage;
    private final ModRarities rarity;

    private record FallSnapshot(float peakDistance, long tick) {}

    private static class SpeedTracker {
        private final ArrayDeque<Vec3d> positions = new ArrayDeque<>();
        private World world;

        private void record(PlayerEntity player) {
            Vec3d pos = player.getPos();
            Vec3d last = positions.peekLast();
            if (player.getWorld() != world || player.hasVehicle() || (last != null && last.distanceTo(pos) > 8.0)) {
                positions.clear();
                world = player.getWorld();
            }
            positions.addLast(pos);
            while (positions.size() > 5) {
                positions.removeFirst();
            }
        }

        private float blocksPerSecond() {
            if (positions.size() < 2) return 0f;
            return (float) (positions.peekFirst().distanceTo(positions.peekLast()) / (positions.size() - 1) * 20.0);
        }
    }

    public GoldenPanItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed, Settings settings, ModRarities rarity) {
        super(
                toolMaterial,
                settings
                        .attributeModifiers(createPanAttributeModifiers())
                        .component(DataComponentTypes.TOOL, createPanToolComponent())
        );
        this.attackDamage = (float) attackDamage + toolMaterial.getAttackDamage();
        this.rarity = rarity;
    }

    private static AttributeModifiersComponent createPanAttributeModifiers() {
        return AttributeModifiersComponent.builder()
                .add(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(
                                BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                5.0,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .add(
                        EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(
                                BASE_ATTACK_SPEED_MODIFIER_ID,
                                -1.8,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .build();
    }

    private static ToolComponent createPanToolComponent() {
        return new ToolComponent(
                List.of(
                        ToolComponent.Rule.ofAlwaysDropping(List.of(Blocks.COBWEB), 15.0F),
                        ToolComponent.Rule.of(BlockTags.SWORD_EFFICIENT, 1.5F)
                ),
                1.0F,
                2
        );
    }

    static boolean hasEnchantmentKey(ItemStack stack, RegistryKey<Enchantment> key) {
        for (RegistryEntry<Enchantment> entry : EnchantmentHelper.getEnchantments(stack).getEnchantments()) {
            if (entry.matchesKey(key)) {
                return true;
            }
        }
        return false;
    }

    public static int getDents(ItemStack stack) {
        NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (customData == null) return 0;
        return MathHelper.clamp(customData.copyNbt().getInt(DENTS_KEY), 0, MAX_DENTS);
    }

    public static void setDents(ItemStack stack, int dents) {
        int clamped = MathHelper.clamp(dents, 0, MAX_DENTS);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putInt(DENTS_KEY, clamped));
    }

    private static long getLastRepairTick(ItemStack stack) {
        NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
        return customData != null ? customData.copyNbt().getLong(LAST_REPAIR_KEY) : 0L;
    }

    public static void setLastRepairTick(ItemStack stack, long tick) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putLong(LAST_REPAIR_KEY, tick));
    }

    private static float getDentMultiplier(ItemStack stack) {
        return 1.0f - (getDents(stack) * DENT_PENALTY);
    }

    public static int getFlingCharges(ItemStack stack) {
        NbtComponent customData = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (customData == null) return 0;
        return MathHelper.clamp(customData.copyNbt().getInt(FLINGS_KEY), 0, MAX_FLINGS);
    }

    private static void setFlingCharges(ItemStack stack, int charges) {
        int clamped = MathHelper.clamp(charges, 0, MAX_FLINGS);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putInt(FLINGS_KEY, clamped));
    }

    public static boolean consumeFlingCharge(ItemStack stack) {
        int charges = getFlingCharges(stack);
        if (charges <= 0) return false;
        setFlingCharges(stack, charges - 1);
        return true;
    }

    private static boolean usesFlingCharges(ItemStack stack) {
        return hasEnchantmentKey(stack, ModEnchantments.SKULL);
    }

    public float getAttackDamage() {
        return this.attackDamage;
    }

    private static float effectiveFallDistance(LivingEntity entity) {
        float fd = entity.fallDistance;
        if (fd < PLUMMET_MIN_FALL && !entity.isOnGround()) {
            double vy = entity.getVelocity().y;
            if (vy < -0.5) {
                fd = Math.min((float) (vy * vy * 6.25), 20.0f);
            }
        }
        return fd;
    }

    private static boolean isWearingElytra(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ElytraItem;
    }

    private static boolean isSlamBlocked(PlayerEntity player) {
        if (player.hasStatusEffect(StatusEffects.SLOW_FALLING) || player.isTouchingWater()) return true;
        return player.getWorld().getStatesInBox(player.getBoundingBox()).anyMatch(state -> state.isOf(Blocks.COBWEB));
    }

    public static float getSpeed(PlayerEntity player) {
        SpeedTracker tracker = speedTrackers.get(player);
        return tracker != null ? tracker.blocksPerSecond() : 0f;
    }

    public static void suppressNextHitSound(PlayerEntity player) {
        suppressHitSoundTick.put(player.getUuid(), player.getWorld().getTime());
    }

    public static boolean consumeHitSoundSuppression(PlayerEntity player) {
        Long tick = suppressHitSoundTick.remove(player.getUuid());
        return tick != null && tick == player.getWorld().getTime();
    }

    @Override
    public Text getName(ItemStack stack) {
        Text baseName = super.getName(stack);
        if (hasEnchantmentKey(stack, ModEnchantments.REVERB)) {
            return baseName.copy().styled(style -> style.withColor(0x4DB6AC));
        }
        if (hasEnchantmentKey(stack, ModEnchantments.SKULL)) {
            return baseName.copy().styled(style -> style.withColor(0xA33E43));
        }
        if (hasEnchantmentKey(stack, ModEnchantments.HOME_RUN)) {
            return baseName.copy().styled(style -> style.withColor(0x6A4FA8));
        }
        if (hasEnchantmentKey(stack, ModEnchantments.CHEF)) {
            return baseName.copy().styled(style -> style.withColor(0xF0E6D2));
        }
        return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
    }

    @Override
    public void playHitSound(PlayerEntity player) {
        player.getWorld().playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                GloriousMasksSounds.ITEM_PAN_HIT,
                player.getSoundCategory(),
                1.0F,
                (float) (1.0F + player.getRandom().nextGaussian() / 10f)
        );
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        return 0;
    }

    @Override
    public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) {
        return !miner.isCreative();
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public DamageSource getKillSource(LivingEntity attacker, LivingEntity target) {
        return ModDamageTypes.pan(attacker, target);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.glorious-masks.golden_pan"));
        int dents = getDents(stack);
        if (dents > 0) {
            String label;
            int color;
            if (dents <= 2) {
                label = "Slightly Dented (" + dents + "/" + MAX_DENTS + ")";
                color = 0xFFD966;
            } else if (dents <= 4) {
                label = "Dented (" + dents + "/" + MAX_DENTS + ")";
                color = 0xFF8C00;
            } else {
                label = "Heavily Dented (" + dents + "/" + MAX_DENTS + ")";
                color = 0xFF3333;
            }
            tooltip.add(Text.literal(label).setStyle(Style.EMPTY.withColor(color)));
        }
        if (usesFlingCharges(stack)) {
            tooltip.add(Text.literal("Fling Charges: " + getFlingCharges(stack) + "/" + MAX_FLINGS)
                    .setStyle(Style.EMPTY.withColor(0x888888)));
        }
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (clickType != ClickType.RIGHT || !otherStack.isOf(ModItems.NUGGET)) return false;
        if (!slot.canTakePartial(player) || !usesFlingCharges(stack)) return false;
        int charges = getFlingCharges(stack);
        if (charges >= MAX_FLINGS) {
            player.playSound(SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value(), 0.8f, 0.6f);
            return true;
        }
        setFlingCharges(stack, charges + 1);
        otherStack.decrement(1);
        player.playSound(SoundEvents.ITEM_BOTTLE_FILL_DRAGONBREATH, 0.8f, 0.7f + player.getRandom().nextFloat() * 0.4f);
        return true;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return false;
    }

    @Override
    public int getEnchantability() {
        return 25;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (hasEnchantmentKey(stack, ModEnchantments.REVERB)) {
            if (user.isSneaking()) {
                if (!world.isClient && user instanceof ServerPlayerEntity holder && Reverb.releaseAll(holder)) {
                    return TypedActionResult.success(stack);
                }
                return TypedActionResult.pass(stack);
            }
            if (!world.isClient && user instanceof ServerPlayerEntity holder) {
                Reverb.startBarrage(holder);
            }
            user.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }
        return TypedActionResult.pass(stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!world.isClient && user instanceof PlayerEntity player) {
            Reverb.stopBarrage(player);
        }
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world.isClient || !(user instanceof ServerPlayerEntity holder)) return;
        if (!hasEnchantmentKey(stack, ModEnchantments.REVERB)) return;
        int elapsed = this.getMaxUseTime(stack, user) - remainingUseTicks;
        if (!Reverb.tickBarrage(holder, elapsed)) {
            holder.stopUsingItem();
        }
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.NONE;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    private static void spawnGroundParticles(ServerWorld serverWorld, Vec3d pos, float totalBonus) {
        BlockPos belowTarget = BlockPos.ofFloored(pos.x, pos.y, pos.z).down();
        BlockState groundBlock = serverWorld.getBlockState(belowTarget);
        if (groundBlock.isAir()) {
            groundBlock = Blocks.STONE.getDefaultState();
        }
        BlockStateParticleEffect fallbackParticle = new BlockStateParticleEffect(ParticleTypes.BLOCK, groundBlock);

        int particlesPerPos = MathHelper.clamp((int) (totalBonus * 0.8f), 3, 20);
        float maxRadius = MathHelper.clamp(totalBonus * 0.2f, 1.5f, 4.5f);
        int radiusCeil = (int) maxRadius + 1;

        for (int dx = -radiusCeil; dx <= radiusCeil; dx++) {
            for (int dz = -radiusCeil; dz <= radiusCeil; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > maxRadius) continue;

                BlockPos samplePos = belowTarget.add(dx, 0, dz);
                BlockState sampleBlock = serverWorld.getBlockState(samplePos);
                BlockStateParticleEffect localParticle = sampleBlock.isAir()
                        ? fallbackParticle
                        : new BlockStateParticleEffect(ParticleTypes.BLOCK, sampleBlock);

                serverWorld.spawnParticles(
                        localParticle,
                        pos.x + dx, pos.y + 0.1, pos.z + dz,
                        particlesPerPos,
                        0.3, 0.1, 0.3,
                        0.15
                );
            }
        }
    }

    private static void queueKillRepair(ItemStack weapon, LivingEntity target, ServerWorld world) {
        pendingKillChecks.offer(() -> {
            if (!target.isAlive()) {
                int curDents = getDents(weapon);
                if (curDents > 0) {
                    setDents(weapon, curDents - 2);
                    setLastRepairTick(weapon, world.getTime());

                    world.playSound(
                            null,
                            target.getX(), target.getY(), target.getZ(),
                            SoundEvents.BLOCK_ANVIL_USE,
                            SoundCategory.PLAYERS,
                            0.6f, 1.3f
                    );
                }
            }
        });
    }

    private static void slamImpact(PlayerEntity player, LivingEntity target, ServerWorld world, float shockwaveDamage, float totalBonus) {
        DamageSource source = world.getDamageSources().playerAttack(player);
        Vec3d pos = target.getPos();

        Box area = new Box(pos.add(-3, -1, -3), pos.add(3, 2, 3));
        List<LivingEntity> nearby = world.getNonSpectatingEntities(LivingEntity.class, area);
        for (LivingEntity near : nearby) {
            if (near != target && near != player && near.isAlive()) {
                near.damage(source, shockwaveDamage);
                Vec3d toNear = near.getPos().subtract(pos);
                double dist = toNear.length();
                if (dist > 0) {
                    Vec3d knockDir = toNear.normalize();
                    float knockStrength = Math.min(totalBonus * 0.04f, 1.8f);
                    near.addVelocity(
                            knockDir.x * knockStrength,
                            0.2f + knockStrength * 0.1f,
                            knockDir.z * knockStrength
                    );
                    near.velocityModified = true;
                }
            }
        }

        world.spawnParticles(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                pos.x, pos.y + 0.5, pos.z,
                18, 0.4, 0.3, 0.4, 0.02
        );

        spawnGroundParticles(world, pos, totalBonus);
    }

    public static void reverbImpact(PlayerEntity holder, LivingEntity target, ServerWorld world, float damage, float fall) {
        slamImpact(holder, target, world, damage * 0.25f, damage);
        if (fall >= SLAM_SOUND_THRESHOLD) {
            world.playSound(null, target.getX(), target.getY(), target.getZ(),
                    GloriousMasksSounds.ITEM_PAN_SUPERSLAM, SoundCategory.PLAYERS, 6.0f, 1.0f);
        } else {
            world.playSound(null, target.getX(), target.getY(), target.getZ(),
                    GloriousMasksSounds.ITEM_PAN_HIT, SoundCategory.PLAYERS, 1.2f, 0.7f);
        }
    }

    public static void registerCallbacks() {
        Reverb.registerCallbacks();

        ServerTickEvents.START_SERVER_TICK.register(server -> {
            Runnable task;
            while ((task = pendingSlams.poll()) != null) {
                task.run();
            }

            Runnable killCheck;
            while ((killCheck = pendingKillChecks.poll()) != null) {
                killCheck.run();
            }

            for (var player : server.getPlayerManager().getPlayerList()) {
                speedTrackers.computeIfAbsent(player, p -> new SpeedTracker()).record(player);

                ItemStack weapon = player.getMainHandStack();
                if (!(weapon.getItem() instanceof GoldenPanItem)) {
                    fallStarts.remove(player);
                    lastHurtTime.remove(player);
                    hitsTaken.remove(player);
                    continue;
                }

                ServerWorld serverWorld = player.getServerWorld();

                boolean falling = !player.isOnGround() && player.getVelocity().y < -0.08;
                if (isWearingElytra(player) || player.isOnGround() || isSlamBlocked(player)) {
                    fallStarts.remove(player);
                } else if (falling && !fallStarts.containsKey(player)) {
                    fallStarts.put(player, (float) player.getY());
                }

                if (player.fallDistance > 0) {
                    player.fallDistance = 0;
                }

                int dents = getDents(weapon);
                if (dents > 0) {
                    long worldTime = serverWorld.getTime();
                    long lastRepair = getLastRepairTick(weapon);
                    long interval = player.isTouchingWater() ? TICKS_PER_REPAIR_WATER : TICKS_PER_REPAIR;
                    if (lastRepair == 0L) {
                        setLastRepairTick(weapon, worldTime);
                    } else if (worldTime - lastRepair >= interval) {
                        setDents(weapon, dents - 1);
                        setLastRepairTick(weapon, worldTime);
                    }
                }

                int prevHurt = lastHurtTime.getOrDefault(player, 0);
                int currHurt = player.hurtTime;
                lastHurtTime.put(player, currHurt);

                if (prevHurt == 0 && currHurt > 0) {
                    int currentDents = getDents(weapon);
                    if (currentDents > 0) {
                        int hits = hitsTaken.getOrDefault(player, 0) + 1;
                        if (hits >= HITS_TO_REPAIR) {
                            setDents(weapon, currentDents - 1);
                            setLastRepairTick(weapon, serverWorld.getTime());
                            hitsTaken.put(player, 0);
                            serverWorld.playSound(
                                    null,
                                    player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.BLOCK_ANVIL_USE,
                                    player.getSoundCategory(),
                                    0.6f, 1.3f
                            );
                        } else {
                            hitsTaken.put(player, hits);
                        }
                    }
                }

                if (hasEnchantmentKey(weapon, ModEnchantments.HOME_RUN)) {
                    long currentTick = serverWorld.getTime();
                    List<LivingEntity> nearbyTargets = serverWorld.getNonSpectatingEntities(
                            LivingEntity.class,
                            player.getBoundingBox().expand(7.0)
                    );
                    for (LivingEntity nearbyTarget : nearbyTargets) {
                        if (nearbyTarget == player) continue;
                        float eff = effectiveFallDistance(nearbyTarget);
                        if (eff >= PLUMMET_MIN_FALL) {
                            FallSnapshot existing = recentFallData.get(nearbyTarget);
                            float peak = (existing != null)
                                    ? Math.max(existing.peakDistance(), eff)
                                    : eff;
                            recentFallData.put(nearbyTarget, new FallSnapshot(peak, currentTick));
                        }
                    }
                }
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient) return TypedActionResult.pass(player.getStackInHand(hand));

            ItemStack heldItem = player.getStackInHand(hand);
            if (!heldItem.isOf(Items.EXPERIENCE_BOTTLE)) {
                return TypedActionResult.pass(heldItem);
            }

            ItemStack mainHand = player.getMainHandStack();
            if (!(mainHand.getItem() instanceof GoldenPanItem)) {
                return TypedActionResult.pass(heldItem);
            }

            int dents = getDents(mainHand);
            if (dents == 0) return TypedActionResult.pass(heldItem);

            if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.pass(heldItem);

            setDents(mainHand, dents - 1);
            setLastRepairTick(mainHand, serverWorld.getTime());

            if (!player.isCreative()) heldItem.decrement(1);

            serverWorld.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, player.getSoundCategory(), 1f, 1f);

            return TypedActionResult.success(heldItem);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (hand != Hand.MAIN_HAND || world.isClient || !(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }
            ItemStack weapon = player.getMainHandStack();
            if (!(weapon.getItem() instanceof GoldenPanItem)) {
                return ActionResult.PASS;
            }
            if (!(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

            Float startY = fallStarts.remove(player);
            float fallDistance = (startY != null && !isSlamBlocked(player))
                    ? Math.max(0f, startY - (float) player.getY())
                    : 0f;

            float speed = getSpeed(player);
            if (hasEnchantmentKey(weapon, ModEnchantments.CHEF) && isWearingElytra(player) && speed >= 14.0f) {
                float slamDamage = Math.min(speed * speed * 0.041f, 50.0f);
                final LivingEntity slamTarget = target;
                pendingSlams.offer(() -> {
                    if (slamTarget.isAlive()) {
                        slamTarget.hurtTime = 0;
                        slamTarget.timeUntilRegen = 0;
                        slamTarget.damage(ModDamageTypes.pan(player, slamTarget), slamDamage);
                    }
                });

                DamageSource source = serverWorld.getDamageSources().playerAttack(player);
                float baseDamage = (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
                float totalWeaponDamage = EnchantmentHelper.getDamage(serverWorld, weapon, target, source, baseDamage);
                slamImpact(player, target, serverWorld, totalWeaponDamage * 0.80f, slamDamage);

                if (speed >= 25.0f) {
                    serverWorld.playSound(
                            null,
                            target.getX(), target.getY(), target.getZ(),
                            GloriousMasksSounds.ITEM_PAN_SUPERSLAM,
                            SoundCategory.PLAYERS,
                            6.0f, 1.0f
                    );
                } else if (weapon.getItem() instanceof CustomHitSoundItem hitSoundItem) {
                    hitSoundItem.playHitSound(player);
                }

                queueKillRepair(weapon, target, serverWorld);
                return ActionResult.PASS;
            }

            if (fallDistance < MIN_FALL_DISTANCE) {
                final LivingEntity capturedTarget = target;
                final ItemStack capturedWeapon = weapon;

                if (hasEnchantmentKey(capturedWeapon, ModEnchantments.HOME_RUN)) {
                    long currentTick = serverWorld.getTime();
                    FallSnapshot snapshot = recentFallData.get(capturedTarget);
                    float effectiveFall = effectiveFallDistance(capturedTarget);
                    if (snapshot != null && currentTick - snapshot.tick() <= PLUMMET_WINDOW_TICKS) {
                        effectiveFall = Math.max(effectiveFall, snapshot.peakDistance());
                    }
                    if (effectiveFall >= PLUMMET_MIN_FALL) {
                        final float finalEffectiveFall = effectiveFall;
                        final float plummetBonus = (finalEffectiveFall * 3.2f + 4.0f) * getDentMultiplier(capturedWeapon);
                        final Vec3d capturedLookVec = player.getRotationVec(1.0f);
                        recentFallData.remove(capturedTarget);
                        pendingSlams.offer(() -> {
                            if (!capturedTarget.isAlive()) return;
                            capturedTarget.hurtTime = 0;
                            capturedTarget.timeUntilRegen = 0;
                            capturedTarget.damage(ModDamageTypes.pan(player, capturedTarget), plummetBonus);

                            Vec3d pos = capturedTarget.getPos();
                            Vec3d horizontal = new Vec3d(capturedLookVec.x, 0, capturedLookVec.z);
                            float blastPower = MathHelper.clamp(finalEffectiveFall * 0.35f + 2.0f, 3.0f, 6.0f);
                            float blastVertical = MathHelper.clamp(finalEffectiveFall * 0.08f + 0.9f, 0.9f, 1.5f);
                            Vec3d launch = horizontal.lengthSquared() > 0.001
                                    ? horizontal.normalize().multiply(blastPower)
                                    : new Vec3d(blastPower, 0, 0);
                            capturedTarget.setVelocity(launch.x, blastVertical, launch.z);
                            capturedTarget.velocityModified = true;
                            if (capturedTarget instanceof ServerPlayerEntity serverPlayer) {
                                serverPlayer.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(serverPlayer));
                            }

                            serverWorld.spawnParticles(
                                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                                    pos.x, pos.y + 0.5, pos.z,
                                    18, 0.4, 0.3, 0.4, 0.02
                            );
                            spawnGroundParticles(serverWorld, pos, plummetBonus);

                            if (finalEffectiveFall >= PLUMMET_ANVIL_THRESHOLD) {
                                serverWorld.playSound(
                                        null,
                                        pos.x, pos.y, pos.z,
                                        SoundEvents.BLOCK_ANVIL_LAND,
                                        SoundCategory.PLAYERS,
                                        6.0f, 0.85f
                                );
                            }
                        });
                    }
                }

                queueKillRepair(capturedWeapon, capturedTarget, serverWorld);

                if (!consumeHitSoundSuppression(player) && weapon.getItem() instanceof CustomHitSoundItem hitSoundItem) {
                    hitSoundItem.playHitSound(player);
                }

                return ActionResult.PASS;
            }

            float cooldown = player.getAttackCooldownProgress(0.5f);
            if (cooldown <= 0.65f) {
                if (!consumeHitSoundSuppression(player) && weapon.getItem() instanceof CustomHitSoundItem hitSoundItem) {
                    hitSoundItem.playHitSound(player);
                }
                return ActionResult.PASS;
            }

            float dentMultiplier = getDentMultiplier(weapon);
            final float baseFallBonus = fallDistance * 0.45f;
            final float skullBonus = hasEnchantmentKey(weapon, ModEnchantments.SKULL)
                    ? (fallDistance * 1.50f + 6.0f)
                    : 0f;
            final float totalBonus = (baseFallBonus + skullBonus) * dentMultiplier;

            boolean hasReverb = hasEnchantmentKey(weapon, ModEnchantments.REVERB) && player instanceof ServerPlayerEntity;
            if (hasEnchantmentKey(weapon, ModEnchantments.REVERB)
                    && player instanceof ServerPlayerEntity holder) {
                float hitDamage = (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                        * (0.2f + cooldown * cooldown * 0.8f)
                        + EnchantmentHelper.getDamage(
                        serverWorld,
                        weapon,
                        target,
                        serverWorld.getDamageSources().playerAttack(player),
                        0.0f
                );
                if (cooldown > 0.9f) {
                    hitDamage *= 1.5f;
                }
                Reverb.mark(holder, target, hitDamage + totalBonus, fallDistance);
                queueKillRepair(weapon, target, serverWorld);
                player.resetLastAttackedTicks();

                return ActionResult.FAIL;
            }
            int currentDents = getDents(weapon);
            if (currentDents < MAX_DENTS) {
                setDents(weapon, currentDents + 1);
            }
            setLastRepairTick(weapon, serverWorld.getTime());


            final LivingEntity slamTarget = target;
            final ItemStack slamWeapon = weapon;

            pendingSlams.offer(() -> {
                if (slamTarget.isAlive()) {
                    slamTarget.hurtTime = 0;
                    slamTarget.timeUntilRegen = 0;
                    slamTarget.damage(ModDamageTypes.pan(player, slamTarget), totalBonus);
                    if (!slamTarget.isAlive()) {
                        int curDents = getDents(slamWeapon);
                        if (curDents > 0) {
                            setDents(slamWeapon, curDents - 2);
                            setLastRepairTick(slamWeapon, serverWorld.getTime());
                            serverWorld.playSound(
                                    null,
                                    slamTarget.getX(), slamTarget.getY(), slamTarget.getZ(),
                                    SoundEvents.BLOCK_ANVIL_USE,
                                    SoundCategory.PLAYERS,
                                    0.6f, 1.3f
                            );
                        }
                    }
                }
            });

            DamageSource source = serverWorld.getDamageSources().playerAttack(player);
            float baseDamage = (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
            float totalWeaponDamage = EnchantmentHelper.getDamage(serverWorld, weapon, target, source, baseDamage);
            float shockwaveDamage = (totalWeaponDamage * 0.80f) + (fallDistance * 0.10f * 0.90f);

            Vec3d pos = target.getPos();
            slamImpact(player, target, serverWorld, shockwaveDamage, totalBonus);

            boolean canLaunch = !usesFlingCharges(weapon) || consumeFlingCharge(weapon);
            if (canLaunch) {
                float launchVelocity = Math.min(fallDistance * 0.50f, 1.5f);
                player.setVelocity(player.getVelocity().x, launchVelocity, player.getVelocity().z);
                player.velocityModified = true;
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(serverPlayer));
                }
            }

            if (fallDistance >= SLAM_SOUND_THRESHOLD) {
                suppressNextHitSound(player);
                serverWorld.playSound(
                        null,
                        pos.x, pos.y, pos.z,
                        GloriousMasksSounds.ITEM_PAN_SUPERSLAM,
                        SoundCategory.PLAYERS,
                        6.0f, 1.0f
                );
            } else if (!consumeHitSoundSuppression(player) && weapon.getItem() instanceof CustomHitSoundItem hitSoundItem) {
                hitSoundItem.playHitSound(player);
            }

            return ActionResult.PASS;
        });

    }

}