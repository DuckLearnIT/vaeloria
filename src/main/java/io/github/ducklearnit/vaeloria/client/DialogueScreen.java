package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** Khung hội thoại nhỏ ở đáy màn hình, mỗi lần ba dòng, câu dài thì lật trang. Trả lời bằng phím số, chuột hoặc mũi tên. */
final class DialogueScreen extends Sheet {
    private static final int CHARS_PER_SECOND = 60;
    private static final int LINE = 11;
    private static final int ROWS = 3;
    private final VaeloriaNetwork.Talk talk;
    private final NpcData.Npc npc;
    private final List<List<String>> pages = new ArrayList<>();
    private long start = System.currentTimeMillis();
    private boolean skip;
    private int page;
    /** Câu trả lời đang chọn bằng mũi tên hoặc lăn chuột, -1 là chưa chọn. */
    private int picked = -1;
    /** Phím thao tác còn bị giữ từ lúc mở khung: chờ nhả ra rồi mới tính. */
    private boolean held;
    private int left;
    private int top;
    private int wide;
    private int tall;

    DialogueScreen(VaeloriaNetwork.Talk talk) {
        super(Component.literal(NpcData.NPCS.containsKey(talk.npc()) ? NpcData.NPCS.get(talk.npc()).name() : ""));
        this.talk = talk;
        this.npc = NpcData.NPCS.get(talk.npc());
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(Use.KEY);
        held = key.getType() == InputConstants.Type.KEYSYM && key.getValue() > 0 && InputConstants.isKeyDown(net.minecraft.client.Minecraft.getInstance().getWindow().getWindow(), key.getValue());
    }

    @Override
    void fit() {
        wide = Math.min(336, w - 16);
        tall = 24 + ROWS * LINE;
        left = (w - wide) / 2;
        top = h - tall - 7;
        pages.clear();
        for (String part : talk.text().split("\n")) {
            if (part.isBlank()) {
                continue;
            }
            List<String> lines = font.getSplitter().splitLines(part, wide - 24, Style.EMPTY).stream().map(FormattedText::getString).toList();
            List<String> last = pages.isEmpty() ? null : pages.get(pages.size() - 1);
            if (last == null || last.size() + lines.size() > ROWS) { // đoạn mới không vừa thì sang trang
                for (int i = 0; i < lines.size(); i += ROWS) {
                    pages.add(new ArrayList<>(lines.subList(i, Math.min(lines.size(), i + ROWS))));
                }
            } else {
                last.addAll(lines);
            }
        }
        if (pages.isEmpty()) {
            pages.add(List.of(""));
        }
        page = Math.min(page, pages.size() - 1);
    }

    private int shown() {
        return skip ? Integer.MAX_VALUE : (int) ((System.currentTimeMillis() - start) * CHARS_PER_SECOND / 1000);
    }

    private boolean typed() {
        return shown() >= pages.get(page).stream().mapToInt(String::length).sum();
    }

    /** Đã tới cuối câu: các câu trả lời hiện ra. */
    private boolean finished() {
        return page == pages.size() - 1 && typed();
    }

