package se.uu.ebc.luntan.event;

import se.uu.ebc.enums.EventType;

public record CourseUpdatedEvent (
    Long ciId,
    EventType eventType
) 	{}
