package vn.an.fakespawner;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FakeSpawnerGui extends GenericContainerScreen {
    private static final Random RANDOM = new Random();
    private static final int ITEMS_PER_PAGE = 45;
    private static final int MAX_STORAGE = 9000;
    private static final int MAX_EXP = 9000;

    public static int storedArrows = 3;
    public static int storedBones = 3;
    public static int storedExp = 20;
    public static long nextSpawnTimeMs = System.currentTimeMillis() + (5000 + RANDOM.nextInt(10001));
    public static FakeSpawnerGui activeInstance = null;

    private int currentPage = 1;
    private final int stackCount;

    public FakeSpawnerGui(GenericContainerScreenHandler handler, PlayerInventory inventory, Text title, int stackCount) {
        super(handler, inventory, title);
        this.stackCount = stackCount;
        refreshGui();
    }

    public static void tickVirtualSpawner() {
        long now = System.currentTimeMillis();
        if (now >= nextSpawnTimeMs) {
            int total = storedArrows + storedBones;
            if (total < MAX_STORAGE) {
                int dropCount = 6 + RANDOM.nextInt(7);
                int addArrows = RANDOM.nextInt(dropCount + 1);
                int addBones = dropCount - addArrows;

                int spaceLeft = MAX_STORAGE - total;
                if (addArrows + addBones > spaceLeft) {
                    addArrows = Math.min(addArrows, spaceLeft);
                    addBones = Math.max(0, spaceLeft - addArrows);
                }
                storedArrows += addArrows;
                storedBones += addBones;
            }
            if (storedExp < MAX_EXP) {
                int expDrop = 3 + RANDOM.nextInt(13);
                storedExp = Math.min(MAX_EXP, storedExp + expDrop);
            }
            nextSpawnTimeMs = now + (5000 + RANDOM.nextInt(10001));
            if (activeInstance != null) {
                activeInstance.refreshGui();
            }
        }
    }

    public static void open(MinecraftClient client, int stackCount) {
        if (client.player == null) return;
        SimpleInventory inv = new SimpleInventory(54);
        GenericContainerScreenHandler handler = new GenericContainerScreenHandler(
            ScreenHandlerType.GENERIC_9X6,
            0,
            client.player.getInventory(),
            inv,
            6
        );
        Text title = Text.literal(stackCount + " Skeleton");
        FakeSpawnerGui screen = new FakeSpawnerGui(handler, client.player.getInventory(), title, stackCount);
        activeInstance = screen;
        client.setScreen(screen);
    }

    @Override
    public void removed() {
        super.removed();
        if (activeInstance == this) {
            activeInstance = null;
        }
    }

    private Text styled(String s, Formatting color) {
        return Text.literal(s).setStyle(Style.EMPTY.withItalic(false).withColor(color));
    }

    private ItemStack makeItem(Item item, Text name) {
        ItemStack stack = new ItemStack(item);
        stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, name);
        return stack;
    }

    private String formatK(int val) {
        return (val >= 1000) ? (val / 1000) + "K" : String.valueOf(val);
    }

    private List<ItemStack> buildVirtualStacks() {
        List<ItemStack> list = new ArrayList<>();
        int arrowsLeft = storedArrows;
        while (arrowsLeft > 0) {
            int cnt = Math.min(64, arrowsLeft);
            list.add(new ItemStack(Items.ARROW, cnt));
            arrowsLeft -= cnt;
        }
        int bonesLeft = storedBones;
        while (bonesLeft > 0) {
            int cnt = Math.min(64, bonesLeft);
            list.add(new ItemStack(Items.BONE, cnt));
            bonesLeft -= cnt;
        }
        return list;
    }

    public void refreshGui() {
        var inv = this.handler.getInventory();
        for (int i = 0; i < 54; i++) {
            inv.setStack(i, ItemStack.EMPTY);
        }

        List<ItemStack> allStacks = buildVirtualStacks();
        int start = (currentPage - 1) * ITEMS_PER_PAGE;
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int idx = start + i;
            if (idx < allStacks.size()) {
                inv.setStack(i, allStacks.get(idx));
            }
        }

        int totalItems = storedArrows + storedBones;

        inv.setStack(45, makeItem(
            Items.ARROW,
            Text.empty()
                .append(styled("TRANG TRƯỚC ", Formatting.YELLOW))
                .append(styled("(" + currentPage + ")", Formatting.WHITE))
        ));
        inv.setStack(46, makeItem(Items.GRAY_STAINED_GLASS_PANE, Text.literal(" ")));
        inv.setStack(47, makeItem(
            Items.EXPERIENCE_BOTTLE,
            styled("NHẬN EXP (" + storedExp + "/" + formatK(MAX_EXP) + ")", Formatting.GREEN)
        ));
        inv.setStack(48, makeItem(Items.BUNDLE, styled("LẤY TẤT CẢ", Formatting.GREEN)));
        inv.setStack(49, makeItem(
            Items.SPAWNER,
            styled("THÔNG TIN (" + totalItems + "/" + formatK(MAX_STORAGE) + ")", Formatting.GREEN)
        ));
        inv.setStack(50, makeItem(Items.EMERALD, styled("BÁN TẤT CẢ", Formatting.GREEN)));
        inv.setStack(51, makeItem(Items.GRAY_STAINED_GLASS_PANE, Text.literal(" ")));
        inv.setStack(52, makeItem(Items.DROPPER, styled("VỨT HẾT RA ĐẤT", Formatting.GREEN)));
        inv.setStack(53, makeItem(
            Items.ARROW,
            Text.empty()
                .append(styled("TRANG TIẾP THEO ", Formatting.GREEN))
                .append(styled("(" + currentPage + ")", Formatting.WHITE))
        ));
    }
}
