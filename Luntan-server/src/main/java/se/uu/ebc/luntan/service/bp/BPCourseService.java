package se.uu.ebc.luntan.service.bp;


import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

import se.uu.ebc.rec.CourseInstanceRec;
import se.uu.ebc.rec.CourseInstanceRecBuilder;
//import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.enums.Department;
import se.uu.ebc.enums.EventType;
import se.uu.ebc.util.HmacUtils;

import se.uu.ebc.luntan.repo.CourseInstanceRepo;
import se.uu.ebc.luntan.entity.CourseInstance;

import org.springframework.web.client.RestClient;



@Service
@Slf4j
public class BPCourseService {

    private final RestClient signedRestClient;
	private final CourseInstanceRepo ciRepo;
	
    public BPCourseService(RestClient signedRestClient, CourseInstanceRepo ciRepo) {
        this.signedRestClient = signedRestClient;
        this.ciRepo = ciRepo;
    }

    private final String consumerWebhookUrl = "/cis/webhook-endpoint";


 	/* CourseInstances */

	public void createCourseInstance(Long id) {
		sendToBP(EventType.CREATE, id);
	}

	public void updateCourseInstance(Long id) {
		sendToBP(EventType.UPDATE, id);
	}

	private void sendToBP (EventType eventType, Long id){
	
    	String timestamp = String.valueOf(Instant.now().getEpochSecond());
		CourseInstance ci = ciRepo.findById(id).orElseThrow();

		CourseInstanceRec cir = CourseInstanceRecBuilder.builder()
			.eventType(eventType)
			.year(ci.getEconomyDoc().getYear())
			.courseId(ci.getCourse().getId())
			.courseLeader(ci.getCourseLeader())
			.extraDesignation(ci.getExtraDesignation())
			.instanceCode(ci.getInstanceCode())
			.note(ci.getNote())
			.grantDistribution(ci.getGrantDistribution())
			.build();
		
        try {
            signedRestClient.post()
                .uri(consumerWebhookUrl)
                .body(cir)
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Webhook-Timestamp", timestamp)
                .retrieve()
                .toBodilessEntity();
            log.info("Webhook sent successfully for event: {}" + cir.eventType());
        } catch (Exception e) {
            log.debug("Failed to send webhook for event: {}. Error: {}", cir.eventType(),e.getMessage());
        }
	}
}
