package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import dk.ek.eksamensprojekt.team.TeamApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
class EventRegistrationService {
    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final AccountApi accountApi;
    private final MemberApi memberApi;
    private final TeamApi teamApi;

    EventRegistrationService(EventRepository eventRepository,
                             EventRegistrationRepository registrationRepository,
                             AccountApi accountApi,
                             MemberApi memberApi,
                             TeamApi teamApi) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.accountApi = accountApi;
        this.memberApi = memberApi;
        this.teamApi = teamApi;
    }

    @Transactional
    void register(Long eventId, Long memberId, String callerEmail) {
       Event event = checkCanChangeRegistration(eventId, memberId, callerEmail);

        Optional<EventRegistration> existing =
                registrationRepository.findByEventIdAndMemberId(eventId, memberId);

        if (event.getRegistrationMode() == RegistrationMode.PRE_REGISTERED) {
            registerPreRegistered(event, memberId, existing);
            return;
        }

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
       Event event = checkCanChangeRegistration(eventId, memberId, callerEmail);

       if (event.getRegistrationMode() == RegistrationMode.PRE_REGISTERED) {
           cancelPreRegistered(eventId, event, memberId);
           return;
       }

        EventRegistration registration = registrationRepository
                .findByEventIdAndMemberId(eventId, memberId)
                .filter(r -> r.getStatus() == EventRegistrationStatus.REGISTERED)
                .orElseThrow(() -> new NotFoundException("Du er ikke tilmeldt."));

        registration.cancel();
    }

    @Transactional(readOnly = true)
    List<ParticipantResponse> getParticipants(Long eventId){
        List<Long> memberIds = getParticipantMemberIds(eventId);

        return memberApi.getMembers(memberIds).stream()
                .map(ParticipantResponse::from)
                .sorted(Comparator.comparing(ParticipantResponse::displayName))
                .toList();
    }

    @Transactional(readOnly = true)
    MyRegistrationsResponse getMyRegistrations(Long eventId, String callerEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke."));

        if (event.getRegistrationMode() == RegistrationMode.INSTRUCTOR_SELECTED) {
            return new MyRegistrationsResponse(false, List.of());
        }

        Long accountId = accountApi.getAccountId(callerEmail);
        List<MemberInfo> members = memberApi.getMembersByAccountIds(List.of(accountId));

        List<Long> registeredMemberIds = getRegisteredMemberIds(eventId, event);

        List<MyRegistrationsResponse.MemberRegistration> memberRegistrations = members.stream()
                .map(m -> new MyRegistrationsResponse.MemberRegistration(
                        m.id(), m.firstName(), m.lastName(), registeredMemberIds.contains(m.id())))
                .toList();

        return new MyRegistrationsResponse(event.isOpenForRegistration(LocalDateTime.now()), memberRegistrations);
    }

    @Transactional(readOnly = true)
    List<Long> getParticipantMemberIds(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke."));

        return getRegisteredMemberIds(eventId, event);
    }

    // Hjælpemetode: fælles tjek for tilmelding og afmelding (event, ejerskab, selvtilmelding, åben tilmelding)
    private Event checkCanChangeRegistration(Long eventId, Long memberId, String callerEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke."));

        Long accountId = accountApi.getAccountId(callerEmail);
        if (!memberApi.isOwnedBy(memberId, accountId)) {
            throw new NotFoundException("Medlemmet findes ikke.");
        }

        if (event.getRegistrationMode() == RegistrationMode.INSTRUCTOR_SELECTED) {
            throw new InvalidInputException("Dette event har ikke selvtilmelding.");
        }

        if (!event.isOpenForRegistration(LocalDateTime.now())) {
            throw new InvalidInputException("Tilmeldingen er lukket.");
        }
        return event;
    }

    private List<Long> getRegisteredMemberIds(Long eventId, Event event) {
        if (event.getRegistrationMode() == RegistrationMode.PRE_REGISTERED) {
            return getPreRegisteredMemberIds(eventId, event);
        }

        if (event.getRegistrationMode() == RegistrationMode.SELF_SIGNUP) {
            return registrationRepository.findByEventId(eventId).stream()
                    .filter(r -> r.getStatus() == EventRegistrationStatus.REGISTERED)
                    .map(EventRegistration::getMemberId)
                    .toList();
        }

        return List.of();
    }

    private List<Long> getPreRegisteredMemberIds(Long eventId, Event event) {
        List<Long> allIds = getEligibleMemberIds(event);

        List<Long> cancelledIds;
        cancelledIds = registrationRepository.findByEventId(eventId).stream()
                .filter(s -> s.getStatus() == EventRegistrationStatus.CANCELLED)
                .map(EventRegistration::getMemberId)
                .toList();

        return allIds.stream()
                .filter(id -> !cancelledIds.contains(id))
                .toList();
    }

    private List<Long> getEligibleMemberIds(Event event) {
        List<Long> allIds;
        if (event.getTeamId() != null) {
            allIds = teamApi.getMemberIds(event.getTeamId());
        } else {
            allIds = memberApi.getAllMembers().stream()
                    .map(MemberInfo::id)
                    .toList();
        }
        return allIds;
    }

    private void registerPreRegistered(Event event, Long memberId, Optional<EventRegistration> existing) {
        if (!getEligibleMemberIds(event).contains(memberId)) {
            throw new InvalidInputException("Du er ikke tilmeldt dette event.");
        }

        if (existing.isPresent() && existing.get().getStatus().equals(EventRegistrationStatus.CANCELLED)) {
            existing.get().register();
            return;
        }

        throw new ConflictException("Du er allerede tilmeldt.");
    }

    private void cancelPreRegistered(Long eventId, Event event, Long memberId) {
        if (!getEligibleMemberIds(event).contains(memberId)) {
            throw new InvalidInputException("Du er ikke tilmeldt dette event.");
        }

        Optional<EventRegistration> existing = registrationRepository.findByEventIdAndMemberId(eventId, memberId);

        if (existing.isEmpty()) {
            EventRegistration registration = EventRegistration.create(eventId, memberId);
            registration.cancel();
            registrationRepository.save(registration);
            return;
        }

        if (existing.get().getStatus().equals(EventRegistrationStatus.CANCELLED)) {
            throw new NotFoundException("Du er ikke tilmeldt.");
        }

        existing.get().cancel();
    }
}