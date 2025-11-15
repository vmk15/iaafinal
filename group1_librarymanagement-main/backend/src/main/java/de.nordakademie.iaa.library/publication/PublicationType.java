package de.nordakademie.iaa.library.publication;

public enum PublicationType {
    BUCH,
    MAGAZIN,
    ARTIKEL,
    THESIS,
    REPORT,
    ANDERES;

    public static PublicationType fromLabel(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("type missing");
        }
        return PublicationType.valueOf(raw.trim().toUpperCase());
    }
}
