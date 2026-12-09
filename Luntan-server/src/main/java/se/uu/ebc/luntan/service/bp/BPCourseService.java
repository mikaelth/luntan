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

	public void createCourseInstance(Long id) {
		sendCiToBP(EventType.CREATE, id);
	}

	public void updateCourseInstance(Long id) {
		sendCiToBP(EventType.UPDATE, id);
	}

	@Async
	@EventListener
	public void sendCiToBP (CourseInstanceUpdatedEvent event) {
		sendCiToBP (event.eventType(), event.ciId());
	}
	private void sendCiToBP (EventType eventType, Long id){

		CourseInstance ci = ciRepo.findForBP(id).orElseThrow();

		CourseInstanceRec cir = CourseInstanceBPMapper.INSTANCE.toCiRec(ci,eventType);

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
