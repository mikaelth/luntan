package se.uu.ebc.luntan.enums;

public enum IndCourseTeacherKind
{
	Coordinator("Koordinator"),
	Supervisor("Handledare"),
	FormalSupervisor("Formell handledare"),
	Reader("Ämnesgranskare"),
	SubjectManager("Ämnesansvarig"),
	Examiner("Examinator");

	private final String designation;

	private IndCourseTeacherKind(final String name){
		this.designation = name;
	}

    @Override
    public String toString() { return designation; }

}
