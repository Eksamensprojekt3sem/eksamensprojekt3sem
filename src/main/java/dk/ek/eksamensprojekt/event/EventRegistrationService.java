package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
class EventRegistrationService {
    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final AccountApi accountApi;
    private final MemberApi memberApi;

    EventRegistrationService(EventRepository eventRepository,
                             EventRegistrationRepository registrationRepository,
                             AccountApi accountApi,
                             MemberApi memberApi) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.accountApi = accountApi;
        this.memberApi = memberApi;
    }

    @Transactional
    void register(Long eventId, Long memberId, String callerEmail) {
        checkCanChangeRegistration(eventId, memberId, callerEmail);

        Optional<EventRegistration> existing =
                registrationRepository.findByEventIdAndMemberId(eventId, memberId);

        if (existing.isEmpty()) {
            registrationRepository.save(EventRegistration.create(eventId, memberId));
        } else if (existing.get().getStatus() == EventRegistrationStatus.REGISTERED) {
            throw new ConflictException("Du er allerede tilmeldt.");
        } else {
            // Hvis de er afmeldt, kan de tilmeldes igen
            existing.get().register();
        }
    }

    @Transactional
    void cancel(Long eventId, Long memberId, String callerEmail) {
        checkCanChangeRegistration(eventId, memberId, callerEmail);

        EventRegistration registration = registrationRepository
                .findByEventIdAndMemberId(eventId, memberId)
                .filter(r -> r.getStatus() == EventRegistrationStatus.REGISTERED)
                .orElseThrow(() -> new NotFoundException("Du er ikke tilmeldt."));

        registration.cancel();
    }

    // Hjælpemetode: fælles tjek for tilmelding og afmelding (event, ejerskab, selvtilmelding, åben tilmelding)
    private void checkCanChangeRegistration(Long eventId, Long memberId, String callerEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke."));

        Long accountId = accountApi.getAccountId(callerEmail);
        if (!memberApi.isOwnedBy(memberId, accountId)) {
            throw new NotFoundException("Medlemmet findes ikke.");
        }

        if (event.getRegistrationMode() != RegistrationMode.SELF_SIGNUP) {
            throw new InvalidInputException("Dette event har ikke selvtilmelding.");
        }

        if (!event.isOpenForRegistration(LocalDateTime.now())) {
            throw new InvalidInputException("Tilmeldingen er lukket.");
        }
    }
}