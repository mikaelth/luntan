package se.uu.ebc.luntan.util;

import flexjson.ObjectBinder;
import flexjson.transformer.DateTransformer;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DateNullTransformer extends DateTransformer {


	@Override
	public void transform(Object object) {

		// Don't use ReflectionToStringBuilder on JDK types (String, Date, ...): it fails on JDK 17+ (module access).
		log.debug("DateNullTransformer transform, object {}", object);

		if (object == null) {
			getContext().writeQuoted("");
		} else {
			super.transform(object);
		}
	}


	@Override
	public Object instantiate(ObjectBinder context, Object value, Type targetType, Class targetClass){
		log.debug("DateNullTransformer instantiate, value {}, type {}, class {}", value, targetType, targetClass);

		if (value == null || ((String)value).equals("")) {
			return null;
		}
		if (targetClass != null && LocalDateTime.class.isAssignableFrom(targetClass)) {
			// super.instantiate returns java.util.Date, which can't be set on a LocalDateTime field
			TemporalAccessor parsed = formatter.parseBest((String)value, LocalDateTime::from, LocalDate::from);
			return parsed instanceof LocalDateTime ? parsed : ((LocalDate)parsed).atStartOfDay();
		}
		return super.instantiate(context, value, targetType, targetClass);

	}


	private final DateTimeFormatter formatter;

	public DateNullTransformer(String format) {
		super(format);
		this.formatter = DateTimeFormatter.ofPattern(format);
	}
}
