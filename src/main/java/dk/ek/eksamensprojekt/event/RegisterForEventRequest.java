package dk.ek.eksamensprojekt.event;

import jakarta.validation.constraints.NotNull;

record RegisterForEventRequest(
        @NotNull
        Long memberId
) {
}
