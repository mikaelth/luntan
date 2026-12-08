package se.uu.ebc.luntan.events;

import se.uu.ebc.enums.EventType;

public record CourseUpdatedEvent (
    Long ciId,
    EventType eventType
) 	{}