    @Override
    void paint(GuiGraphics g, int mouseX, int mouseY) {
        g.fillGradient(0, h - tall - 30, w, h, 0, 0x90000000);
        g.fillGradient(left, top, left + wide, top + tall, 0xE6191C24, 0xE6101218);
        g.fill(left, top, left + wide, top + 1, Ui.BRONZE);
        g.fill(left, top + tall - 1, left + wide, top + tall, 0xFF5A4526);
        int x = left + 12;
        if (npc != null) { // mặt và tên nằm trên mép khung, không lấn chỗ của chữ
            g.fill(left + 9, top - 9, left + 33, top + 15, Ui.BRONZE);
            g.fillGradient(left + 10, top - 8, left + 32, top + 14, 0xFF4A5560, 0xFF262B33);
            Ui.face(g, ResourceLocation.fromNamespaceAndPath(Vaeloria.MOD_ID, "textures/entity/npc/" + npc.skin() + ".png"), left + 11, top - 7, 20);
            g.drawString(font, npc.name(), left + 39, top + 5, Ui.GOLD);
            if (npc.title() != null) {
                g.drawString(font, npc.title(), left + 45 + font.width(npc.name()), top + 5, 0xFF8E8672);
            }
        }
        int rest = shown();
        List<String> lines = pages.get(page);
        for (int i = 0; i < lines.size() && rest > 0; i++) {
            String line = lines.get(i);
            g.drawString(font, line.substring(0, Math.min(rest, line.length())), x, top + 19 + i * LINE, Ui.INK);
            rest -= line.length();
        }
        if (!finished()) {
            if (typed()) {
                next(g, (page + 1) + "/" + pages.size());
            }
            return;
        }
        int n = talk.options().size();
        if (n == 0) {
            next(g, "xong");
        }
        for (int i = 0; i < n; i++) {
            String text = font.plainSubstrByWidth(talk.options().get(i), wide - 40);
            int row = font.width(text) + 30, y = top - 13 - (n - i) * 17, at = left + 39, choice = i;
            boolean over = spot(at, y, row, 15, mouseX, mouseY, () -> choose(choice));
            if (over) {
                picked = i;
            }
            boolean on = i == picked;
            g.fillGradient(at, y, at + row, y + 15, on ? 0xF24A3A1E : 0xD8191C24, on ? 0xF2352A17 : 0xD8121419);
            g.fill(at, y, at + 1, y + 15, on ? Ui.GOLD : Ui.BRONZE);
            QuestHud.key(g, font, String.valueOf(i + 1), at + 5, y + 1);
            g.drawString(font, text, at + 23, y + 4, on ? 0xFFFFE9B8 : Ui.INK);
        }
    }

    /** Nhắc bấm tiếp ở góc phải dưới. */
    private void next(GuiGraphics g, String text) {
        int key = QuestHud.keyWide(font, Use.key()), x = left + wide - 8 - key;
        QuestHud.key(g, font, Use.key(), x, top + tall - 16);
        g.drawString(font, text, x - 5 - font.width(text), top + tall - 13, Ui.MUTED);
    }

    private void choose(int index) {
        onClose();
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Choice(index));
    }

    private void advance() {
        if (!typed()) {
            skip = true;
        } else if (page < pages.size() - 1) {
            page++;
            skip = false;
            start = System.currentTimeMillis();
        } else if (talk.options().isEmpty()) {
            onClose();
        } else if (picked >= 0 || talk.options().size() == 1) {
            click();
            choose(Math.max(0, picked));
        }
    }

    private void move(int step) {
        int n = talk.options().size();
        if (finished() && n > 0) {
            picked = picked < 0 ? step > 0 ? 0 : n - 1 : Math.floorMod(picked + step, n);
        }
    }

    @Override
    boolean press(double x, double y, int button) {
        if (!finished() || talk.options().isEmpty()) {
            advance();
        }
        return true;
    }

    @Override
    boolean wheel(double x, double y, double amount) {
        move(amount < 0 ? 1 : -1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        int number = key >= GLFW.GLFW_KEY_KP_1 && key <= GLFW.GLFW_KEY_KP_9 ? key - GLFW.GLFW_KEY_KP_1 : key - GLFW.GLFW_KEY_1;
        if (number >= 0 && number < 9) {
            if (finished() && number < talk.options().size()) {
                click();
                choose(number);
            }
            return true;
        }
        if (Use.KEY.matches(key, scan)) {
            if (!held) {
                held = true;
                advance();
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_ENTER -> advance();
            case GLFW.GLFW_KEY_DOWN -> move(1);
            case GLFW.GLFW_KEY_UP -> move(-1);
            default -> {
                return super.keyPressed(key, scan, modifiers);
            }
        }
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (Use.KEY.matches(key, scan)) {
            held = false;
        }
        return super.keyReleased(key, scan, modifiers);
    }
}
