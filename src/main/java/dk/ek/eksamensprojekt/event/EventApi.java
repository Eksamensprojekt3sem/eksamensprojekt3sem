package dk.ek.eksamensprojekt.event;

import java.time.LocalDate;
import java.util.List;

public interface EventApi {

    EventInfo getEvent(Long id);

    List<EventInfo> getEventsOn(LocalDate date);

    List<Long> getParticipantMemberIds(Long eventId);
}
