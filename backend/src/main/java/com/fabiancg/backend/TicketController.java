package com.fabiancg.backend;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketRecordRepository repo;

    public TicketController(TicketRecordRepository repo) { this.repo = repo; }

    @GetMapping
    public List<TicketRecord> listar() { return repo.findAll(); }

    @PutMapping("/{id}")
    public TicketRecord guardar(@PathVariable Long id, @RequestBody TicketRecord t) {
        t.setId(id);
        return repo.save(t);
    }

    @DeleteMapping("/{id}")
    public void borrar(@PathVariable Long id) { repo.deleteById(id); }
}