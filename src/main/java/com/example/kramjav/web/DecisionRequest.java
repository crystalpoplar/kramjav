package com.example.kramjav.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record DecisionRequest(
	String model,
	String prompt,
	String text,
	String ask,
	Map<String, String> choices,
	List<AiRequest.Message> messages,
	String system
) {
	public String normalizedPrompt() {
		if (prompt != null && !prompt.isBlank()) {
			return prompt.trim();
		}
		if (text != null && !text.isBlank()) {
			return text.trim();
		}
		if (messages != null) {
			for (AiRequest.Message message : messages) {
				if (message != null && "user".equalsIgnoreCase(normalizeRole(message.role()))
					&& message.content() != null && !message.content().isBlank()) {
					return message.content().trim();
				}
			}
		}
		return null;
	}

	public Map<String, String> normalizedChoices() {
		Map<String, String> normalized = new LinkedHashMap<>();
		if (choices == null) {
			return normalized;
		}
		choices.forEach((key, description) -> {
			if (key != null && !key.isBlank() && description != null && !description.isBlank()) {
				normalized.put(key.trim(), description.trim());
			}
		});
		return normalized;
	}

	private static String normalizeRole(String role) {
		return role == null || role.isBlank() ? "user" : role.trim().toLowerCase();
	}
}
