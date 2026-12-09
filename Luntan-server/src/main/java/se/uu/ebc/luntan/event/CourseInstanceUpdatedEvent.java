package se.uu.ebc.luntan.event;

import se.uu.ebc.enums.EventType;

public record CourseInstanceUpdatedEvent (
    Long ciId,
    EventType eventType
) 	{}
