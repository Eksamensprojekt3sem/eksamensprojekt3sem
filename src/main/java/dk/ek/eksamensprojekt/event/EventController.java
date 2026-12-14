package dk.ek.eksamensprojekt.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
class EventController {

    private final EventService service;

    EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    ResponseEntity<List<EventResponse>> getByMonth(@RequestParam int year,
                                                   @RequestParam int month,
                                                   @RequestParam(required = false) EventType type,
                                                   @RequestParam(required = false) Long teamId) {
        return ResponseEntity.ok(service.getByMonth(year, month, type, teamId));
    }

    @GetMapping("/{id}")
    ResponseEntity<EventDetailResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
}
