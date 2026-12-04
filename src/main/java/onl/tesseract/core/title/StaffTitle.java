package onl.tesseract.core.title;

public enum StaffTitle {
    ADMINISTRATEUR("Administrateur", "Administratrice"),
    MODERATEUR("Modérateur", "Modératrice"),
    MEDIATEUR("Médiateur", "Médiatrice"),
    ANIMATEUR("Animateur", "Animatrice"),
    GUIDE("Guide", "Guide");

    private final String nameM;
    private final String nameF;

    StaffTitle(String nameM, String nameF) {
        this.nameM = nameM;
        this.nameF = nameF;
    }

    public String getNameM() {
        return nameM;
    }

    public String getNameF() {
        return nameF;
    }

    public Title getTitle() {
        return new Title(name(), nameM, nameF);
    }
}
