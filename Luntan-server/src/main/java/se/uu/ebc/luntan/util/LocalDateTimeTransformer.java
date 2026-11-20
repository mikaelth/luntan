package se.uu.ebc.luntan.util;

import flexjson.transformer.AbstractTransformer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Flexjson serialization transformer for java.time.LocalDateTime.
 * flexjson's DateTransformer only handles java.util.Date, so it fails on LocalDateTime fields.
 * Null values are written as an empty string, like DateNullTransformer does.
 */
public class LocalDateTimeTransformer extends AbstractTransformer {

	private final DateTimeFormatter formatter;

	public LocalDateTimeTransformer(String pattern) {
		this.formatter = DateTimeFormatter.ofPattern(pattern);
	}

	@Override
	public void transform(Object object) {
		if (object == null) {
			getContext().writeQuoted("");
		} else {
			getContext().writeQuoted(formatter.format((LocalDateTime) object));
		}
	}
}
