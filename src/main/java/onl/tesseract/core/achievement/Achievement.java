package onl.tesseract.core.achievement;

import java.util.Objects;

public final class Achievement {

    private final String condition;
    private final String name;
    private final int id;
    private final String displayName;

    public Achievement(String condition, String name, int id, String displayName) {
        this.condition = Objects.requireNonNull(condition, "condition");
        this.name = Objects.requireNonNull(name, "name");
        this.id = id;
        this.displayName = Objects.requireNonNull(displayName, "displayName");
    }

    public String getCondition() {
        return condition;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Achievement that))
            return false;
        return id == that.id
                && condition.equals(that.condition)
                && name.equals(that.name)
                && displayName.equals(that.displayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(condition, name, id, displayName);
    }

    @Override
    public String toString() {
        return "Achievement(condition=" + condition + ", name=" + name + ", id=" + id
                + ", displayName=" + displayName + ")";
    }
}
