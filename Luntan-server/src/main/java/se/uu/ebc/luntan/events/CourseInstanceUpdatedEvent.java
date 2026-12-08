package se.uu.ebc.luntan.events;

import se.uu.ebc.enums.EventType;

public record CourseInstanceUpdatedEvent (
    Long ciId,
    EventType eventType
) 	{}
