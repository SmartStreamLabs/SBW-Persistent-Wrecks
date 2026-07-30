package com.smartstreamlabs.sbwpersistentwrecks.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class SbwpwConfigScreen extends Screen {
    private static final int TEXT = 0xFFFFFF;
    private static final int MUTED_TEXT = 0xA0A0A0;
    private static final int ERROR_TEXT = 0xFF5555;
    private static final int GOOD_TEXT = 0x55FF55;
    private static final int BACKGROUND = 0xF0101010;
    private static final int PANEL = 0xFF101010;
    private static final int ROW_ALT = 0x70282828;
    private static final int ROW_HEIGHT = 32;
    private static final int CONTROL_WIDTH = 164;
    private static final int CONTROL_HEIGHT = 20;

    private final Screen parent;
    private final List<ConfigEntry> entries;
    private final Runnable saveAction;
    private Category selectedCategory = Category.GENERAL;
    private int page;
    private String statusMessage = "";
    private int statusColor = TEXT;

    public SbwpwConfigScreen(Screen parent, List<ConfigEntry> entries, Runnable saveAction) {
        super(Component.literal("Superb Warfare: Persistent Wrecks Config"));
        this.parent = parent;
        this.entries = new ArrayList<>(entries);
        this.saveAction = saveAction;
    }

    public static ConfigEntry bool(Category category, String key, String label, String description, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        ConfigEntry entry = new ConfigEntry(category, Type.BOOLEAN, key, label, description, Boolean.toString(defaultValue), 0.0D, 1.0D, getter, setter, null, null, null, null);
        entry.booleanValue = readBoolean(getter, defaultValue);
        return entry;
    }

    public static ConfigEntry integer(Category category, String key, String label, String description, int defaultValue, int min, int max, Supplier<Integer> getter, Consumer<Integer> setter) {
        ConfigEntry entry = new ConfigEntry(category, Type.INTEGER, key, label, description, Integer.toString(defaultValue), min, max, null, null, getter, setter, null, null);
        entry.draftValue = Integer.toString(readInteger(getter, defaultValue));
        entry.valid = entry.isDraftValid();
        return entry;
    }

    public static ConfigEntry decimal(Category category, String key, String label, String description, double defaultValue, double min, double max, Supplier<Double> getter, Consumer<Double> setter) {
        ConfigEntry entry = new ConfigEntry(category, Type.DECIMAL, key, label, description, Double.toString(defaultValue), min, max, null, null, null, null, getter, setter);
        entry.draftValue = Double.toString(readDecimal(getter, defaultValue));
        entry.valid = entry.isDraftValid();
        return entry;
    }

    private static boolean readBoolean(Supplier<Boolean> getter, boolean fallback) {
        try {
            return Boolean.TRUE.equals(getter.get());
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int readInteger(Supplier<Integer> getter, int fallback) {
        try {
            return getter.get();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static double readDecimal(Supplier<Double> getter, double fallback) {
        try {
            return getter.get();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    @Override
    protected void init() {
        buildConfigWidgets();
    }

    private void buildConfigWidgets() {
        clearWidgets();

        int panelWidth = Math.min(760, Math.max(320, this.width - 40));
        int left = (this.width - panelWidth) / 2;
        int right = left + panelWidth;
        int tabY = 28;
        int tabGap = 6;
        int tabWidth = Math.max(82, (panelWidth - tabGap * 2) / 3);
        int tabX = left;

        for (Category category : Category.values()) {
            Component label = Component.literal(category == selectedCategory ? "[" + category.displayName + "]" : category.displayName);
            Button tab = Button.builder(label, button -> {
                selectedCategory = category;
                page = 0;
                statusMessage = "";
                buildConfigWidgets();
            }).bounds(tabX, tabY, tabWidth, CONTROL_HEIGHT).build();
            addRenderableWidget(tab);
            tabX += tabWidth + tabGap;
        }

        List<ConfigEntry> visibleEntries = entriesForSelectedCategory();
        int firstRowY = 66;
        int bottomControlsTop = this.height - 34;
        int rowsPerPage = Math.max(1, Math.min(6, (bottomControlsTop - firstRowY - 22) / ROW_HEIGHT));
        int pageCount = Math.max(1, (visibleEntries.size() + rowsPerPage - 1) / rowsPerPage);
        if (page >= pageCount) {
            page = pageCount - 1;
        }

        int startIndex = page * rowsPerPage;
        int endIndex = Math.min(visibleEntries.size(), startIndex + rowsPerPage);
        int controlX = right - CONTROL_WIDTH - 8;

        for (int index = startIndex; index < endIndex; index++) {
            ConfigEntry entry = visibleEntries.get(index);
            int rowY = firstRowY + (index - startIndex) * ROW_HEIGHT;
            if (entry.type == Type.BOOLEAN) {
                Button valueButton = Button.builder(Component.literal(entry.booleanCaption()), button -> {
                    entry.booleanValue = !entry.booleanValue;
                    button.setMessage(Component.literal(entry.booleanCaption()));
                    statusMessage = "";
                }).bounds(controlX, rowY + 3, CONTROL_WIDTH, CONTROL_HEIGHT).build();
                addRenderableWidget(valueButton);
            } else {
                EditBox input = new EditBox(this.font, controlX, rowY + 3, CONTROL_WIDTH, CONTROL_HEIGHT, Component.literal(entry.label));
                input.setMaxLength(18);
                input.setValue(entry.draftValue);
                input.setFilter(entry.type == Type.INTEGER ? SbwpwConfigScreen::isIntegerDraft : SbwpwConfigScreen::isDecimalDraft);
                input.setTextColor(entry.valid ? TEXT : ERROR_TEXT);
                input.setResponder(value -> {
                    entry.draftValue = value;
                    entry.valid = entry.isDraftValid();
                    input.setTextColor(entry.valid ? TEXT : ERROR_TEXT);
                    if (entry.valid) {
                        statusMessage = "";
                    }
                });
                addRenderableWidget(input);
            }
        }

        if (pageCount > 1) {
            int navY = bottomControlsTop - 24;
            Button previous = Button.builder(Component.literal("<"), button -> {
                page = Math.max(0, page - 1);
                buildConfigWidgets();
            }).bounds(left, navY, 42, CONTROL_HEIGHT).build();
            previous.active = page > 0;
            addRenderableWidget(previous);

            Button next = Button.builder(Component.literal(">"), button -> {
                page = Math.min(pageCount - 1, page + 1);
                buildConfigWidgets();
            }).bounds(right - 42, navY, 42, CONTROL_HEIGHT).build();
            next.active = page < pageCount - 1;
            addRenderableWidget(next);
        }

        int buttonWidth = Math.min(190, (panelWidth - 8) / 2);
        int saveX = this.width / 2 - buttonWidth - 4;
        int cancelX = this.width / 2 + 4;
        addRenderableWidget(Button.builder(Component.literal("Save & Done"), button -> saveAndClose()).bounds(saveX, bottomControlsTop, buttonWidth, CONTROL_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose()).bounds(cancelX, bottomControlsTop, buttonWidth, CONTROL_HEIGHT).build());
    }

    private List<ConfigEntry> entriesForSelectedCategory() {
        List<ConfigEntry> result = new ArrayList<>();
        for (ConfigEntry entry : entries) {
            if (entry.category == selectedCategory) {
                result.add(entry);
            }
        }
        return result;
    }

    private void saveAndClose() {
        for (ConfigEntry entry : entries) {
            if (!entry.isDraftValid()) {
                entry.valid = false;
                statusMessage = entry.label + " must be " + entry.rangeText() + ".";
                statusColor = ERROR_TEXT;
                return;
            }
        }

        try {
            for (ConfigEntry entry : entries) {
                entry.apply();
            }
            saveAction.run();
            statusMessage = "Saved.";
            statusColor = GOOD_TEXT;
            if (this.minecraft != null) {
                this.minecraft.setScreen(parent);
            }
        } catch (RuntimeException exception) {
            statusMessage = "Save failed. Open a world first if this is the main menu.";
            statusColor = ERROR_TEXT;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, BACKGROUND);

        List<ConfigEntry> visibleEntries = entriesForSelectedCategory();
        int panelWidth = Math.min(760, Math.max(320, this.width - 40));
        int left = (this.width - panelWidth) / 2;
        int right = left + panelWidth;
        int controlX = right - CONTROL_WIDTH - 8;
        int labelWidth = Math.max(80, controlX - left - 12);
        int firstRowY = 66;
        int bottomControlsTop = this.height - 34;
        int rowsPerPage = Math.max(1, Math.min(6, (bottomControlsTop - firstRowY - 22) / ROW_HEIGHT));
        int pageCount = Math.max(1, (visibleEntries.size() + rowsPerPage - 1) / rowsPerPage);
        int startIndex = page * rowsPerPage;
        int endIndex = Math.min(visibleEntries.size(), startIndex + rowsPerPage);

        guiGraphics.fill(left - 8, 56, right + 8, bottomControlsTop - 30, PANEL);

        for (int index = startIndex; index < endIndex; index++) {
            int rowY = firstRowY + (index - startIndex) * ROW_HEIGHT;
            if ((index - startIndex) % 2 == 0) {
                guiGraphics.fill(left - 4, rowY, right + 4, rowY + ROW_HEIGHT - 2, ROW_ALT);
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, TEXT);

        for (int index = startIndex; index < endIndex; index++) {
            ConfigEntry entry = visibleEntries.get(index);
            int rowY = firstRowY + (index - startIndex) * ROW_HEIGHT;
            drawClipped(guiGraphics, entry.label, left, rowY + 10, labelWidth, entry.valid ? TEXT : ERROR_TEXT);
        }

        if (pageCount > 1) {
            String pageText = "Page " + (page + 1) + "/" + pageCount;
            guiGraphics.drawCenteredString(this.font, pageText, this.width / 2, bottomControlsTop - 20, MUTED_TEXT);
        }

        if (!statusMessage.isEmpty()) {
            guiGraphics.drawCenteredString(this.font, statusMessage, this.width / 2, this.height - 48, statusColor);
        }
    }

    private void drawClipped(GuiGraphics guiGraphics, String text, int x, int y, int maxWidth, int color) {
        String clipped = text;
        if (this.font.width(clipped) > maxWidth) {
            clipped = this.font.plainSubstrByWidth(text, Math.max(0, maxWidth - this.font.width("..."))) + "...";
        }
        guiGraphics.drawString(this.font, clipped, x, y, color);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static boolean isIntegerDraft(String value) {
        if (value.isEmpty()) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isDecimalDraft(String value) {
        if (value.isEmpty()) {
            return true;
        }
        boolean separatorSeen = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '.' || c == ',') {
                if (separatorSeen) {
                    return false;
                }
                separatorSeen = true;
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public enum Category {
        GENERAL("General"),
        EFFECTS("Effects"),
        PERFORMANCE("Performance");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }
    }

    private enum Type {
        BOOLEAN,
        INTEGER,
        DECIMAL
    }

    public static final class ConfigEntry {
        private final Category category;
        private final Type type;
        private final String key;
        private final String label;
        private final String description;
        private final String defaultValue;
        private final double min;
        private final double max;
        private final Supplier<Boolean> booleanGetter;
        private final Consumer<Boolean> booleanSetter;
        private final Supplier<Integer> integerGetter;
        private final Consumer<Integer> integerSetter;
        private final Supplier<Double> decimalGetter;
        private final Consumer<Double> decimalSetter;
        private boolean booleanValue;
        private String draftValue = "";
        private boolean valid = true;

        private ConfigEntry(Category category, Type type, String key, String label, String description, String defaultValue, double min, double max, Supplier<Boolean> booleanGetter, Consumer<Boolean> booleanSetter, Supplier<Integer> integerGetter, Consumer<Integer> integerSetter, Supplier<Double> decimalGetter, Consumer<Double> decimalSetter) {
            this.category = category;
            this.type = type;
            this.key = key;
            this.label = label;
            this.description = description;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.booleanGetter = booleanGetter;
            this.booleanSetter = booleanSetter;
            this.integerGetter = integerGetter;
            this.integerSetter = integerSetter;
            this.decimalGetter = decimalGetter;
            this.decimalSetter = decimalSetter;
        }

        private String booleanCaption() {
            return booleanValue ? "On" : "Off";
        }

        private String detailsText() {
            if (type == Type.BOOLEAN) {
                return key + " | default " + defaultValue;
            }
            return key + " | " + rangeText() + " | default " + defaultValue;
        }

        private String rangeText() {
            if (type == Type.INTEGER) {
                return "range " + (int) min + "-" + (int) max;
            }
            return "range " + min + "-" + max;
        }

        private boolean isDraftValid() {
            if (type == Type.BOOLEAN) {
                return true;
            }
            String normalized = draftValue.trim().replace(',', '.');
            if (normalized.isEmpty()) {
                return false;
            }
            try {
                if (type == Type.INTEGER) {
                    int value = Integer.parseInt(normalized);
                    return value >= min && value <= max;
                }
                double value = Double.parseDouble(normalized);
                return Double.isFinite(value) && value >= min && value <= max;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        private void apply() {
            if (type == Type.BOOLEAN) {
                booleanSetter.accept(booleanValue);
                return;
            }

            String normalized = draftValue.trim().replace(',', '.');
            if (type == Type.INTEGER) {
                integerSetter.accept(Integer.parseInt(normalized));
            } else {
                decimalSetter.accept(Double.parseDouble(normalized));
            }
        }
    }
}
