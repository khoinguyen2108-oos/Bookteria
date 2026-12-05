package com.devon.chat.service;

import com.devon.chat.dto.request.SendEmailRequest;
import com.devon.chat.dto.response.EmailResponse;

public interface EmailService {

    EmailResponse sendEmail(SendEmailRequest sendEmailRequest);
}
