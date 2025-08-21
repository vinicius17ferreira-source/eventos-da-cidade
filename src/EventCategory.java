public enum EventCategory {
    FESTA_ANIVERSARIO("Festa de aniversário da cidade"),
    SHOW("Show");

    private final String descricao;

    EventCategory(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static EventCategory fromString(String text) {
        if (text == null) return null;
        for (EventCategory c : EventCategory.values()) {
            if (c.name().equalsIgnoreCase(text.trim())
                || c.getDescricao().equalsIgnoreCase(text.trim())) {
                return c;
            }
        }
        // fallback por palavras-chave simples
        text = text.toLowerCase();
        if (text.contains("anivers")) return FESTA_ANIVERSARIO;
        if (text.contains("show")) return SHOW;
        return null;
    }
}