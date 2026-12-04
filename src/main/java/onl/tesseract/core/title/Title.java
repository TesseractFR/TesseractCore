package onl.tesseract.core.title;

import onl.tesseract.lib.gender.Gender;

import java.util.Objects;

public final class Title {

    private final String id;
    private final String nameM;
    private final String nameF;

    public Title(String id, String nameM, String nameF) {
        this.id = Objects.requireNonNull(id, "id");
        this.nameM = Objects.requireNonNull(nameM, "nameM");
        this.nameF = Objects.requireNonNull(nameF, "nameF");
    }

    public String getId() {
        return id;
    }

    public String getNameM() {
        return nameM;
    }

    public String getNameF() {
        return nameF;
    }

    public String getDisplayName(Gender gender) {
        return gender == Gender.FEMALE ? nameF : nameM;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Title title))
            return false;
        return id.equals(title.id) && nameM.equals(title.nameM) && nameF.equals(title.nameF);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nameM, nameF);
    }

    @Override
    public String toString() {
        return "Title(id=" + id + ", nameM=" + nameM + ", nameF=" + nameF + ")";
    }
}
