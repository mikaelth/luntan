package se.uu.ebc.luntan.service.bp;


import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

import se.uu.ebc.rec.CourseInstanceRec;
import se.uu.ebc.rec.CourseInstanceRecBuilder;
import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.enums.Department;
import se.uu.ebc.enums.EventType;
import se.uu.ebc.util.HmacUtils;

import org.springframework.web.client.RestClient;



@Service
@Slf4j
public class BPCourseService {

    @Value("${webhook.internal.secret}")
    private String sharedSecret;

    private final RestClient restClient = RestClient.create();
    private final String consumerWebhookUrl = "http://localhost:8081/rest/cis/webhook-endpoint";


 	/* CourseInstances */


	public void updateCourseInstance(CourseInstanceVO ciVO) {

    	String timestamp = String.valueOf(Instant.now().getEpochSecond());

		log.debug("The scret {} used at {}",sharedSecret,timestamp);
		
		CourseInstanceRec ci = CourseInstanceRecBuilder.builder()
			.eventType(EventType.UPDATE)
			.year(ciVO.getCiDesignation().substring(0,4))
			.ciDesignation(ciVO.getCiDesignation())
			.courseId(ciVO.getCourseId())
			.courseLeader(ciVO.getCourseLeader())
			.extraDesignation(ciVO.getExtraDesignation())
			.instanceCode(ciVO.getInstanceCode())
			.note(ciVO.getNote())
			.grantDistribution(ciVO.getGrantDistribution())
			.build();

    	String signature = HmacUtils.computeHmacSha256(timestamp + "." + ci, sharedSecret);

        try {
            restClient.post()
                .uri(consumerWebhookUrl)
                .body(ci)
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Webhook-Timestamp", timestamp)
				.header("X-Webhook-Signature", signature)
                .retrieve()
                .toBodilessEntity();
            log.info("Webhook sent successfully for event: {}" + ci.eventType());
        } catch (Exception e) {
            log.debug("Failed to send webhook for event: {}. Error: {}", ci.eventType(),e.getMessage());
        }
	}
}
