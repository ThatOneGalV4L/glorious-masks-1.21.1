package net.val.gloriousmasks.item.custom;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModRarities;
import net.val.gloriousmasks.util.Parry;

import java.util.List;

public class BoneKnifeItem extends SwordItem implements CustomHitSoundItem {

    private final float attackDamage;
    private final ModRarities rarity;
    private static final int COOLDOWN_PARRIED_TICKS = 10;
    private static final int COOLDOWN_MISSED_TICKS = 20;


    public BoneKnifeItem(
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
                                4.0,
                                EntityAttributeModifier.Operation.ADD_VALUE
                        ),
                        AttributeModifierSlot.MAINHAND
                )
                .add(
                        EntityAttributes.GENERIC_ATTACK_SPEED,
                        new EntityAttributeModifier(
                                Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                                -1.8,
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
        return baseName.copy().setStyle(Style.EMPTY.withColor(rarity.color));
    }

    @Override
    public void playHitSound(PlayerEntity player) {
        player.getWorld().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                GloriousMasksSounds.ITEM_BONE_HIT,
                player.getSoundCategory(),
                0.7F,
                (float) (1.0F + player.getRandom().nextGaussian() / 10f)
        );
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack stack, BlockState state) {
        return 0;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return TypedActionResult.pass(user.getStackInHand(hand));
        }
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(user.getStackInHand(hand));
        }
        if (Parry.tryProjectileParry(user, world)) {
            user.swingHand(hand);
            user.getItemCooldownManager().set(this, COOLDOWN_PARRIED_TICKS);
        } else {
            user.getItemCooldownManager().set(this, COOLDOWN_MISSED_TICKS);
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }

    @Override
    public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) {
        return !miner.isCreative();
    }

    @Override
    public float getMiningSpeed(ItemStack stack, BlockState state) {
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
                    GloriousMasksSounds.ITEM_BONE_HIT,
                    SoundCategory.PLAYERS,
                    0.7F,
                    (float) (1.0F + attacker.getRandom().nextGaussian() / 10f)
            );
        }

        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
        return true;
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
    public void appendTooltip(
            ItemStack stack,
            Item.TooltipContext context,
            List<Text> tooltip,
            net.minecraft.item.tooltip.TooltipType type
    ) {
        tooltip.add(Text.translatable("tooltip.glorious-masks.bone_knife"));
        tooltip.add(Text.translatable("tooltip.glorious-masks.bone_knife.parry"));
    }

    @Override
    public int getEnchantability() {
        return 25;
    }
}