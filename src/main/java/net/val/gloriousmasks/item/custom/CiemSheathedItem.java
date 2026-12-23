
package net.val.gloriousmasks.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.item.ModItems;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModDeathSource;
import net.val.gloriousmasks.util.ModDamageTypes;
import net.val.gloriousmasks.util.ModRarities;

import java.util.List;

import static net.val.gloriousmasks.item.custom.GoldenPanItem.hasEnchantmentKey;

public class CiemSheathedItem extends SwordItem implements CustomHitSoundItem, ModDeathSource {

    private final ModRarities rarity;
    private final float attackDamage;

    public CiemSheathedItem(
            ToolMaterial toolMaterial,
            int attackDamage,
            float attackSpeed,
            Item.Settings settings,
            ModRarities rarity
    ) {
        super(toolMaterial, settings.attributeModifiers(createModifiers()));

        this.attackDamage = (float) attackDamage + toolMaterial.getAttackDamage();
        this.rarity = rarity;
    }

    private static AttributeModifiersComponent createModifiers() {
        return AttributeModifiersComponent.builder()
                .add(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(
                                Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                2.0,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .add(
                        EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(
                                Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                                -2.2,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .build();
    }

    public float getAttackDamage() {
        return this.attackDamage;
    }

    @Override
    public Text getName(ItemStack stack) {
        Text baseName = super.getName(stack);
        if (hasEnchantmentKey(stack, ModEnchantments.THRILL)) {
            return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
        }
        if (hasEnchantmentKey(stack, ModEnchantments.LOCKOUT)) {
            return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
        }
        return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
    }

    @Override
    public void playHitSound(PlayerEntity player) {
        player.getWorld().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ITEM_SHIELD_BLOCK,
                player.getSoundCategory(),
                0.7F,
                (float) (0.7F + player.getRandom().nextGaussian() / 10f)
        );
    }

    @Override
    public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) {
        return !miner.isCreative();
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        if (state.isOf(Blocks.COBWEB)) {
            return 15.0F;
        }
        return state.isIn(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        World world = attacker.getWorld();

        if (!world.isClient) {
            world.playSound(
                    null,
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    SoundEvents.ITEM_SHIELD_BLOCK,
                    SoundCategory.PLAYERS,
                    0.7F,
                    (float) (0.7F + attacker.getRandom().nextGaussian() / 10f)
            );
        }

        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public DamageSource getKillSource(LivingEntity attacker, LivingEntity target) {
        return ModDamageTypes.rusted(attacker, target);
    }

    @Override
    public boolean postMine(
            ItemStack stack,
            World world,
            BlockState state,
            BlockPos pos,
            LivingEntity miner
    ) {
        if (state.getHardness(world, pos) != 0.0F) {
            stack.damage(2, miner, EquipmentSlot.MAINHAND);
        }

        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context,
                              List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.glorious-masks.ciemsword"));
        tooltip.add(Text.translatable("tooltip.glorious-masks.kuthain"));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (hand == Hand.MAIN_HAND && user.isSneaking() && user.getOffHandStack().isEmpty()) {
            if (!world.isClient) {
                user.setStackInHand(Hand.MAIN_HAND, user.getMainHandStack().copyComponentsToNewStack(ModItems.CIEMSWORD, 1));
                user.setStackInHand(Hand.OFF_HAND, new ItemStack(ModItems.CIEMSHEATHE));

                world.playSound(
                        null,
                        user.getX(),
                        user.getY(),
                        user.getZ(),
                        SoundEvents.BLOCK_CHAIN_BREAK,
                        SoundCategory.PLAYERS,
                        1.0F,
                        (float) (1.4F + user.getRandom().nextGaussian() / 10f)
                );
            }
            return TypedActionResult.success(user.getMainHandStack(), world.isClient);
        }
        return super.use(world, user, hand);
    }
    public int getEnchantability() {
        return 0;
    }
}
