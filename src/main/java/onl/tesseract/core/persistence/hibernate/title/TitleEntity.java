package onl.tesseract.core.persistence.hibernate.title;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.core.title.Title;

@Entity
@Table(name = "t_title")
public class TitleEntity {

    @Id
    @Column(name = "name")
    private String id;
    @Column(name = "text_m")
    private String nameM;
    @Column(name = "text_f")
    private String nameF;

    protected TitleEntity() {
        // Required by JPA
    }

    public TitleEntity(String id, String nameM, String nameF) {
        this.id = id;
        this.nameM = nameM;
        this.nameF = nameF;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNameM() {
        return nameM;
    }

    public void setNameM(String nameM) {
        this.nameM = nameM;
    }

    public String getNameF() {
        return nameF;
    }

    public void setNameF(String nameF) {
        this.nameF = nameF;
    }

    public Title toModel() {
        return new Title(id, nameM, nameF);
    }

    public static TitleEntity fromModel(Title model) {
        return new TitleEntity(model.getId(), model.getNameM(), model.getNameF());
    }
}
