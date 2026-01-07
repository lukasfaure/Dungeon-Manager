package fr.communautedelanneau.dungeon.web.dto;

import java.util.Map;

public record EditResultDto(boolean success, String errorCode, String message, Map<String, Object> data) {
    public static EditResultDto ok(String message) {
        return new EditResultDto(true, "NONE", message, Map.of());
    }

    public static EditResultDto ko(String code, String message) {
        return new EditResultDto(false, code, message, Map.of());
    }
}