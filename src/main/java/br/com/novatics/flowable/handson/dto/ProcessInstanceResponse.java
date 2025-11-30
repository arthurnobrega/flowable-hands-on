package br.com.novatics.flowable.handson.dto;

import java.util.Map;

public record ProcessInstanceResponse(
    String id,
    ProcessInstanceStatus status,
    String activityId,
    Map<String, Object> variables
) {}

