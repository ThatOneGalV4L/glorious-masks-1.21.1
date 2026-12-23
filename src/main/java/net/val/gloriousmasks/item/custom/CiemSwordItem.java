package net.val.gloriousmasks.item.custom;

import java.util.List;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.item.ModItems;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModRarities;

import static net.val.gloriousmasks.item.custom.GoldenPanItem.hasEnchantmentKey;

public class CiemSwordItem extends RustedSwordItem {
    private final ModRarities rarity;
    public CiemSwordItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed,
                         Item.Settings settings, ModRarities rarity) {
        super(toolMaterial, attackDamage, attackSpeed, settings, rarity);
        this.rarity = rarity;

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
                    GloriousMasksSounds.ITEM_RUSTED_HIT,
                    SoundCategory.PLAYERS,
                    0.7F,
                    (float) (1.0F + attacker.getRandom().nextGaussian() / 10f)
            );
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
    public int getEnchantability() {
        return 25;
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
        return baseName;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (hand == Hand.MAIN_HAND
                && user.isSneaking() && user.getOffHandStack().isOf(ModItems.CIEMSHEATHE)) {
            if (!world.isClient) {
                user.setStackInHand(Hand.MAIN_HAND, user.getMainHandStack().copyComponentsToNewStack(ModItems.CIEMSHEATHED, 1));
                user.getOffHandStack().decrement(1);
                world.playSound(
                        null,
                        user.getX(),
                        user.getY(),
                        user.getZ(),
                        SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
                        SoundCategory.PLAYERS,
                        1.0F,
                        (float) (1.1F + user.getRandom().nextGaussian() / 10f)
                );
            }
            return TypedActionResult.success(user.getMainHandStack(), world.isClient);
        }
        return super.use(world, user, hand);
    }
}