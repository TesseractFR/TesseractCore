package onl.tesseract.core.vote;

import onl.tesseract.lib.repository.ReadRepository;

import java.util.List;

public interface VoteSiteRepository extends ReadRepository<VoteSite, String> {

    List<VoteSite> getAll();
}
