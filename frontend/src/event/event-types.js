const EVENT_TYPE_LABELS = {
    TRAINING: "Træning",
    GATHERING: "Arrangement",
    TOURNAMENT: "Stævne",
    GRADING: "Graduering",
};

export function formatEventType(type) {
    return EVENT_TYPE_LABELS[type];
}