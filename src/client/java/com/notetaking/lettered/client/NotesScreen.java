package com.notetaking.lettered.client;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

public class NotesScreen extends Screen {
    NoteStore noteStore;
    List<Note> notes;
    public NotesScreen(NoteStore noteStore, List<Note> notes) {
        super(Component.literal("Lettered Notes"));
        this.noteStore = noteStore;
        this.notes = notes;
    }

    EditBox titleBox;
    MultiLineEditBox noteBox;
    private Button closeButton;
    private Button newNoteButton;
    private Button closeNSave;
    private Button saveTitle;
    boolean creatingNote = false;
    private static final int MAX_PANEL_WIDTH = 220;
    private static final int MAX_PANEL_HEIGHT = 220;
    private static final int SCREEN_MARGIN = 12;
    private static final int CONTROLS_SPACE = 48;
    private final List<Button> editNoteButtons = new ArrayList<>();
    private final List<NoteRow> noteRows = new ArrayList<>();
    private Component screenMessage;
    private int screenMessageTicks;
    private enum currMode {
        mainMenu, createNote, editNote
    };

    private currMode mode = currMode.mainMenu;
    private record NoteRow(List<FormattedCharSequence> titleLines, int y) {
    }

    private int panelWidth() {
        return Math.min(MAX_PANEL_WIDTH, this.width - SCREEN_MARGIN * 2);
    }
    private int panelHeight() {
        return Math.min(MAX_PANEL_HEIGHT, this.height - SCREEN_MARGIN * 2 - CONTROLS_SPACE);
    }

    private int panelX() {
        return (this.width - panelWidth()) / 2;

    }
    private int panelY() {
        return (this.height - panelHeight() - CONTROLS_SPACE) / 2;
    }

    @Override
    public void extractBackground(
            @NonNull GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractBackground(graphics, mouseX, mouseY, delta);

        if (creatingNote) {
            return;
        }

        //Background
        graphics.fill(
                panelX(),
                panelY(),
                panelX() + panelWidth(),
                panelY() + panelHeight(),
                0xEE20232A
        );

        graphics.outline(
                panelX(),
                panelY(),
                panelWidth(),
                panelHeight(),
                0xFFFFFFFF
        );
    }

    @Override
    public void extractRenderState(
            @NonNull GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        if (screenMessage != null) {
            graphics.centeredText(
                    this.font,
                    screenMessage,
                    this.width / 2,
                    titleBox.getY() + titleBox.getHeight() + 8,
                    0xFFFF5555
            );


        }

        if (mode == currMode.createNote) {
            return;
        }



        //Begin NoteList Logic
        int textX = panelX() + 12;
        graphics.centeredText(
                this.font,
                Component.translatable("key.lettered-notetaking.notes.title"),
                this.width / 2,
                panelY() + 10,
                0xFFFFFFFF
        );

        for (NoteRow row : noteRows) {
            int lineY = row.y();
            for (FormattedCharSequence line : row.titleLines()) {
                graphics.text(
                        this.font,
                        line,
                        textX,
                        lineY,
                        0xFFBFC705,
                        true
                );
                lineY += this.font.lineHeight;
            }
        }
    }

    @Override
    protected void init() {
        int buttonWidth = 80;
        int buttonX = (this.width - buttonWidth) / 2;
        int buttonY = panelY() + panelHeight() + 15;

        this.closeButton = Button.builder(
                Component.translatable("gui.done"),
                button -> this.onClose()
        ).bounds(buttonX + 50, buttonY, buttonWidth, 20).build();

        this.newNoteButton = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.create"),
                button -> this.createNote()
        ).bounds(buttonX - 50, buttonY, buttonWidth, 20).build();

