package vn.an.fakespawner;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class FakeSpawnerClient implements ClientModInitializer {
    public static final String MOD_ID = "fakespawner";
    public static final KeyBinding.Category CATEGORY =
        KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    public static KeyBinding OPEN_GUI_KEY;
    public static KeyBinding GIVE_SPAWNER_KEY;
    public static int STACK_COUNT = 3;

    public static ItemStack createDisplaySpawner(int count) {
        ItemStack stack = new ItemStack(Items.SPAWNER, count);
        stack.set(
            DataComponentTypes.CUSTOM_NAME,
            Text.literal("Lồng triệu hồi Skeleton")
                .setStyle(Style.EMPTY.withItalic(false).withColor(Formatting.LIGHT_PURPLE))
        );
        return stack;
    }

    @Override
    public void onInitializeClient() {
        OPEN_GUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fakespawner.open_gui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
        ));

        GIVE_SPAWNER_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fakespawner.give_spawner",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
        ));

        // Chuột phải vào spawner -> mở GUI "3 Skeleton"
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient() && world.getBlockState(hitResult.getBlockPos()).isOf(Blocks.SPAWNER)) {
                FakeSpawnerGui.open(MinecraftClient.getInstance(), STACK_COUNT);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        // Đập spawner -> hiện actionbar "Bạn đã đập 3 Lồng triệu hồi Skeleton. Còn lại: (0)"
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (world.isClient() && world.getBlockState(pos).isOf(Blocks.SPAWNER)) {
                player.sendMessage(
                    Text.literal("Bạn đã đập ")
                        .setStyle(Style.EMPTY.withColor(Formatting.RED))
                        .append(Text.literal(String.valueOf(STACK_COUNT)).setStyle(Style.EMPTY.withColor(Formatting.GOLD)))
                        .append(Text.literal(" Lồng triệu hồi Skeleton. Còn lại: ").setStyle(Style.EMPTY.withColor(Formatting.RED)))
                        .append(Text.literal("(0)").setStyle(Style.EMPTY.withColor(Formatting.DARK_GRAY))),
                    true
                );
            }
            return ActionResult.PASS;
        });

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.isOf(Items.SPAWNER)) {
                Text customName = stack.get(DataComponentTypes.CUSTOM_NAME);
                if (customName != null && customName.getString().contains("Lồng triệu hồi")) {
                    boolean hasLore = lines.stream()
                        .anyMatch(l -> l.getString().contains("Interact with Spawn Egg"));
                    if (!hasLore) {
                        lines.add(
                            Text.literal("Interact with Spawn Egg: ")
                                .setStyle(Style.EMPTY.withItalic(false).withColor(Formatting.GRAY))
                        );
                        lines.add(
                            Text.literal("Sets Mob Type")
                                .setStyle(Style.EMPTY.withItalic(false).withColor(Formatting.BLUE))
                        );
                    }
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Tự động spawn Arrow & Bone ảo mỗi 5 - 15 giây ngay cả khi chưa mở GUI
            FakeSpawnerGui.tickVirtualSpawner();

            while (OPEN_GUI_KEY.wasPressed()) {
                if (client.player != null) {
                    FakeSpawnerGui.open(client, STACK_COUNT);
                }
            }
            while (GIVE_SPAWNER_KEY.wasPressed()) {
                if (client.player != null) {
                    client.player.getInventory().insertStack(createDisplaySpawner(STACK_COUNT));
                    client.player.sendMessage(
                        Text.literal("Lồng triệu hồi Skeleton")
                            .setStyle(Style.EMPTY.withColor(Formatting.LIGHT_PURPLE)),
                        true
                    );
                }
            }
        });
    }
}
