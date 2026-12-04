package onl.tesseract.core.title;

import java.util.NoSuchElementException;

public class TitleService {

    private final TitleRepository repository;

    public TitleService(TitleRepository repository) {
        this.repository = repository;
    }

    public void save(Title title) {
        repository.save(title);
    }

    public Title getById(String id) {
        Title title = repository.getById(id);
        if (title == null)
            throw new NoSuchElementException("Title with id '" + id + "' not found");
        return title;
    }
}
