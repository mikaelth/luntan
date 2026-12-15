package se.uu.ebc.luntan.mapping;

import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import se.uu.ebc.rec.CourseRec;
import se.uu.ebc.enums.EventType;
import se.uu.ebc.luntan.entity.Course;

@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CourseBPMapper {

	CourseBPMapper INSTANCE = Mappers.getMapper( CourseBPMapper.class );

	@Mappings({
		@Mapping(target = "luntanId", source = "course.id"),
		@Mapping(target = "seName", source = "course.seName"),
//		@Mapping(target = "enName", source = "course.enName", defaultValue = ""),
		@Mapping(target = "code",  source = "course.code"),
//		@Mapping(target = "courseGroup", source = "course.courseGroup"),
		@Mapping(target = "courseGroup", expression = "java(course.getCourseGroup().toString())"),
		@Mapping(target = "credits", source = "course.credits"),
		@Mapping(target = "note", source = "course.note", defaultValue = ""),

		@Mapping(target = "eventType", source = "eventType")

  })
  CourseRec toCourseRec(Course course, EventType eventType);
}

