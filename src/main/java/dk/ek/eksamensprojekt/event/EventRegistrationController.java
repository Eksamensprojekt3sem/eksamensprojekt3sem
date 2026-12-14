package dk.ek.eksamensprojekt.event;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}")
class EventRegistrationController {

    private final EventRegistrationService service;

    EventRegistrationController(EventRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/registrations")
    ResponseEntity<Void> register(@PathVariable Long eventId, @Valid @RequestBody RegisterForEventRequest request, Authentication auth) {
        service.register(eventId, request.memberId(), auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/registrations/{memberId}")
    ResponseEntity<Void> cancel(@PathVariable Long eventId, @PathVariable Long memberId, Authentication auth) {
        service.cancel(eventId, memberId, auth.getName());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/participants")
    ResponseEntity<List<ParticipantResponse>> participants(@PathVariable Long eventId){
        return ResponseEntity.ok(service.getParticipants(eventId));
    }

    @GetMapping("/my-registrations")
    ResponseEntity<MyRegistrationsResponse> myRegistrations(@PathVariable Long eventId, Authentication auth) {
        return ResponseEntity.ok(service.getMyRegistrations(eventId, auth.getName()));
    }
}
