package dk.ek.eksamensprojekt.attendance;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/checkin")
class AttendanceController {

    private final AttendanceService service;

    AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping("/events")
    ResponseEntity<List<CheckInEventResponse>> todaysEvents() {
        return ResponseEntity.ok(service.getTodaysEvents(LocalDateTime.now()));
    }

    @GetMapping("/events/{eventId}/members")
    ResponseEntity<List<CheckInMemberResponse>> members(@PathVariable Long eventId) {
        return ResponseEntity.ok(service.getMembersToCheckIn(eventId, LocalDateTime.now()));
    }

    @PostMapping("/events/{eventId}/members/{memberId}")
    ResponseEntity<Void> checkIn(@PathVariable Long eventId, @PathVariable Long memberId) {
        service.checkIn(eventId, memberId, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
