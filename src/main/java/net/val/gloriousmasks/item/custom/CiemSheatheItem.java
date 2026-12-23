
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.util.ModDamageTypes;
import net.val.gloriousmasks.util.ModDeathSource;
import net.val.gloriousmasks.util.ModRarities;

import java.util.List;

import static net.val.gloriousmasks.item.custom.GoldenPanItem.hasEnchantmentKey;

public class CiemSheatheItem extends ShieldItem implements CustomHitSoundItem, ModDeathSource {

    private final ModRarities rarity;
    private final float attackDamage;

    public CiemSheatheItem(
            ToolMaterial toolMaterial,
            int attackDamage,
            float attackSpeed,
            Item.Settings settings,
            ModRarities rarity
    ) {
        super(settings.attributeModifiers(createModifiers()));

        this.attackDamage = (float) attackDamage + toolMaterial.getAttackDamage();
        this.rarity = rarity;
    }

    private static AttributeModifiersComponent createModifiers() {
        return AttributeModifiersComponent.builder()
                .add(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE,
                        new EntityAttributeModifier(
                                Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                                0.0,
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
                .add(
                        EntityAttributes.GENERIC_MOVEMENT_SPEED,
                        new EntityAttributeModifier(
                                Identifier.of("glorious-masks", "sheathe_speed"),
                                0.02,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.OFFHAND
                )
                .add(
                        EntityAttributes.GENERIC_ARMOR,
                        new EntityAttributeModifier(
                                Identifier.of("glorious-masks", "sheathe_armor"),
                                1.5,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.OFFHAND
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
        tooltip.add(Text.translatable("tooltip.glorious-masks.sheathe"));
    }
    public int getEnchantability() {
        return 0;
    }
}
