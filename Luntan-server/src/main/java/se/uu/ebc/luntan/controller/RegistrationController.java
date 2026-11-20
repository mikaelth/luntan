package se.uu.ebc.luntan.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import java.util.Map;
import java.util.HashMap;

import java.security.Principal;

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
import java.util.Comparator;

import jakarta.servlet.http.HttpServletRequest;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

//

import se.uu.ebc.luntan.service.CourseService;
import se.uu.ebc.luntan.service.ProgrammeService;
import se.uu.ebc.luntan.service.ExaminersService;
import se.uu.ebc.luntan.service.RegistrationService;
import se.uu.ebc.luntan.controller.view.BillingExcelDoc;
import se.uu.ebc.luntan.entity.Course;
import se.uu.ebc.luntan.entity.Programme;
import se.uu.ebc.luntan.entity.CourseInstance;
import se.uu.ebc.luntan.entity.EconomyDocument;
import se.uu.ebc.luntan.entity.IndividualCourseCreditBasis;
import se.uu.ebc.luntan.entity.IndividualCourseTeacher;
import se.uu.ebc.luntan.repo.CourseRepo;
import se.uu.ebc.luntan.repo.ProgrammeRepo;
import se.uu.ebc.luntan.repo.ExaminerRepo;
import se.uu.ebc.luntan.repo.EconomyDocumentRepo;
import se.uu.ebc.luntan.repo.IndividualCourseCreditBasisRepo;
import se.uu.ebc.luntan.util.DateNullTransformer;
import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.luntan.vo.CourseVO;
import se.uu.ebc.luntan.vo.ProgrammeVO;
import se.uu.ebc.luntan.vo.ExaminerVO;
import se.uu.ebc.luntan.vo.ExListVO;
import se.uu.ebc.luntan.vo.IndCCBasisVO;
import se.uu.ebc.luntan.vo.CourseInstancesCSVUploadFB;
import se.uu.ebc.luntan.vo.LADOKEntryVO;
import se.uu.ebc.luntan.vo.IndRegVO;
import se.uu.ebc.luntan.vo.IndCourseTeacherVO;
import se.uu.ebc.luntan.enums.UpdateStatus;

import se.uu.ebc.luntan.enums.EduBoard;

import lombok.extern.slf4j.Slf4j;

import se.uu.ebc.luntan.repo.CourseInstanceRepo;
import se.uu.ebc.luntan.repo.EconomyDocumentRepo;
import se.uu.ebc.luntan.repo.IndividualCourseTeacherRepo;

