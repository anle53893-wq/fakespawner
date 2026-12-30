package vn.an.fakespawner;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public class FakeSpawnerGui extends Screen {
    public FakeSpawnerGui() {
        super(Text.literal("Fake Spawner GUI"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§aGive Spawner: Creeper (x64)"), b -> {
            giveLocalSpawner("Creeper", 64);
        }).dimensions(cx - 100, cy - 50, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§fGive Spawner: Skeleton (x64)"), b -> {
            giveLocalSpawner("Skeleton", 64);
        }).dimensions(cx - 100, cy - 25, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§eFake Sell (+$49,000,000)"), b -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                mc.player.sendMessage(Text.literal("§a[Shop] §fBạn đã bán thành công §e1x Lồng Creeper §fnhận được §a$49,000,000§f!"), false);
            }
        }).dimensions(cx - 100, cy + 5, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§bFake EXP (+5000 XP)"), b -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.addExperience(5000);
                mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        }).dimensions(cx - 100, cy + 30, 200, 20).build());
    }

    private void giveLocalSpawner(String mob, int count) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            ItemStack fake = FakeSpawnerData.createFakeSpawner(mob, count);
            mc.player.getInventory().insertStack(fake);
            mc.player.sendMessage(Text.literal("§d[FakeSpawner] §fĐã cấp ảo §e" + count + "x Lồng " + mob), false);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 75, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
