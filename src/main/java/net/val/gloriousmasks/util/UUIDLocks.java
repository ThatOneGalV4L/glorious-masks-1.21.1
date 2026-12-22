package net.val.gloriousmasks.util;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.val.gloriousmasks.item.ModItems;

import java.util.Map;
import java.util.UUID;

public class UUIDLocks {

    public static final UUID PAN_CRAFTABLE_UUID = UUID.fromString("033717fe-2d6b-4391-8aaa-ebc39e11aec2");
    public static final UUID ABSOLVEMENT_CRAFTABLE_UUID = UUID.fromString("2a437484-799d-439b-9574-63df2fe097fe");
    public static final UUID CIEM_CRAFTABLE_UUID = UUID.fromString("f8951f83-bfaf-4a75-80bf-000824037387");

    private static final Map<Item, UUID> LOCKED_ITEMS = Map.of(
            ModItems.GOLDEN_PAN, PAN_CRAFTABLE_UUID,
            ModItems.NULL, PAN_CRAFTABLE_UUID,
            ModItems.ABSOLVEMENT, ABSOLVEMENT_CRAFTABLE_UUID,
            ModItems.TOG_MASK, CIEM_CRAFTABLE_UUID,
            ModItems.CIEMSWORD, CIEM_CRAFTABLE_UUID
    );
    public static boolean canCraft(UUID playerUUID, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        UUID requiredUuid = LOCKED_ITEMS.get(stack.getItem());
        if (requiredUuid == null) {
            return true;
        }
        return requiredUuid.equals(playerUUID);
    }
}