        this.closeNSave = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.saveNexit"),
                button -> this.submitTitle()
        ).bounds(buttonX, buttonY - 60, buttonWidth, 20).build();

        this.addRenderableWidget(closeButton);
        this.addRenderableWidget(newNoteButton);
        this.addRenderableWidget(closeNSave);


        this.titleBox = new EditBox(
                this.font,
                this.width / 2 - (panelWidth()/2),
                this.height / 2 - (panelHeight()/2),
                panelWidth() + 30,
                (int) (this.font.lineHeight + 4),
                Component.literal("Note Title..."));

        this.noteBox = MultiLineEditBox.builder()
                .setX(this.width / 2 - panelWidth() / 2)
                .setY(this.height / 2 - panelHeight() / 2 + 40)
                .setPlaceholder(
                        Component.translatable(
                                "screen.lettered-notetaking.notes.noteBoxHint"
                        )
                )
                .build(
                        this.font,
                        panelWidth() + 30,
                        (this.font.lineHeight + 4) * 8,
                        Component.literal("Note contents")
                );
        this.titleBox.setMaxLength(50);
        this.addRenderableWidget(titleBox);
        this.addRenderableWidget(noteBox);

        this.saveTitle = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.saveTitle"),
                button -> this.submitTitle()
        ).bounds(buttonX, buttonY - 30, buttonWidth, 20).build();

        this.addRenderableWidget(saveTitle);

        editNoteButtons.clear();
        noteRows.clear();

        int textX = panelX() + 12;
        int editButtonWidth = 60;
        int editButtonX = panelX() + panelWidth() - editButtonWidth - 12;
        int titleWidth = Math.max(1, editButtonX - textX - 8);
        int currentY = panelY() + 35;
        int listBottom = panelY() + panelHeight() - 12;

        for (Note note : notes) {
            List<FormattedCharSequence> lines = this.font.split(
                    Component.literal(note.title()),
                    titleWidth
            );
            int titleHeight = lines.size() * this.font.lineHeight;
            int rowHeight = Math.max(20, titleHeight);

            if (currentY + rowHeight > listBottom) {
                break;
            }

            noteRows.add(new NoteRow(lines, currentY));

            Button editButton = Button.builder(
                    Component.translatable("screen.lettered-notetaking.notes.editNote"),
                    button -> editNote(note)
            ).bounds(editButtonX, currentY, editButtonWidth, 20).build();

            editNoteButtons.add(editButton);
            this.addRenderableWidget(editButton);
            currentY += rowHeight + 4;
        }
        renderBoxes();

    }

    private void renderBoxes() {
        if(mode == currMode.createNote) {
            closeButton.visible = false;
            closeButton.active = false;
            newNoteButton.visible = false;
            newNoteButton.active = false;
            closeNSave.active = false;
            closeNSave.visible = false;
            titleBox.active = true;
            titleBox.visible = true;
            noteBox.active = true;
            noteBox.visible = true;
            saveTitle.visible = true;
            saveTitle.active = true;
            for (Button editNoteButton : editNoteButtons) {
                editNoteButton.visible = false;
                editNoteButton.active = false;
            }
        }
        else if (mode == currMode.mainMenu) {
            titleBox.visible = false;
            titleBox.active = false;
            noteBox.active = false;
            noteBox.visible = false;
            closeButton.visible = true;
            closeButton.active = true;
            newNoteButton.visible = true;
            newNoteButton.active = true;
            closeNSave.active = false;
            closeNSave.visible = false;
            saveTitle.visible = false;
            saveTitle.active = false;
            for (Button editNoteButton : editNoteButtons) {
                editNoteButton.visible = true;
                editNoteButton.active = true;
            }
        }
        else if (mode == currMode.editNote) {
            noteBox.active = true;
            noteBox.visible = true;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public void createNote() {
        mode = currMode.createNote;
        renderBoxes();

    }

    public void submitTitle() {
        String title = titleBox.getValue();
        String text = noteBox.getValue();

        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        if (title.isBlank()) {
            showScreenMessage(
                    Component.literal("The title can't be empty!")
            );
            return;
        }
        UUID noteId = UUID.randomUUID();
        UUID playerUuid = this.minecraft.player.getUUID();
        Note newNote = new Note(title, text, noteId, playerUuid);
        this.notes.add(newNote);
        noteStore.saveNotes(this.notes);
        mode = currMode.mainMenu;
        renderBoxes();
        titleBox.setValue("");
        noteBox.setValue("");
        this.rebuildWidgets();
    }

    private void editNote(Note note) {
        mode = currMode.editNote;
        renderBoxes();
    }

    private void showScreenMessage(Component message) {
        this.screenMessage = message;
        this.screenMessageTicks = 60; // About three seconds
    }

    @Override
    public void tick() {
        super.tick();

        if (screenMessageTicks > 0) {
            screenMessageTicks--;
        } else {
            screenMessage = null;
        }
    }



}
