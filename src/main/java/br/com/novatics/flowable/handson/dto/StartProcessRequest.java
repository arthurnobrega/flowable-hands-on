package br.com.novatics.flowable.handson.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record StartProcessRequest(
    @NotNull
    Boolean needsReview,
    
    @NotNull
    @Email
    String contributor,
    
    @Email
    String qaContributor
) {}

