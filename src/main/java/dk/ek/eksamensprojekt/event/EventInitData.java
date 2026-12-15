package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.team.TeamApi;
import dk.ek.eksamensprojekt.team.TeamInfo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.time.LocalDate;

@Component
@Order(3)
class EventInitData implements CommandLineRunner {

    private static final int MONTHS_BACK = 3;
    private static final int MONTHS_AHEAD = 2;

    private final EventRepository eventRepository;
    private final TeamApi teamApi;

    EventInitData(EventRepository eventRepository, TeamApi teamApi) {
        this.eventRepository = eventRepository;
        this.teamApi = teamApi;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<TeamInfo> teams = teamApi.getAllTeams();
        Long beginnerTeamId = findTeamId(teams, "Begynderhold");
        Long advancedTeamId = findTeamId(teams, "Øvede");

        YearMonth thisMonth = YearMonth.now();

        for (int offset = -MONTHS_BACK; offset <= MONTHS_AHEAD; offset++) {
            seedMonth(thisMonth.plusMonths(offset), offset, beginnerTeamId, advancedTeamId);
        }

        LocalDate today = LocalDate.now();

        seed(EventType.TRAINING, advancedTeamId,
                "Check-in træning", YearMonth.from(today),
                today.getDayOfMonth(), 17, 0, 90,
                RegistrationMode.PRE_REGISTERED);
    }

    private Long findTeamId(List<TeamInfo> teams, String name) {
        return teams.stream()
                .filter(team -> team.name().equals(name))
                .map(TeamInfo::id)
                .findFirst()
                .orElseThrow();

    }

    private void seedMonth(YearMonth month, int offset, Long beginnerTeamId, Long advancedTeamId) {
        seed(EventType.TRAINING, beginnerTeamId, "Begyndertræning", month, 5, 19, 30, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, advancedTeamId, "Træning for øvede", month, 12, 18, 0, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, advancedTeamId, "Konkurrencetræning", month, 12, 20, 0, 90, RegistrationMode.PRE_REGISTERED);
        seed(EventType.TRAINING, null, "Fælles træning for hele klubben", month, 26, 11, 0, 120, RegistrationMode.PRE_REGISTERED);

        switch (offset) {
            case -3 -> seed(EventType.TOURNAMENT, null, "Efterårsturnering", month, 14, 9, 0, 420, RegistrationMode.SELF_SIGNUP, "Åben turnering for alle bæltegrader. Medbring egen dragt og beskyttelse.", 14);
            case -2 -> seed(EventType.GRADING, beginnerTeamId, "Bæltegraduering for begyndere", month, 21, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED, "Graduering til næste bæltegrad. Instruktøren udvælger deltagerne.", 7);
            case -1 -> seed(EventType.GATHERING, null, "Klubaften med pizza", month, 10, 18, 0, null, RegistrationMode.SELF_SIGNUP);
            case 0 -> {
                seed(EventType.GRADING, null, "Bæltegraduering for øvede", month, 19, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED, "Graduering til næste bæltegrad. Instruktøren udvælger deltagerne.", 7);
                seed(EventType.GATHERING, null, "Julefrokost", month, 19, 18, 0, null, RegistrationMode.SELF_SIGNUP);
            }
            case 1 -> seed(EventType.TOURNAMENT, null, "Vinterturnering", month, 9, 9, 0, 420, RegistrationMode.SELF_SIGNUP, "Åben turnering for alle bæltegrader. Medbring egen dragt og beskyttelse.", 14);
            case 2 -> seed(EventType.GRADING, null, "Graduering for konkurrenceholdet", month, 20, 10, 0, 180, RegistrationMode.INSTRUCTOR_SELECTED, "Graduering til næste bæltegrad. Instruktøren udvælger deltagerne.", 7);
            default -> {
            }
        }
    }

    private void seed(EventType type, Long teamId, String title, YearMonth month, int day,
                      int hour, int minute, Integer durationMinutes, RegistrationMode registrationMode) {
        seed(type, teamId, title, month, day, hour, minute, durationMinutes, registrationMode, null, null);
    }

    private void seed(EventType type, Long teamId, String title, YearMonth month, int day,
                      int hour, int minute, Integer durationMinutes, RegistrationMode registrationMode, String description, Integer deadlineDaysBefore) {
        LocalDateTime startsAt = month.atDay(day).atTime(hour, minute);
        LocalDateTime endsAt = durationMinutes == null ? null : startsAt.plusMinutes(durationMinutes);
        LocalDateTime registrationDeadline = deadlineDaysBefore == null ? null : startsAt.minusDays(deadlineDaysBefore);

        if (eventRepository.existsByTitleAndStartsAt(title, startsAt)) {
            return;
        }

        eventRepository.save(Event.create(type, teamId, title, startsAt,
                endsAt, registrationMode, description, registrationDeadline));
    }
}
