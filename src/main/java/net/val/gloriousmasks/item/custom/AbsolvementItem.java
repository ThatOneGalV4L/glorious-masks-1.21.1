package net.val.gloriousmasks.item.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.val.gloriousmasks.effect.ModEffects;
import net.val.gloriousmasks.enchantments.ModEnchantments;
import net.val.gloriousmasks.util.GloriousMasksSounds;
import net.val.gloriousmasks.util.ModRarities;

import java.util.List;

import static net.val.gloriousmasks.item.custom.GoldenPanItem.hasEnchantmentKey;

public class AbsolvementItem extends RustedSwordItem {

    private static final int CLOT_DURATION_TICKS = 100;
    private static final int COOLDOWN_TICKS = 2400;

    private final ModRarities rarity;


    public AbsolvementItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed,
                           Item.Settings settings, ModRarities rarity) {
        super(toolMaterial, attackDamage, attackSpeed, settings, rarity);
        this.rarity = rarity;
    }
    public static boolean bypassesAbsorption(DamageSource source) {
        Entity attacker = source.getAttacker();

        if (attacker instanceof LivingEntity livingAttacker) {
            return livingAttacker.getMainHandStack().getItem() instanceof AbsolvementItem;
        }
        return false;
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
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        if (!(entity instanceof PlayerEntity playerTarget)) {
            return ActionResult.PASS;
        }
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return ActionResult.FAIL;
        }
        World world = user.getWorld();
        if (!world.isClient) {
            playerTarget.addStatusEffect(
                    new StatusEffectInstance(ModEffects.CLOT, CLOT_DURATION_TICKS, 0),
                    user
            );
            world.playSound(
                    null,
                    playerTarget.getX(),
                    playerTarget.getY(),
                    playerTarget.getZ(),
                    SoundEvents.ITEM_BOOK_PAGE_TURN,
                    SoundCategory.PLAYERS,
                    1.0F,
                    (float) (0.7F + user.getRandom().nextGaussian() / 10f)
            );
            world.playSound(
                    null,
                    playerTarget.getX(),
                    playerTarget.getY(),
                    playerTarget.getZ(),
                    SoundEvents.ENTITY_PLAYER_HURT_SWEET_BERRY_BUSH,
                    SoundCategory.PLAYERS,
                    0.6F,
                    (float) (0.8F + user.getRandom().nextGaussian() / 10f)
            );
            user.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context,
                              List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.glorious-masks.absolvement"));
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
}