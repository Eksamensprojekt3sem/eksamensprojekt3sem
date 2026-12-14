package dk.ek.eksamensprojekt.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

record CreateEventRequest(

        @NotNull
        EventType type,

        Long teamId,

        @NotBlank
        @Size(max = Event.TITLE_MAX_LENGTH)
        String title,

        @NotNull
        LocalDateTime startsAt,

        LocalDateTime endsAt,

        @NotNull
        RegistrationMode registrationMode,

        @Size(max = Event.DESCRIPTION_MAX_LENGTH)
        String description,

        LocalDateTime registrationDeadline
) {

}