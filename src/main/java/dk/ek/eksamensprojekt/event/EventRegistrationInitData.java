package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Component
@Order(4)
class EventRegistrationInitData implements CommandLineRunner {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final MemberApi memberApi;

    EventRegistrationInitData(
            EventRegistrationRepository registrationRepository,
            EventRepository eventRepository,
            MemberApi memberApi) {

        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.memberApi = memberApi;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (registrationRepository.count() > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        Event event = eventRepository.findAll().stream()
                .filter(e -> e.getRegistrationMode() == RegistrationMode.SELF_SIGNUP)
                .filter(e -> e.getTeamId() == null)
                .filter(e -> e.isOpenForRegistration(now))
                .min(Comparator.comparing(Event::getStartsAt))
                .orElse(null);

        if (event == null) {
            return;
        }

        List<MemberInfo> members = memberApi.getAllMembers();

        MemberInfo emma = findMember(members, "Emma", "Jensen");
        MemberInfo oliver = findMember(members, "Oliver", "Jensen");
        MemberInfo peter = findMember(members, "Peter", "Hansen");

        if (emma == null || oliver == null || peter == null) {
            return;
        }

        registrationRepository.saveAll(List.of(
                EventRegistration.create(event.getId(), emma.id()),
                EventRegistration.create(event.getId(), oliver.id()),
                EventRegistration.create(event.getId(), peter.id())
        ));
    }

    private MemberInfo findMember(List<MemberInfo> members,
                                  String firstName, String lastName) {

        return members.stream()
                .filter(member -> member.firstName().equals(firstName)
                        && member.lastName().equals(lastName))
                .findFirst()
                .orElse(null);
    }
}