@Slf4j
@Controller
@RequestMapping(value = "/")
@CrossOrigin(origins = "http://localhost:1841", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class RegistrationController {


	private final String INACTIVE_STATEMENT = "Kursen är avvecklad";

	@Autowired
	CourseService courseService;

	@Autowired
	RegistrationService regService;

/*
	@Autowired
	ExaminersService examinerService;

	@Autowired
	CourseRepo courseRepo;

	@Autowired
	ProgrammeRepo progRepo;
 */

	@Autowired
	CourseInstanceRepo ciRepo;

	@Autowired
	IndividualCourseCreditBasisRepo bdocRepo;

	@Autowired
	IndividualCourseTeacherRepo teacherRepo;

	@Autowired
	EconomyDocumentRepo edocRepo;



	/* Individual course registrations */
    @RequestMapping(value="rest/icrs", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allRegistrations() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icrs").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(regService.getAllRegistrations()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/icrs/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateRegistration(@RequestBody String json, @PathVariable("id") Long id, HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndRegVO ciVO = new JSONDeserializer<IndRegVO>().use(null, IndRegVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			log.debug("updateRegistration, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));
			log.debug("updateRegistration, principal "+ReflectionToStringBuilder.toString(request.getUserPrincipal(), ToStringStyle.MULTI_LINE_STYLE));
			ciVO.setId(id);

			ciVO = regService.saveRegistration(ciVO);

			log.debug("updateRegistration, before serialize, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icrs").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/icrs", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createRegistration(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndRegVO ciVO = new JSONDeserializer<IndRegVO>().use(null, IndRegVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			ciVO = regService.saveRegistration(ciVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+ciVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icrs").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
	@RequestMapping(value = "rest/icrs/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteRegistration(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			regService.deleteRegistration(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

	/* Individual course teachers, i.e., coordinators, supervisors and readers */

    @RequestMapping(value="rest/icts", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allICTeachers() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icts").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(regService.getAllICTeachers()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/icts/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateICTeacher(@RequestBody String json, @PathVariable("id") Long id, HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndCourseTeacherVO ciVO = new JSONDeserializer<IndCourseTeacherVO>().use(null, IndCourseTeacherVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			log.debug("updateICTeacher, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));
			log.debug("updateICTeacher, principal "+ReflectionToStringBuilder.toString(request.getUserPrincipal(), ToStringStyle.MULTI_LINE_STYLE));
			ciVO.setId(id);

			ciVO = regService.saveICTeacher(ciVO);

			log.debug("updateICTeacher, before serialize, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icts").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/icts", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createICTeacher(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndCourseTeacherVO ciVO = new JSONDeserializer<IndCourseTeacherVO>().use(null, IndCourseTeacherVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			ciVO = regService.saveICTeacher(ciVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+ciVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("icts").deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
	@RequestMapping(value = "rest/icts/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteICTeacher(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			log.debug("deleteICTeacher with id " + id);
			regService.deleteICTeacher(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	/* Individual course credit bases */

    @RequestMapping(value="rest/iccbs", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<String> allICCBasis() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json; charset=utf-8");
        try {
 			return new ResponseEntity<String>(new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("iccbs").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(regService.getAllICCBasis()), headers, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/iccbs/{id}", method = RequestMethod.PUT, headers = "Accept=application/json")
    public ResponseEntity<String> updateICCBasis(@RequestBody String json, @PathVariable("id") Long id, HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndCCBasisVO ciVO = new JSONDeserializer<IndCCBasisVO>().use(null, IndCCBasisVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			log.debug("updateICCBasis, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));
			log.debug("updateICCBasis, principal "+ReflectionToStringBuilder.toString(request.getUserPrincipal(), ToStringStyle.MULTI_LINE_STYLE));
			ciVO.setId(id);

			ciVO = regService.saveICCBasis(ciVO);

			log.debug("updateICCBasis, before serialize, ciVO "+ReflectionToStringBuilder.toString(ciVO, ToStringStyle.MULTI_LINE_STYLE));

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("iccbs").transform(new LocalDateTimeTransformer("yyyy-MM-dd"), LocalDateTime.class).deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
    @RequestMapping(value="rest/iccbs", method = RequestMethod.POST, headers = "Accept=application/json")
    public ResponseEntity<String> createICCBasis(@RequestBody String json, UriComponentsBuilder uriBuilder) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			IndCCBasisVO ciVO = new JSONDeserializer<IndCCBasisVO>().use(null, IndCCBasisVO.class).use(LocalDateTime.class, new DateNullTransformer("yyyy-MM-dd") ).deserialize(json);
			ciVO = regService.saveICCBasis(ciVO);
            RequestMapping a = (RequestMapping) getClass().getAnnotation(RequestMapping.class);
            headers.add("Location",uriBuilder.path(a.value()[0]+"/"+ciVO.getId().toString()).build().toUriString());

 			String restResponse = new JSONSerializer().prettyPrint(true).exclude("*.class").rootName("iccbs").deepSerialize(ciVO);
			restResponse = new StringBuilder(restResponse).insert(1, "success: true,").toString();

            return new ResponseEntity<String>(restResponse, headers, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@Secured({("ROLE_REGISTRATIONHANDLER")})
	@RequestMapping(value = "rest/iccbs/{id}", method = RequestMethod.DELETE, headers = "Accept=application/json")
	public ResponseEntity<String> deleteICCBasis(@PathVariable("id") Long id) {
		HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        try {
			regService.deleteICCBasis(id);
            return new ResponseEntity<String>("{success: true, id : " +id.toString() + "}", headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>("{\"ERROR\":"+e.getMessage()+"\"}", headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


	@RequestMapping("view/ictds")
    public String viewICTsBasis(@RequestParam(value = "year", required = true) Integer year, Model model, Principal principal, HttpServletRequest request) {
		try {

			EconomyDocument edoc = edocRepo.findByYear(year);

			List<IndividualCourseTeacher> teachers = teacherRepo.findTeachersByYear(year).stream()
				.sorted(Comparator.comparing(IndividualCourseTeacher::getDeptAndName))
				.collect(Collectors.toList());

			log.debug("Teachers: " + teachers);

			model.addAttribute("serverTime", LocalDateTime.now());
			model.addAttribute("edoc", edoc);
			model.addAttribute("teachers", teachers);

			return "DepartmentIndividualCourseTeachers";
		} catch (Exception e) {
			log.error("viewICTsBasis, caught a pesky exception "+ e);
			return "{\"ERROR\":"+e.getMessage()+"\"}";
		}
	}

	@RequestMapping("view/registrations")
    public String viewECreditBasis(@RequestParam(value = "billingdoc", required = true) Long docId, Model model, Principal principal, HttpServletRequest request) {
		log.debug("viewDeaprtmentYearlyCred, model "+ReflectionToStringBuilder.toString(model, ToStringStyle.MULTI_LINE_STYLE));

		try {


			IndividualCourseCreditBasis bdoc = bdocRepo.findById(docId).get();

			log.debug("viewDeaprtmentYearlyCred, bdoc "+ReflectionToStringBuilder.toString(bdoc, ToStringStyle.MULTI_LINE_STYLE));

/*
			List<Examiner> examiners = new ArrayList<Examiner>();
			Map<String, Staff> staffMap = staffService.getDesignatedExaminers();


			if (el instanceof ExaminersDecision) {
				examiners = exRepo.findByDecision(el);
				model.addAttribute("decisionDate", ((ExaminersDecision)el).getDecisionDate());
			} else {
				for (EduBoard board : EduBoard.values()) {
					examiners.addAll(exRepo.findAvailableByBoard(board));
					model.addAttribute("decisionDate", LocalDateTime.now());
				}
			}

         	List<DeptExaminer> deptExaminers = examiners.stream()
				.map(examiner -> {
					DeptExaminer dex = new DeptExaminer(); // Convert examiner to DeptExaminer
					dex.setExaminer(examiner);
					dex.setStaff(staffMap.get(examiner.getExaminer()));
					return dex;
				})
				.collect(Collectors.toList());

         	deptExaminers.sort(Comparator.comparing(DeptExaminer::getDepartment).thenComparing(DeptExaminer::getName));

 */

			model.addAttribute("serverTime", LocalDateTime.now());
			model.addAttribute("bdoc", bdoc);

    		return "BillingView";
        } catch (Exception e) {
			log.error("viewECreditBasis, caught a pesky exception "+ e);
			return "{\"ERROR\":"+e.getMessage()+"\"}";
		}
	}

    @RequestMapping("excel/registrations")
    public ModelAndView viewECreditBasisExcel(@RequestParam(value = "billingdoc", required = true) Long docId, Principal principal, HttpServletRequest request, HttpServletResponse response) {
        Map<String, Object> model = new HashMap<String, Object>();

        //Sheet Name
		IndividualCourseCreditBasis bdoc = bdocRepo.findById(docId).get();

        model.put("bdoc", bdoc);
        model.put("sheetname", "Betalningsunderlag-" + bdoc.getCreationDate());

        //Headers List
        List<String> headers = new ArrayList<String>();
        headers.add("Registreringsdatum");
        headers.add("Startdatum");
        headers.add("Kurs");
        headers.add("Student");
        headers.add("Koordinator");
        headers.add("Ersättning till");
        headers.add("Namn");
        headers.add("Enhet att betala till");
        headers.add("Andel av total");
        headers.add("Belopp att betala");
        headers.add("Kommentar");
/*
        for (Department dept : edoc.getAccountedDeptsSorted()) {
        	headers.add(dept.toString());
        }
        for (Department dept : edoc.getAccountedDeptsSorted()) {
        	headers.add(dept.toString());
        }
 */


        model.put("headers", headers);

        response.setContentType( "application/ms-excel" );
        response.setHeader( "Content-disposition", "attachment; filename=" + "Betalningsunderlag-" + bdoc.getCreationDate() + ".xls" );
        return new ModelAndView(new BillingExcelDoc(), model);
    }


}
