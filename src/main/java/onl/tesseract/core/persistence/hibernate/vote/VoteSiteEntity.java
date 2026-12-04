package onl.tesseract.core.persistence.hibernate.vote;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.core.vote.VoteSite;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "t_vote_site")
public class VoteSiteEntity {

    @Id
    @Column(name = "service_name")
    private String serviceName;

    private String address;

    @Column(name = "delay_minutes")
    private int delayMinutes;

    protected VoteSiteEntity() {
        // Required by JPA
    }

    public VoteSiteEntity(String serviceName, String address, int delayMinutes) {
        this.serviceName = serviceName;
        this.address = address;
        this.delayMinutes = delayMinutes;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getAddress() {
        return address;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public VoteSite toModel() {
        return new VoteSite(serviceName, address, Duration.of(delayMinutes, ChronoUnit.MINUTES));
    }

    public static VoteSiteEntity fromModel(VoteSite model) {
        return new VoteSiteEntity(model.getServiceName(), model.getAddress(), (int) model.getDelay().toMinutes());
    }
}
