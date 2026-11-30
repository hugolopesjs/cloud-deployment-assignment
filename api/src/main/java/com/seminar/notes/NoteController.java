package com.seminar.notes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class NoteController {

    public record NoteRequest(@NotBlank @Size(max = 500) String text) {}

    private final NoteRepository repo;
    private final String message;
    private final String version;

    public NoteController(NoteRepository repo,
                          @Value("${app.message}") String message,
                          @Value("${app.version}") String version) {
        this.repo = repo;
        this.message = message;
        this.version = version;
    }

    @GetMapping("/message")
    public Map<String, String> message() {
        return Map.of("message", message, "version", version);
    }

    @GetMapping("/notes")
    public List<Note> list() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/notes/{id}")
    public Note get(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping("/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public Note create(@Valid @RequestBody NoteRequest req) {
        return repo.save(new Note(req.text()));
    }

    @PutMapping("/notes/{id}")
    public Note update(@PathVariable Long id, @Valid @RequestBody NoteRequest req) {
        Note note = find(id);
        note.setText(req.text());
        return repo.save(note);
    }

    @DeleteMapping("/notes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.delete(find(id));
    }

    private Note find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }
}
