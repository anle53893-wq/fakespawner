package vn.an.fakespawner;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeSpawnerData {
    public static final Map<BlockPos, String> PLACED_SPAWNERS = new HashMap<>();

    public static ItemStack createFakeSpawner(String mobName, int amount) {
        ItemStack stack = new ItemStack(Items.SPAWNER, Math.min(amount, 64));
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§dLồng triệu hồi " + mobName));
        stack.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("§7Tương tác với trứng lồng ra"),
                Text.literal("§8(Client-side Fake Spawner)")
        )));
        return stack;
    }
}
