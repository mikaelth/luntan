package se.uu.ebc.luntan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.security.access.annotation.Secured;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.context.ApplicationEventPublisher;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.File;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;


import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import flexjson.JSONDeserializer;
import flexjson.JSONSerializer;
import se.uu.ebc.luntan.util.LocalDateTimeTransformer;
import flexjson.transformer.DateTransformer;
//import se.uu.ebc.bemanning.util.DateNullTransformer;

import org.jsoup.Jsoup;
import org.jsoup.select.Elements;
import org.jsoup.nodes.Document;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Calendar;
import java.util.stream.Collectors;
import static java.util.stream.Collectors.*;

import jakarta.servlet.http.HttpServletRequest;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

//

import se.uu.ebc.luntan.service.CourseService;
import se.uu.ebc.luntan.service.ProgrammeService;
import se.uu.ebc.luntan.service.ExaminersService;
import se.uu.ebc.luntan.service.bp.BPCourseService;

import se.uu.ebc.luntan.entity.Course;
import se.uu.ebc.luntan.entity.Programme;
import se.uu.ebc.luntan.entity.CourseInstance;
import se.uu.ebc.luntan.entity.EconomyDocument;
import se.uu.ebc.luntan.repo.CourseRepo;
import se.uu.ebc.luntan.repo.ProgrammeRepo;
import se.uu.ebc.luntan.repo.ExaminerRepo;
import se.uu.ebc.luntan.repo.EconomyDocumentRepo;
import se.uu.ebc.luntan.util.DateNullTransformer;
import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.luntan.vo.CourseVO;
import se.uu.ebc.luntan.vo.ProgrammeVO;
import se.uu.ebc.luntan.vo.ExaminerVO;
import se.uu.ebc.luntan.vo.ExListVO;
import se.uu.ebc.luntan.vo.CourseInstancesCSVUploadFB;
import se.uu.ebc.luntan.vo.LADOKEntryVO;
import se.uu.ebc.luntan.enums.UpdateStatus;
import se.uu.ebc.luntan.event.CourseInstanceUpdatedEvent;
import se.uu.ebc.luntan.event.CourseUpdatedEvent;

import se.uu.ebc.luntan.enums.EduBoard;
import se.uu.ebc.enums.EventType;

import lombok.extern.slf4j.Slf4j;

import se.uu.ebc.luntan.repo.CourseInstanceRepo;
import se.uu.ebc.luntan.repo.EconomyDocumentRepo;

