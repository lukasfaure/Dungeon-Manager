package fr.communautedelanneau.dungeon.core.edit;

public class EditResult {
    public final String message;
    public final boolean success;

    public EditResult(String message, boolean success) {
        this.message = message;
        this.success = success;
    }
}
