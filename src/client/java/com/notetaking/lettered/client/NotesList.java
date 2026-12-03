package com.notetaking.lettered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Consumer;

public final class NotesList
        extends ContainerObjectSelectionList<NotesList.NoteEntry> {

    private final Consumer<Note> onEdit;
    private final Font font;

    public NotesList(
            Minecraft minecraft,
            int width,
            int height,
            int y,
            int itemHeight,
            Consumer<Note> onEdit
    ) {
        super(minecraft, width, height, y, itemHeight);

        this.font = minecraft.font;
        this.onEdit = onEdit;
    }

    public void addNote(Note note) {
        this.addEntry(
                new NoteEntry(note, font, onEdit)
        );
    }

    public void reloadNotes(List<Note> notes) {
        this.clearEntries();

        for (Note note : notes) {
            this.addNote(note);
        }

        this.refreshScrollAmount();
    }

    public static final class NoteEntry
            extends ContainerObjectSelectionList.Entry<NoteEntry> {

        private final Note note;
        private final Font font;
        private final Button editButton;

        NoteEntry(
                Note note,
                Font font,
                Consumer<Note> onEdit
        ) {
            this.note = note;
            this.font = font;

            this.editButton = Button.builder(
                    Component.literal("Edit"),
                    _ -> onEdit.accept(note)
            ).bounds(0, 0, 60, 20).build();
        }

        @Override
        public @NonNull List<? extends GuiEventListener> children() {
            return List.of(editButton);
        }

        @Override
        public @NonNull List<? extends NarratableEntry> narratables() {
            return List.of(editButton);
        }

        @Override
        public void extractContent(
                GuiGraphicsExtractor graphics,
                int mouseX,
                int mouseY,
                boolean hovered,
                float delta
        ) {
            graphics.text(
                    font,
                    Component.literal(note.title()),
                    getContentX(),
                    getContentY() + 6,
                    0xFFFFFFFF,
                    true
            );

            editButton.setPosition(
                    getContentRight() - editButton.getWidth(),
                    getContentY()
            );

            editButton.extractRenderState(
                    graphics,
                    mouseX,
                    mouseY,
                    delta
            );
        }
    }
}