@Slf4j
@Controller
@RequestMapping(value = "/rest")
@CrossOrigin(origins = "http://localhost:1841", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class CourseController {


	private final String INACTIVE_STATEMENT = "Kursen är avvecklad";

	@Autowired
	CourseService courseService;

	@Autowired
	ProgrammeService progService;

	@Autowired
	ExaminersService examinerService;

	@Autowired
	CourseRepo courseRepo;

	@Autowired
	ProgrammeRepo progRepo;

	@Autowired
	CourseInstanceRepo ciRepo;

	@Autowired
	EconomyDocumentRepo edRepo;

	@Autowired
	ExaminerRepo examinerRepo;

	@Autowired
	EconomyDocumentRepo edocRepo;

	@Autowired
	BPCourseService bpCourseService;

	@Autowired
    ApplicationEventPublisher publisher;

	/* Programmes */

    @RequestMapping(value="/programmes", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allProgrammes() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("programmes").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(progRepo.findAll()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/programmes/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateProgramme(@RequestBody String json, @PathVariable("id") Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ProgrammeVO cnew = new JSONDeserializer<ProgrammeVO>().use(null, ProgrammeVO.class).deserialize(json);
			cnew.setId(id);
			cnew = progService.saveProgramme(cnew);
 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("programmes").deepSerialize(cnew);
			restResponse = new StringBuilder(restResponse).insert(1, "'success': true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/programmes", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createProgramme(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ProgrammeVO cVO = new JSONDeserializer<ProgrammeVO>().use(null, ProgrammeVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			cVO = progService.saveProgramme(cVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+cVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("programmes").deepSerialize(cVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_SUBJECTCOORDINATOR")})
	@RequestMapping(value = "/programmes/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteProgramme(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			progService.deleteProgramme(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




	/* Courses */

    @RequestMapping(value="/courses", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allCourses() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("courses").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(courseRepo.findAll()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/courses/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateCourse(@RequestBody String json, @PathVariable("id") Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			Course cnew = new JSONDeserializer<Course>().use(null, Course.class).deserialize(json);
//			Course cold = courseRepo.findById(id);
			Course cold = courseRepo.findById(id).get();
			cold.copyProps(cnew);
			cnew = courseRepo.save(cold);

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("courses").deepSerialize(cnew);
			restResponse = new StringBuilder(restResponse).insert(1, "'success': true,").toString();

			publisher.publishEvent(new CourseUpdatedEvent(id, EventType.UPDATE));

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/courses", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createCourse(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			CourseVO cVO = new JSONDeserializer<CourseVO>().use(null, CourseVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			cVO = courseService.saveCourse(cVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+cVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("courses").deepSerialize(cVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

			publisher.publishEvent(new CourseUpdatedEvent(cVO.getId(), EventType.CREATE));

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
	@RequestMapping(value = "/courses/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteCourse(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			courseService.deleteCourse(id);
			publisher.publishEvent(new CourseUpdatedEvent(id, EventType.DELETE));
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




	/* CourseInstances */

    @RequestMapping(value="/cis", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allCourseInstances() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("cis").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(courseService.getAllCourseInstances()), headers, HttpStatus.OK);
		} catch (Exception e) {
			log.debug("Caught a pesky exception in allCourseInstances() "+ e + ", " +e.getCause());
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR"),("ROLE_STAFFDIRECTOR")})
    @RequestMapping(value="/cis/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateCourseInstance(@RequestBody String json, @PathVariable("id") Long id, HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			CourseInstanceVO ciVO = new JSONDeserializer<CourseInstanceVO>().use(null, CourseInstanceVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			log.debug("updateCourseInstance, ciVO "+String.valueOf(ciVO));
			log.debug("updateCourseInstance, grantDistribution "+String.valueOf(ciVO.getGrantDistribution()));
			log.debug("updateCourseInstance, principal "+String.valueOf(request.getUserPrincipal()));
			ciVO.setId(id);

			/* If role is STAFFDIRECTOR, only allow updating course leader */

			if (request.isUserInRole("ROLE_STAFFDIRECTOR")) {
				ciVO = courseService.saveCourseLeader(ciVO);
			} else {
				ciVO = courseService.saveCourseInstance(ciVO);
			}


			log.debug("updateCourseInstance, before serialize, ciVO "+String.valueOf(ciVO));

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("cis").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

//			bpCourseService.updateCourseInstance(id);
			publisher.publishEvent(new CourseInstanceUpdatedEvent(id, EventType.UPDATE));
            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/cis", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createCourseInstance(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			CourseInstanceVO ciVO = new JSONDeserializer<CourseInstanceVO>().use(null, CourseInstanceVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			log.debug("createCourseInstance, before save, ciVO "+String.valueOf(ciVO));
			ciVO = courseService.saveCourseInstance(ciVO);
			log.debug("createCourseInstance, after save, ciVO "+String.valueOf(ciVO));

            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+ciVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("cis").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

//			bpCourseService.createCourseInstance(ciVO.getId());
			publisher.publishEvent(new CourseInstanceUpdatedEvent(ciVO.getId(), EventType.CREATE));

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
			log.error("createCourseInstance got a pesky exception: "+ e + e.getCause());
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_COURSEDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
	@RequestMapping(value = "/cis/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteCourseInstance(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			courseService.deleteCourseInstance(id);
			publisher.publishEvent(new CourseInstanceUpdatedEvent(id, EventType.DELETE));

            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



	@Secured({("ROLE_REGISTRATIONUPDATER")})
	@RequestMapping(value = "/bulk/cibycsv", method = RequestMethod.GET)
    public String viewCSVCIUploadRequest(@RequestParam(value = "year", required = true) Integer year, Model model, HttpServletRequest request) {
		log.debug("viewCSVCIUploadRequest: " + String.valueOf(model));
		try {
			CourseInstancesCSVUploadFB fb = new CourseInstancesCSVUploadFB();
  			fb.setYear(year);
			fb.setIgnoreExistingValues(false);

			model.addAttribute("years",edRepo.getYears());
 			model.addAttribute("formValues",fb);
			log.debug("viewCSVCIUploadRequest: " + String.valueOf(model));

			return "ViewCSVCIUpload";

        } catch (Exception e) {
				log.error("viewCSVCIUploadRequest, pesky exception "+e);
           return "{\"ERROR\":"+e.getMessage()+"\"}";
        }
	}

	@Secured({("ROLE_REGISTRATIONUPDATER")})
	@RequestMapping(value="/bulk/requestUpdateRegsFromCSV", method = RequestMethod.POST, headers = "Accept=application/json")
    public String requestUpdateRegsFromCSV(Model model, HttpServletRequest request, HttpServletResponse response, final CourseInstancesCSVUploadFB formValues) {

		log.debug("FormValues: " + String.valueOf(formValues));
		log.debug("Model: " + String.valueOf(model));
		log.debug("Request: " + String.valueOf(request));

       // validate file
        if (formValues.getCiFile().isEmpty()) {
			log.error("No file received");
            model.addAttribute("message", "Please select a CSV file to upload.");
            model.addAttribute("status", false);
        } else {

// 			log.debug("Year: " + formValues.getYear());
//			log.debug("File: " + formValues.getCiFile().toString());
 			EconomyDocument edoc = edocRepo.findByYear(formValues.getYear());

            // parse CSV file to create a list of `Specimen` objects
            try (Reader reader = new BufferedReader(new InputStreamReader(formValues.getCiFile().getInputStream()))) {

                // create csv bean reader
                CsvToBean<LADOKEntryVO> csvToBean = new CsvToBeanBuilder(reader)
                        .withType(LADOKEntryVO.class)
                        .withSeparator(';')
                        .withIgnoreLeadingWhiteSpace(true)
                        .withSkipLines(10)
                        .build();

                // convert `CsvToBean` object to list of specimens
                List<LADOKEntryVO> cis = csvToBean.parse();

				Map<String, Long> counts = cis.stream().collect(Collectors.groupingBy(c -> c.getCourseCode(), Collectors.counting()));
				log.debug("Occurrences: " + counts);

				for (LADOKEntryVO ci : cis) {
					log.debug(ci.getCourseCode() + ", added ci " + ci.getInstanceCode() + " with " + ci.getRegistered() + " registered students; "+ci.getSize());

//					CourseInstance lci = ciRepo.findByInstanceCodeAndEconomyDoc(ci.getInstanceCode(), edoc);
					CourseInstance lci = ciRepo.findByInstanceCodeAndCourseCodeAndEconomyDoc(ci.getInstanceCode(), ci.getCourseCode(), edoc);
					log.debug("From instanceCode: " + String.valueOf(lci));
					if (lci == null) {
						if ( counts.get(ci.getCourseCode()) > 1 ) {
							ci.setStatus(UpdateStatus.MULTIPLEQUERY);
						} else {
							List<CourseInstance> lcis = ciRepo.findByCourseCodeAndEconomyDoc(ci.getCourseCode(), edoc);
							log.debug("From courseCode " + lcis.size());
							if (lcis.size() == 0) {
								ci.setStatus(UpdateStatus.NOMATCH);
							} else if (lcis.size() > 1) {
								ci.setStatus(UpdateStatus.MULTIPLEMATCHES);
							} else {
								lci = lcis.get(0);
							}
						}
					}
					if (lci != null) {
						if (formValues.isIgnoreExistingValues() || lci.getRegisteredStudents() == null || lci.getRegisteredStudents() == 0) {
							ci.setPreviousValue(lci.getRegisteredStudents());
							lci.setRegisteredStudents(ci.getRegistered());
							lci.setRegistrationValid(true);
							ciRepo.save(lci);
							ci.setStatus(UpdateStatus.UPDATED);
						} else {
							ci.setStatus(UpdateStatus.EXISTINGVALUE);
							ci.setPreviousValue(lci.getRegisteredStudents());
						}
					}
					log.debug(ci.getCourseCode() + ", " + ci.getInstanceCode() + ", " + ci.getRegistered() + ", " + ci.getStatus());
				}

				model.addAttribute("serverTime", LocalDateTime.now());
				model.addAttribute("year", formValues.getYear());
				model.addAttribute("cis", cis);

			} catch (Exception ex) {
				log.error("requestUpdateRegsFromCSV caught a pesky exception: "+ ex);
				model.addAttribute("message", "An error occurred while processing the CSV file.");
				model.addAttribute("status", false);
			}
		}

        return "CIBulkUpdateOverview";
    }


	/* Examiners */

    @RequestMapping(value="/examiners", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allExaminers() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examiners").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).serialize(examinerService.getAllExaminers()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_STAFFDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/examiners/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateExaminer(@RequestBody String json, @PathVariable("id") Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ExaminerVO exVO = new JSONDeserializer<ExaminerVO>().use(null, ExaminerVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
//			log.debug("updateExaminer, exVO "+String.valueOf(exVO));
			exVO.setId(id);
			exVO = examinerService.saveExaminer(exVO);

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examiners").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(exVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_STAFFDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/examiners", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createExaminer(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ExaminerVO exVO = new JSONDeserializer<ExaminerVO>().use(null, ExaminerVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
//			log.debug("createExaminer, exVO "+String.valueOf(exVO));
			exVO = examinerService.saveExaminer(exVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+exVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examiners").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(exVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_STAFFDIRECTOR"),("ROLE_SUBJECTCOORDINATOR")})
	@RequestMapping(value = "/examiners/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteExaminer(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			examinerService.deleteExaminer(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


/*
	@RequestMapping(value="/test", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> test() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {

			courseService.updateBalanceED();

 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("test").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), "lastModifiedDate").deepSerialize("Done"), headers, HttpStatus.OK);
// 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("test").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), "lastModifiedDate").deepSerialize(examinerService.getAvailableByBoard(EduBoard.NUN)), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
 */



	/* ExaminersLists */

    @RequestMapping(value="/examinerslists", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allExaminersLists() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
			List<ExListVO> exLists = examinerService.getAllExaminersLists();
			log.debug("allExaminersLists, examiners lists "+exLists);
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examinerslists").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(exLists), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/examinerslists/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateExaminerList(@RequestBody String json, @PathVariable("id") Long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ExListVO exVO = new JSONDeserializer<ExListVO>().use(null, ExListVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
//			log.debug("updateExaminer, exVO "+String.valueOf(exVO));
			exVO.setId(id);
			exVO = examinerService.updateExaminersDecision(exVO);

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examinerslists").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(exVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/examinerslists", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createExaminerList(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			ExListVO exVO = new JSONDeserializer<ExListVO>().use(null, ExListVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
//			log.debug("createExaminerList, exVO "+String.valueOf(exVO));
			exVO = examinerService.createExaminersDecision(exVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+exVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("examinerslists").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(exVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_SUBJECTCOORDINATOR")})
	@RequestMapping(value = "/examinerslists/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteExaminerList(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			examinerService.deleteExaminersDecision(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_SUBJECTCOORDINATOR")})
    @RequestMapping(value="/courses/checkinactive", method = RequestMethod.GET)
    public ResponseEntity<String> checkInactiveCourses() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
		log.debug("In : checkInactiveCourses()");
        try {
			List<Course> courses = courseRepo.findAll();
			log.debug("Courses: " + courses.size());
			for (Course course : courses) {
				if (!course.isInactive()) {
					Document doc = Jsoup.connect("https://www.uu.se/utbildning/utbildningar/selma/kursplan/?kKod="+course.getCode()).get();
					if (doc != null) {
//						Elements syllabus = doc.select("ul.syllabusFacts");
						Elements syllabus = doc.select("div.education");
						String theText = syllabus.text();
						log.debug("Kollar kursen "+ course.getCode());
						if (theText != null && theText.contains(INACTIVE_STATEMENT)) {
							log.debug("Inactive: "+ course.getCode());
							course.setInactive(true);
							courseRepo.save(course);
						}
					}
				}
			}
			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("courses").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(courses), headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	/* CourseGrants */
	/* Removed in v. 45 */
}
