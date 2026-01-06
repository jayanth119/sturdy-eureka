package com.practise.Practise.repository;

import com.practise.Practise.models.Email;

public interface EmailRepo {

    String sendEmail(Email  email);

    String sendEmailWithAttachment( Email  email );
}
