package se.uu.ebc.luntan.mapping;

import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import se.uu.ebc.rec.CourseInstanceRec;
import se.uu.ebc.enums.EventType;
import se.uu.ebc.luntan.entity.CourseInstance;

@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CourseInstanceBPMapper {

	CourseInstanceBPMapper INSTANCE = Mappers.getMapper( CourseInstanceBPMapper.class );

	@Mappings({
		@Mapping(target = "year", source = "ci.economyDoc.year"),
		@Mapping(target = "ciId", source = "ci.id"),
		@Mapping(target = "courseId", source = "ci.course.id"),
		@Mapping(target = "courseCode", source = "ci.course.code"),
		@Mapping(target = "ciDesignation",  source = "ci.designation"),
		@Mapping(target = "extraDesignation", source = "ci.extraDesignation"),
		@Mapping(target = "instanceCode", source = "ci.instanceCode"),
		@Mapping(target = "note", source = "ci.note"),
		@Mapping(target = "eventType", source = "eventType")

  })
  CourseInstanceRec toCiRec(CourseInstance ci, EventType eventType);
}

