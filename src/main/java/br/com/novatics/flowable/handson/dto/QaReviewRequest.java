package br.com.novatics.flowable.handson.dto;

import jakarta.validation.constraints.NotNull;

public record QaReviewRequest(
    @NotNull
    Boolean approved
) {}

