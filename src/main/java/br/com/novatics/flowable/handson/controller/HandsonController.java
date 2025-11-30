package br.com.novatics.flowable.handson.controller;

import br.com.novatics.flowable.handson.dto.ContributorAnswerRequest;
import br.com.novatics.flowable.handson.dto.ProcessInstanceResponse;
import br.com.novatics.flowable.handson.dto.QaReviewRequest;
import br.com.novatics.flowable.handson.dto.StartProcessRequest;
import br.com.novatics.flowable.handson.service.HandsonService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/handson")
public class HandsonController {

    private final HandsonService handsonService;

    public HandsonController(HandsonService handsonService) {
        this.handsonService = handsonService;
    }

    @PostMapping("/processes")
    public ProcessInstanceResponse startProcess(@Valid @RequestBody StartProcessRequest request) {
        return handsonService.startProcess(request);
    }
    
    @GetMapping("/processes")
    public List<ProcessInstanceResponse> getProcessInstances() {
        return handsonService.getProcessInstances();
    }
    
    @PostMapping("/processes/{processInstanceId}/answer")
    public ProcessInstanceResponse completeContributorAnnotation(@PathVariable String processInstanceId, @Valid @RequestBody ContributorAnswerRequest request) {
        return handsonService.completeContributorAnnotation(processInstanceId, request.answer());
    }
    
    @PostMapping("/processes/{processInstanceId}/review")
    public ProcessInstanceResponse completeQaReview(@PathVariable String processInstanceId, @Valid @RequestBody QaReviewRequest request) {
        return handsonService.completeQaReview(processInstanceId, request.approved());
    }
}

