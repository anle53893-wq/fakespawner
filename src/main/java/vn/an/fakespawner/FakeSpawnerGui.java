package vn.an.fakespawner;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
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

    // Kho ảo lưu chung trên client để tự cộng Arrow & Bone mỗi 5-15 giây
    public static int storedArrows = 3;
    public static int storedBones = 3;
    public static int storedExp = 20;
    public static long nextSpawnTimeMs = System.currentTimeMillis() + (5000 + RANDOM.nextInt(10001));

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
                int dropCount = 6 + RANDOM.nextInt(7); // 6 - 12 item mỗi lần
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
                int expDrop = 3 + RANDOM.nextInt(13); // 3 - 15 exp mỗi lần
                storedExp = Math.min(MAX_EXP, storedExp + expDrop);
            }
            // Đặt lịch lần spawn tiếp theo: 5 - 15 giây
            nextSpawnTimeMs = now + (5000 + RANDOM.nextInt(10001));
        }
    }

    public static void open(MinecraftClient client, int stackCount) {
        if (client.player == null) return;
        SimpleInventory inv = new SimpleInventory(54);
        GenericContainerScreenHandler handler = GenericContainerScreenHandler.createGeneric9x6(0, client.player.getInventory(), inv);
        Text title = Text.literal(stackCount + " Skeleton");
        client.setScreen(new FakeSpawnerGui(handler, client.player.getInventory(), title, stackCount));
    }

    private Text styled(String s, Formatting color) {
        return Text.literal(s).setStyle(Style.EMPTY.withItalic(false).withColor(color));
    }

    private ItemStack makeItem(Item item, Text name, List<Text> lore) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, name);
        if (lore != null && !lore.isEmpty()) {
            stack.set(DataComponentTypes.LORE, new LoreComponent(lore));
        }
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

    private void refreshGui() {
        var inv = this.handler.getInventory();
        for (int i = 0; i < 54; i++) {
            inv.setStack(i, ItemStack.EMPTY);
        }

        // Đổ Arrow & Bone ảo vào 45 ô trên (0..44) theo trang hiện tại
        List<ItemStack> allStacks = buildVirtualStacks();
        int start = (currentPage - 1) * ITEMS_PER_PAGE;
        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int idx = start + i;
            if (idx < allStacks.size()) {
                inv.setStack(i, allStacks.get(idx));
            }
        }

        int totalItems = storedArrows + storedBones;

        // Slot 45: TRANG TRƯỚC (1) - Arrow
        inv.setStack(45, makeItem(
            Items.ARROW,
            Text.empty()
                .append(styled("TRANG TRƯỚC ", Formatting.YELLOW))
                .append(styled("(" + currentPage + ")", Formatting.WHITE)),
            List.of(styled("BẤM VÀO ĐỂ QUAY VỀ TRANG TRƯỚC", Formatting.WHITE))
        ));

        // Slot 46: Gray Stained Glass Pane
        inv.setStack(46, makeItem(Items.GRAY_STAINED_GLASS_PANE, Text.literal(" "), List.of()));

        // Slot 47: NHẬN EXP - Experience Bottle
        inv.setStack(47, makeItem(
            Items.EXPERIENCE_BOTTLE,
            styled("NHẬN EXP", Formatting.GREEN),
            List.of(
                styled("BẤM VÀO ĐỂ NHẬN TOÀN BỘ EXP", Formatting.WHITE),
                Text.empty()
                    .append(styled("ĐANG CÓ: ", Formatting.WHITE))
                    .append(styled(storedExp + "/" + formatK(MAX_EXP), Formatting.GOLD))
            )
        ));

        // Slot 48: LẤY TẤT CẢ - Bundle
        inv.setStack(48, makeItem(
            Items.BUNDLE,
            styled("LẤY TẤT CẢ", Formatting.GREEN),
            List.of(styled("LẤY TẤT CẢ ITEM VỀ KHO ĐỒ CỦA BẠN", Formatting.WHITE))
        ));

        // Slot 49: THÔNG TIN - Spawner
        inv.setStack(49, makeItem(
            Items.SPAWNER,
            styled("THÔNG TIN", Formatting.GREEN),
            List.of(
                Text.empty()
                    .append(styled("TỐC ĐỘ SPAWN: ", Formatting.WHITE))
                    .append(styled("5 - 15 GIÂY", Formatting.GOLD)),
                Text.empty()
                    .append(styled("ITEM RƠI: ", Formatting.WHITE))
                    .append(styled("6 - 12 MỖI LẦN", Formatting.GOLD)),
                Text.empty()
                    .append(styled("SỐ EXP RƠI: ", Formatting.WHITE))
                    .append(styled("3 - 15 MỖI LẦN", Formatting.GOLD)),
                Text.empty()
                    .append(styled("ĐANG CÓ: ", Formatting.WHITE))
                    .append(styled(totalItems + "/" + formatK(MAX_STORAGE), Formatting.GOLD)),
                Text.literal(" "),
                styled("Interact with Spawn Egg:", Formatting.GRAY),
                styled("Sets Mob Type", Formatting.BLUE)
            )
        ));

        // Slot 50: BÁN TẤT CẢ - Emerald
        inv.setStack(50, makeItem(
            Items.EMERALD,
            styled("BÁN TẤT CẢ", Formatting.GREEN),
            List.of(styled("BÁN TẤT CẢ ITEM TRONG KHO", Formatting.WHITE))
        ));

        // Slot 51: Gray Stained Glass Pane
        inv.setStack(51, makeItem(Items.GRAY_STAINED_GLASS_PANE, Text.literal(" "), List.of()));

        // Slot 52: VỨT HẾT RA ĐẤT - Dropper
        inv.setStack(52, makeItem(
            Items.DROPPER,
            styled("VỨT HẾT RA ĐẤT", Formatting.GREEN),
            List.of(styled("BẤM VÀO ĐỂ VỨT HẾT ITEM RA ĐẤT", Formatting.WHITE))
        ));

        // Slot 53: TRANG TIẾP THEO (1) - Arrow
        inv.setStack(53, makeItem(
            Items.ARROW,
            Text.empty()
                .append(styled("TRANG TIẾP THEO ", Formatting.GREEN))
                .append(styled("(" + currentPage + ")", Formatting.WHITE)),
            List.of(styled("BẤM VÀO ĐỂ TỚI TRANG TIẾP THEO", Formatting.WHITE))
        ));
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        // Cập nhật trực tiếp số Arrow/Bone nếu đang mở GUI
        refreshGui();
    }

    @Override
    protected void onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType) {
        if (slotId >= 0 && slotId < 54) {
            if (this.client != null && this.client.player != null) {
                if (slotId < 45 && slot != null && slot.hasStack()) {
                    ItemStack clicked = slot.getStack();
                    if (clicked.isOf(Items.ARROW)) {
                        storedArrows = Math.max(0, storedArrows - clicked.getCount());
                    } else if (clicked.isOf(Items.BONE)) {
                        storedBones = Math.max(0, storedBones - clicked.getCount());
                    }
                    this.client.player.sendMessage(
                        Text.literal("Đã lấy ảo " + clicked.getCount() + " " + clicked.getName().getString()).formatted(Formatting.GREEN),
                        true
                    );
                    refreshGui();
                    return;
                }

                if (slotId == 45 && currentPage > 1) {
                    currentPage--;
                    refreshGui();
                } else if (slotId == 53) {
                    currentPage++;
                    refreshGui();
                } else if (slotId == 47) {
                    int got = storedExp;
                    storedExp = 0;
                    this.client.player.sendMessage(
                        Text.literal("Bạn đã nhận " + got + " EXP từ Lồng triệu hồi Skeleton").formatted(Formatting.GREEN),
                        true
                    );
                    refreshGui();
                } else if (slotId == 48) {
                    int got = storedArrows + storedBones;
                    storedArrows = 0;
                    storedBones = 0;
                    this.client.player.sendMessage(
                        Text.literal("Đã lấy tất cả (" + got + ") Arrow & Bone ảo về kho đồ!").formatted(Formatting.GREEN),
                        true
                    );
                    refreshGui();
                } else if (slotId == 50) {
                    int sold = storedArrows + storedBones;
                    storedArrows = 0;
                    storedBones = 0;
                    this.client.player.sendMessage(
                        Text.literal("Đã bán tất cả (" + sold + ") Arrow & Bone trong kho!").formatted(Formatting.GREEN),
                        true
                    );
                    refreshGui();
                } else if (slotId == 52) {
                    int dropped = storedArrows + storedBones;
                    storedArrows = 0;
                    storedBones = 0;
                    this.client.player.sendMessage(
                        Text.literal("Đã vứt tất cả (" + dropped + ") Arrow & Bone ra đất!").formatted(Formatting.YELLOW),
                        true
                    );
                    refreshGui();
                }
            }
            return;
        }
        super.onMouseClick(slot, slotId, button, actionType);
    }
}
