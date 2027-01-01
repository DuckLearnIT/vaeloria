package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

/** Khung hội thoại ở đáy màn hình: chân dung, tên, chữ hiện dần và các câu trả lời. */
final class DialogueScreen extends Screen {
    private static final int CHARS_PER_SECOND = 55;
    private static final int LINE = 11;
    private final VaeloriaNetwork.Talk talk;
    private final NpcData.Npc npc;
    private long start;
    private boolean skip;
    private int left;
    private int top;
    private int wide;

    DialogueScreen(VaeloriaNetwork.Talk talk) {
        super(Component.literal(NpcData.NPCS.containsKey(talk.npc()) ? NpcData.NPCS.get(talk.npc()).name() : ""));
        this.talk = talk;
        this.npc = NpcData.NPCS.get(talk.npc());
    }

    @Override
    protected void init() {
        if (start == 0) {
            start = System.currentTimeMillis();
        }
        wide = Math.min(420, width - 24);
        left = (width - wide) / 2;
        top = height - 128;
    }

    private int shown() {
        return skip ? Integer.MAX_VALUE : (int) ((System.currentTimeMillis() - start) * CHARS_PER_SECOND / 1000);
    }

    private boolean finished() {
        return shown() >= talk.text().length();
    }

    private int optionY(int index) {
        return top - 6 - (talk.options().size() - index) * 19;
    }

    private int optionAt(double mouseX, double mouseY) {
        if (!finished()) {
            return -1;
        }
        for (int i = 0; i < talk.options().size(); i++) {
            if (mouseX >= left + 90 && mouseX < left + wide && mouseY >= optionY(i) && mouseY < optionY(i) + 17) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fillGradient(0, height / 2, width, height, 0, 0xB0000000);
        Ui.panel(g, left, top, wide, 104);
        if (npc != null) {
            g.fill(left + 9, top + 11, left + 73, top + 75, Ui.BRONZE);
            g.fillGradient(left + 10, top + 12, left + 72, top + 74, 0xFF4A5560, 0xFF262B33);
            Ui.face(g, new ResourceLocation(Vaeloria.MOD_ID, "textures/entity/npc/" + npc.skin() + ".png"), left + 13, top + 16, 56);
            Ui.centered(g, font, npc.name(), left + 41, top + 80, Ui.GOLD);
            if (npc.title() != null) {
                g.pose().pushPose();
                g.pose().translate(left + 41, top + 91, 0);
                g.pose().scale(0.75f, 0.75f, 1);
                Ui.centered(g, font, npc.title(), 0, 0, Ui.MUTED);
                g.pose().popPose();
            }
        }
        String visible = talk.text().substring(0, Math.min(talk.text().length(), shown()));
        List<FormattedCharSequence> lines = font.split(Component.literal(visible), wide - 100);
        for (int i = 0; i < lines.size() && i < 8; i++) {
            g.drawString(font, lines.get(i), left + 86, top + 12 + i * LINE, Ui.INK);
        }
        if (finished()) {
            int hover = optionAt(mouseX, mouseY);
            for (int i = 0; i < talk.options().size(); i++) {
                int y = optionY(i);
                g.fillGradient(left + 90, y, left + wide, y + 17, i == hover ? 0xF0423620 : 0xE01A1D25, i == hover ? 0xF02E2616 : 0xE0121419);
                g.fill(left + 90, y, left + 92, y + 17, i == hover ? Ui.GOLD : Ui.BRONZE);
                g.drawString(font, (i + 1) + ". " + talk.options().get(i), left + 98, y + 5, i == hover ? 0xFFFFE9B8 : Ui.INK);
            }
            if (talk.options().isEmpty() && (System.currentTimeMillis() / 500) % 2 == 0) {
                g.drawString(font, "▼", left + wide - 16, top + 90, Ui.GOLD);
            }
        }
    }

    private void choose(int index) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.2f));
        onClose();
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Choice(index));
    }

    private void advance() {
        if (!finished()) {
            skip = true;
        } else if (talk.options().isEmpty()) {
            onClose();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int option = optionAt(mouseX, mouseY);
        if (option >= 0) {
            choose(option);
        } else {
            advance();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        int number = key - org.lwjgl.glfw.GLFW.GLFW_KEY_1;
        if (finished() && number >= 0 && number < talk.options().size()) {
            choose(number);
            return true;
        }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE || key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) {
            advance();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
