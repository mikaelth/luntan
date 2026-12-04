package se.uu.ebc.luntan.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.beans.factory.annotation.Autowired;

import se.uu.ebc.enums.Department;
import se.uu.ebc.enums.CIDesignation;
import se.uu.ebc.luntan.enums.*;
import se.uu.ebc.luntan.repo.EconomyDocumentRepo;

//

import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequestMapping(value = "/rest")
@CrossOrigin(origins = "http://localhost:1841", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class AuxItemsController {


	@Autowired
	EconomyDocumentRepo econDocRepo;

	@RequestMapping("/userroletypes")
    public List<Map<String, UserRoleType>> userRoleTypes() {
    	List<Map<String, UserRoleType>> theList = new ArrayList<Map<String, UserRoleType>>();
    	for (UserRoleType s : UserRoleType.values()) {
			java.util.Map<String,UserRoleType> vMap = new java.util.HashMap<String, UserRoleType>();
			vMap.put("label", s);
    		theList.add(vMap);
    	}
    	return theList;
    }
	@RequestMapping("/departments")
    public List<Map<String, Department>> departments() {
    	List<Map<String, Department>> theList = new ArrayList<Map<String, Department>>();
    	for (Department s : Department.values()) {
			java.util.Map<String,Department> vMap = new java.util.HashMap<String, Department>();
			vMap.put("label", s);
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/grantkinds")
    public List<Map<String, String>> grantKinds() {
    	List<Map<String, String>> theList = new ArrayList<Map<String, String>>();
    	for (EDGKind s : EDGKind.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/coursegroups")
    public List<Map<String, String>> courseGroup() {
    	List<Map<String, String>> theList = new ArrayList<Map<String, String>>();
    	for (CourseGroup s : CourseGroup.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
//			vMap.put("label", s.toString());
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/cidesignations")
    public List<Map<String, String>> ciDesignation() {
    	List<Map<String, String>> theList = new ArrayList<Map<String, String>>();
    	for (CIDesignation s : CIDesignation.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/eduboards")
    public List<Map<String, String>> eduBoard() {
    	List<Map<String, String>> theList = new ArrayList<Map<String, String>>();
    	for (EduBoard s : EduBoard.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/coursetypes")
    public List<Map<String, String>> courseType() {
    	List<Map<String, String>>  theList = new ArrayList<Map<String, String>>();
    	for (CourseType s : CourseType.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/ictkinds")
    public List<Map<String, String>> IndCourseTeacherKind() {
    	List<Map<String, String>>  theList = new ArrayList<Map<String, String>>();
    	for (IndCourseTeacherKind s : IndCourseTeacherKind.values()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("id", s.name());
			vMap.put("displayname", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

	@RequestMapping("/years")
    public List<Map<String, String>> usedYears() {
    	List<Map<String, String>>  theList = new ArrayList<Map<String, String>>();
    	for (Integer s : econDocRepo.getYears()) {
			java.util.Map<String,String> vMap = new java.util.HashMap<String, String>();
			vMap.put("label", s.toString());
    		theList.add(vMap);
    	}
    	return theList;
    }

}
