package se.uu.ebc.luntan.service.bp;


import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

import se.uu.ebc.rec.CourseInstanceRec;
import se.uu.ebc.rec.CourseInstanceRecBuilder;
import se.uu.ebc.rec.CourseRec;
import se.uu.ebc.rec.CourseRecBuilder;
//import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.enums.Department;
import se.uu.ebc.enums.EventType;
import se.uu.ebc.util.HmacUtils;

import se.uu.ebc.luntan.repo.CourseInstanceRepo;
import se.uu.ebc.luntan.entity.CourseInstance;
import se.uu.ebc.luntan.repo.CourseRepo;
import se.uu.ebc.luntan.entity.Course;

import se.uu.ebc.luntan.event.CourseInstanceUpdatedEvent;
import se.uu.ebc.luntan.event.CourseUpdatedEvent;
import se.uu.ebc.luntan.mapping.CourseInstanceBPMapper;
import se.uu.ebc.luntan.mapping.CourseBPMapper;

import org.springframework.web.client.RestClient;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;

@Service
@Slf4j
public class BPCourseService {

    private final RestClient signedRestClient;
	private final CourseInstanceRepo ciRepo;
	private final CourseRepo courseRepo;

    public BPCourseService(RestClient signedRestClient, CourseInstanceRepo ciRepo, CourseRepo courseRepo) {
        this.signedRestClient = signedRestClient;
        this.ciRepo = ciRepo;
        this.courseRepo= courseRepo;
    }

    private final String ciWebhookUrl = "/cis/webhook-endpoint";
	private final String courseWebhookUrl = "/courses/webhook-endpoint";


 	/* CourseInstances */

	@Async
	@EventListener
	public void sendCiToBP (CourseInstanceUpdatedEvent event) {
		log.debug("sendCiToBP event = {}, id = {}",event.eventType(), event.ciId());
		prepareCir (event.eventType(), event.ciId());	
	}

	private void prepareCir (EventType eventType, Long id){
		
		switch (eventType) {
			case EventType.CREATE, EventType.UPDATE : 
				CourseInstance ci = ciRepo.findForBP(id).orElseThrow();
				sendCirToBP (CourseInstanceBPMapper.INSTANCE.toCiRec(ci,eventType));
				break;
			case EventType.DELETE : sendCirToBP(
				CourseInstanceRecBuilder.builder()
					.eventType(eventType)
					.ciId(id)
					.build());	
				break;
		}		
	}

	private void sendCirToBP (CourseInstanceRec cir) {
 		log.debug("cir = {}",cir);

        try {
            signedRestClient.post()
                .uri(ciWebhookUrl)
                .body(cir)
				.contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
            log.info("Webhook sent successfully for event: {}" + cir.eventType());
        } catch (Exception e) {
            log.debug("Failed to send webhook for event: {}. Error: {}", cir.eventType(),e.getMessage());
        }
	
	}


	/* Courses */
	
	@Async
	@EventListener
	public void sendCourseToBP (CourseUpdatedEvent event) {
		log.debug("sendCourseToBP event = {}, id = {}",event.eventType(), event.cId());
		prepareCR (event.eventType(), event.cId());	
	}

	private void prepareCR (EventType eventType, Long id){
		
		switch (eventType) {
			case EventType.CREATE, EventType.UPDATE : 
				Course course = courseRepo.findById(id).orElseThrow();
				sendCRToBP (CourseBPMapper.INSTANCE.toCourseRec(course,eventType));
				break;
			case EventType.DELETE : sendCRToBP(
				CourseRecBuilder.builder()
					.eventType(eventType)
					.id(id)
					.build());	
				break;
		}		
	}

	private void sendCRToBP (CourseRec cr) {
 		log.debug("cr = {}",cr);

        try {
            signedRestClient.post()
                .uri(courseWebhookUrl)
                .body(cr)
				.contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
            log.info("Webhook sent successfully for event: {}" + cr.eventType());
        } catch (Exception e) {
            log.debug("Failed to send webhook for event: {}. Error: {}", cr.eventType(),e.getMessage());
        }
	
	}

}
