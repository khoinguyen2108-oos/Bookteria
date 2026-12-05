package com.devon.chat.service;

import com.devon.chat.client.EmailClient;
import com.devon.chat.dto.request.EmailRequest;
import com.devon.chat.dto.request.SendEmailRequest;
import com.devon.chat.dto.request.Sender;
import com.devon.chat.dto.response.EmailResponse;
import com.devon.chat.exception.AppException;
import com.devon.chat.exception.ErrorCode;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class EmailServiceImpl implements EmailService {

    EmailClient emailClient;

    String apiKey = System.getenv("BREVO_API_KEY");


    @Override
    public EmailResponse sendEmail(SendEmailRequest sendEmailRequest) {
        EmailRequest emailRequest = EmailRequest.builder()
                .sender(Sender.builder()
                        .email("manhnguyenf9@gmail.com")
                        .name("Devon Nguyen").build())
                .to(sendEmailRequest.getTo())
                .subject(sendEmailRequest.getSubject())
                .htmlContent(sendEmailRequest.getHtmlContent())
                .build();
        try{
            return emailClient.sendEmail(apiKey, emailRequest);
        }catch (FeignException e){
            throw new AppException(ErrorCode.CANNOT_SEND_EMAIL);
        }
    }
}
