package se.uu.ebc.luntan.service.bp;


import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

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
import se.uu.ebc.luntan.event.CourseInstanceUpdatedEvent;
import se.uu.ebc.luntan.mapping.CourseInstanceBPMapper;

import org.springframework.web.client.RestClient;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;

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

	@Async
	@EventListener
	public void sendCiToBP (CourseInstanceUpdatedEvent event) {
		log.debug("event = {}, id = {}",event.eventType(), event.ciId());
		prepareCir (event.eventType(), event.ciId());	
	}

	private void prepareCir (EventType eventType, Long id){

//		CourseInstanceRec cir;
		
		switch (eventType) {
			case EventType.CREATE, EventType.UPDATE : 
				CourseInstance ci = ciRepo.findForBP(id).orElseThrow();
				sendCirToBP (CourseInstanceBPMapper.INSTANCE.toCiRec(ci,eventType));
				break;
			case EventType.DELETE : sendCirToBP(
				CourseInstanceRecBuilder.builder()
					.eventType(eventType)
					.courseId(id)
					.build());	
				break;
		}		
	}

	private void sendCirToBP (CourseInstanceRec cir) {
 		log.debug("cir = {}",cir);

        try {
            signedRestClient.post()
                .uri(consumerWebhookUrl)
                .body(cir)
				.contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
            log.info("Webhook sent successfully for event: {}" + cir.eventType());
        } catch (Exception e) {
            log.debug("Failed to send webhook for event: {}. Error: {}", cir.eventType(),e.getMessage());
        }
	
	}
}
