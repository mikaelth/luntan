package  se.uu.ebc.luntan.entity;


import java.time.LocalDateTime;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

import java.util.Set;
import java.util.List;
import java.util.Optional;

import java.util.HashSet;
import java.util.stream.Collectors;
import static java.util.stream.Collectors.*;




import lombok.extern.slf4j.Slf4j;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import se.uu.ebc.enums.Department;
import se.uu.ebc.luntan.enums.*;
import se.uu.ebc.luntan.entity.IndividualCourseTeacher;

@Slf4j
//@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "INDIVIDUAL_COURSE_REGISTRATION")
public class IndividualCourseRegistration extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

	@Column(name = "STARTDATE")
	private LocalDateTime startDate;

	@NotNull
	@Column(name = "STUDENT")
	private String studentName;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "COORDDEPT")
	private Department department;

	@NotNull
	@Column(name = "IBGREG")
	private boolean ibgReg;

	@Column(name = "DONE")
	private boolean studentDone;

	@Column(name = "COURSEVALUATION")
	private boolean courseEvalSetUp;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "COURSE_BAG_FK")
	private IndividualYearlyCourse courseBag;

    @ManyToOne
    @JoinColumn(name = "CREDIT_BASIS_FK")
	private IndividualCourseCreditBasis creditBasisRecord;

	@Column(name = "NOTE")
	private String note;

	@OneToMany(mappedBy = "assignment",cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<IndividualCourseTeacher> teachers = new HashSet<IndividualCourseTeacher>();

	// Business methods


	public Optional<IndividualCourseTeacher> getCoordinator() {
		Optional<IndividualCourseTeacher> coordinator = null;
		try {
		coordinator = Optional.of (
				teachers
				.stream()
  				.filter( c -> c.getTeacherType().equals (IndCourseTeacherKind.Coordinator) )
				.collect( Collectors.collectingAndThen( Collectors.toList(), list ->list.get(0) )) 
			);
		} catch (Exception e) {
			coordinator = Optional.empty();
		} finally {
			return coordinator;
		}
	}

	public List<IndividualCourseTeacher> getSupervisors() {
		List<IndividualCourseTeacher> supervisors = teachers
			.stream()
  			.filter( c -> c.getTeacherType().equals (IndCourseTeacherKind.Supervisor) )
			.collect( Collectors.toList() );
		return supervisors;
	}

	public List<IndividualCourseTeacher> getReaders() {
		List<IndividualCourseTeacher> readers = teachers
			.stream()
  			.filter( c -> c.getTeacherType().equals (IndCourseTeacherKind.Reader) )
			.collect( Collectors.toList() );
		return readers;
	}

	public List<IndividualCourseTeacher> getSuperAndReader() {
		List<IndividualCourseTeacher> supervisors = teachers
			.stream()
  			.filter( c -> ((c.getTeacherType().equals (IndCourseTeacherKind.Supervisor)) || (c.getTeacherType().equals (IndCourseTeacherKind.Reader))) )
			.collect( Collectors.toList() );
		return supervisors;
	}

	public boolean isAssignedCreditRecord() {
		return creditBasisRecord == null ? false : true;
	}

	public LocalDateTime getRegistrationDate() {
		return this.creationDate;
	}

	public Integer getStudents() {
		return 1;
	}

	public Float computeSupervisorsGrant() {
		return this.courseBag.computeSuperGrant(1);
//		return this.courseBag.computeSuperGrant(1)/(getSupervisors().isEmpty() ? 1 : getSupervisors().size());
	}

	public Float computeReadersGrant() {
//		return this.courseBag.computeReadGrant(1)/(getReaders().isEmpty() ? 1 : getReaders().size());

		return computeSupervisorsGrant() == 0.0f ? this.courseBag.computeReadGrant(1) : 0.0f;

//		return computeSupervisorsGrant() == 0.0f ? (this.courseBag.computeReadGrant(1)/( getReaders().isEmpty() ? 1 : lots) ) : 0.0f;
//		return computeSupervisorsGrant() == 0.0f ? (this.courseBag.computeReadGrant(1)/(getReaders().isEmpty() ? 1 : getReaders().size())) : 0.0f;
	}

	public Integer getReadersTeachFactors() {
		return this.getReaders()
			.stream()
			.mapToInt (x -> x.getTeachFactor())
			.sum();
	}

	public Integer getSupervisorsTeachFactors() {
		return this.getSupervisors()
			.stream()
			.mapToInt (x -> x.getTeachFactor())
			.sum();
	}
}
