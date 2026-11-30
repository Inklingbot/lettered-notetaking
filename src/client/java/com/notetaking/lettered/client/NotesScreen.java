package com.notetaking.lettered.client;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.UUID;

public class NotesScreen extends Screen {
    NoteStore noteStore;
    List<Note> notes;
    public NotesScreen(NoteStore noteStore, List<Note> notes) {
        super(Component.literal("Lettered Notes"));
        this.noteStore = noteStore;
        this.notes = notes;
    }

    EditBox titleBox;
    private Button closeButton;
    private Button newNoteButton;
    private Button closeNSave;
    private Button saveTitle;
    boolean creatingNote = false;

    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 110;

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

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(
                panelX,
                panelY,
                panelX + PANEL_WIDTH,
                panelY + PANEL_HEIGHT,
                0xEE20232A
        );

        graphics.outline(
                panelX,
                panelY,
                PANEL_WIDTH,
                PANEL_HEIGHT,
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
        if (creatingNote) {
            return;
        }
        StringBuilder notesList = new StringBuilder();
        for (Note note : notes) {
            notesList.append(note.title()).append("\n");
        }
        // Convert back to a standard String when finished
        String result = notesList.toString();

        graphics.centeredText(
                this.font,
                this.title,
                this.width / 2,
                this.height / 2 - 35,
                0xFFFFFFFF
        );

        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int currentY = panelY + 35;
        int spacing = this.font.lineHeight + 4;
        int listBottom = panelY + PANEL_HEIGHT - 25;
        for (Note note : notes) {
            if (currentY + this.font.lineHeight > listBottom) {
                break;
            }
            graphics.centeredText(
                    this.font,
                    note.title(),
                    this.width / 2,
                    currentY,
                    0xFFBFC705
            );
            currentY += spacing;
        }

    }

    @Override
    protected void init() {
        int buttonWidth = 80;
        int buttonX = (this.width - buttonWidth) / 2;
        int buttonY = (this.height / 2 + 22);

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
        ).bounds(buttonX, buttonY + 30, buttonWidth, 20).build();

        this.addRenderableWidget(closeButton);
        this.addRenderableWidget(newNoteButton);
        this.addRenderableWidget(closeNSave);


        this.titleBox = new EditBox(
                this.font,
                (this.width - PANEL_WIDTH) / 2,
                (this.height - PANEL_HEIGHT) / 2,
                PANEL_WIDTH / 2,
                this.font.lineHeight + 5,
                Component.literal("Note Title..."));
        this.titleBox.setMaxLength(50);
        this.titleBox.setHint(Component.translatable("screen.lettered-notetaking.notes.titleHint"));
        this.addRenderableWidget(titleBox);

        this.saveTitle = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.saveTitle"),
                button -> this.submitTitle()
        ).bounds(buttonX, buttonY + 30, buttonWidth, 20).build();

        this.addRenderableWidget(saveTitle);


        renderBoxes();

    }

    private void renderBoxes() {
        if(creatingNote) {
            closeButton.visible = false;
            closeButton.active = false;
            newNoteButton.visible = false;
            newNoteButton.active = false;
            closeNSave.active = true;
            closeNSave.visible = true;
            titleBox.active = true;
            titleBox.visible = true;
            saveTitle.visible = true;
            saveTitle.active = true;
        }
        else {
            titleBox.visible = false;
            titleBox.active = false;
            closeButton.visible = true;
            closeButton.active = true;
            newNoteButton.visible = true;
            newNoteButton.active = true;
            closeNSave.active = false;
            closeNSave.visible = false;
            saveTitle.visible = false;
            saveTitle.active = false;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public void createNote() {
        creatingNote = true;
        renderBoxes();

    }

    public void submitTitle() {
        String title = titleBox.getValue();
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        UUID noteId = UUID.randomUUID();
        UUID playerUuid = this.minecraft.player.getUUID();
        Note newNote = new Note(title, "", noteId, playerUuid);
        this.notes.add(newNote);
        noteStore.saveNotes(this.notes);
        creatingNote = false;
        renderBoxes();
        titleBox.setValue("");
    }



}
