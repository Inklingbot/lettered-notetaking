package com.notetaking.lettered.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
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
    MultiLineEditBox noteBox;
    private Button closeButton;
    private Button newNoteButton;
    private Button closeNSave;
    private Button saveTitle;
    private static final int MAX_PANEL_WIDTH = 260;
    private static final int MAX_PANEL_HEIGHT = 260;
    private static final int SCREEN_MARGIN = 12;
    private static final int CONTROLS_SPACE = 48;
    private NotesList notesList;
    private Component screenMessage;
    private int screenMessageTicks;
    private Note noteBeingEdited;
    private enum currMode {
        mainMenu, createNote, editNote
    }

    private currMode mode = currMode.mainMenu;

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

        if (mode != currMode.mainMenu) {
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

        if (mode != currMode.mainMenu) {
            return;
        }


        //Begin NoteList Logic
        graphics.centeredText(
                this.font,
                Component.translatable("key.lettered-notetaking.notes.title"),
                this.width / 2,
                panelY() + 10,
                0xFFFFFFFF
        );


    }
    @Override
    protected void init() {
        int buttonWidth = 80;
        int buttonX = (this.width - buttonWidth) / 2;
        int buttonY = panelY() + panelHeight() + 15;

        this.closeButton = Button.builder(
                Component.translatable("gui.done"),
                _ -> this.onClose()
        ).bounds(buttonX + 50, buttonY, buttonWidth, 20).build();

        this.newNoteButton = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.create"),
                _ -> this.createNote()
        ).bounds(buttonX - 50, buttonY, buttonWidth, 20).build();

        this.closeNSave = Button.builder(
                Component.translatable("screen.lettered-notetaking.notes.saveNexit"),
                _ -> this.saveNote()
        ).bounds(buttonX, buttonY - 60, buttonWidth, 20).build();

        this.addRenderableWidget(closeButton);
        this.addRenderableWidget(newNoteButton);
        this.addRenderableWidget(closeNSave);


        this.titleBox = new EditBox(
                this.font,
                this.width / 2 - (panelWidth()/2),
                this.height / 2 - (panelHeight()/2),
                panelWidth() + 30,
                this.font.lineHeight + 4,
                Component.literal("Note Title..."));
        this.titleBox.setHint(Component.translatable("screen.lettered-notetaking.notes.titleHint"));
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
                _ -> this.saveNote()
        ).bounds(buttonX, buttonY - 30, buttonWidth, 20).build();

        this.notesList = new NotesList(
                this.minecraft,
                panelWidth() - 30,
                panelHeight() - 40,
                panelY() + 30,
                24,
                this::editNote
        );

        this.notesList.setX(panelX() + 15);

        for (Note note : notes) {
            this.notesList.addNote(note);
        }

        this.addRenderableWidget(notesList);

        this.addRenderableWidget(saveTitle);
        renderBoxes();

    }

    private void editNote(Note note) {
        this.noteBeingEdited = note;
        this.mode = currMode.editNote;

        this.titleBox.setValue(note.title());
        this.noteBox.setValue(note.body());

        renderBoxes();
    }

    private void renderBoxes() {
        boolean editorOpen =
                mode == currMode.createNote ||
                        mode == currMode.editNote;

        titleBox.visible = editorOpen;
        titleBox.active = editorOpen;

        noteBox.visible = editorOpen;
        noteBox.active = editorOpen;

        saveTitle.visible = editorOpen;
        saveTitle.active = editorOpen;

        notesList.visible = !editorOpen;
        notesList.active = !editorOpen;

        closeButton.visible = !editorOpen;
        closeButton.active = !editorOpen;

        newNoteButton.visible = !editorOpen;
        newNoteButton.active = !editorOpen;

        closeNSave.visible = false;
        closeNSave.active = false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public void saveNote() {
        String title = titleBox.getValue();
        String body = noteBox.getValue();

        if (title.isBlank()) {
            showScreenMessage(
                    Component.literal("The title can't be empty!")
            );
            return;
        }

        if (mode == currMode.createNote) {
            if (this.minecraft.player == null) {
                return;
            }

            notes.add(new Note(
                    title,
                    body,
                    UUID.randomUUID(),
                    this.minecraft.player.getUUID()
            ));
        }
        else if (
                mode == currMode.editNote &&
                        noteBeingEdited != null
        ) {
            int index = notes.indexOf(noteBeingEdited);

            if (index >= 0) {
                Note updatedNote = new Note(
                        title,
                        body,
                        noteBeingEdited.noteId(),
                        noteBeingEdited.playerId()
                );

                notes.set(index, updatedNote);
            }
        }

        noteStore.saveNotes(notes);

        noteBeingEdited = null;
        mode = currMode.mainMenu;
        rebuildWidgets();
    }

    public void createNote() {
        mode = currMode.createNote;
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

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (
                noteBox.isFocused() &&
                        event.key() == InputConstants.KEY_TAB
        )
        {
            completeTrailingItemName();
            return true;
        }
        return super.keyPressed(event);
    }

    public void completeTrailingItemName() {

    }



}

