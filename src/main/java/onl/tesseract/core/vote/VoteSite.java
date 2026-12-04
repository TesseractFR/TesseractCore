package onl.tesseract.core.vote;

import java.time.Duration;
import java.util.Objects;

public final class VoteSite {

    private final String serviceName;
    private final String address;
    private final Duration delay;

    public VoteSite(String serviceName, String address, Duration delay) {
        this.serviceName = Objects.requireNonNull(serviceName, "serviceName");
        this.address = Objects.requireNonNull(address, "address");
        this.delay = Objects.requireNonNull(delay, "delay");
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getAddress() {
        return address;
    }

    public Duration getDelay() {
        return delay;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof VoteSite that))
            return false;
        return serviceName.equals(that.serviceName) && address.equals(that.address) && delay.equals(that.delay);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceName, address, delay);
    }

    @Override
    public String toString() {
        return "VoteSite(serviceName=" + serviceName + ", address=" + address + ", delay=" + delay + ")";
    }
}
