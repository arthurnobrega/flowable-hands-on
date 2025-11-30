package br.com.novatics.flowable.handson.service;

import br.com.novatics.flowable.handson.dto.ProcessInstanceResponse;
import br.com.novatics.flowable.handson.dto.ProcessInstanceStatus;
import br.com.novatics.flowable.handson.dto.StartProcessRequest;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HandsonService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;

    public HandsonService(RuntimeService runtimeService, TaskService taskService, HistoryService historyService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.historyService = historyService;
    }

    public ProcessInstanceResponse startProcess(StartProcessRequest request) {
        // Validate qaContributor is provided when needsReview is true
        if (request.needsReview() && (request.qaContributor() == null || request.qaContributor().isBlank())) {
            throw new IllegalArgumentException("qaContributor is required when needsReview is true");
        }
        
        // Prepare process variables
        Map<String, Object> variables = new HashMap<>();
        variables.put("needsReview", request.needsReview());
        variables.put("contributor", request.contributor());
        if (request.qaContributor() != null && !request.qaContributor().isBlank()) {
            variables.put("qaContributor", request.qaContributor());
        }
        
        // Start the process with variables and return the process instance data
        var processInstance = runtimeService.startProcessInstanceByKey("contributorReviewProcess", variables);
        return buildProcessInstanceResponse(processInstance, ProcessInstanceStatus.RUNNING);
    }

    public List<ProcessInstanceResponse> getProcessInstances() {
        // Get all active process instances for the contributorReviewProcess
        var processInstances = runtimeService.createProcessInstanceQuery()
            .processDefinitionKey("contributorReviewProcess")
            .list();
        
        return processInstances.stream()
            .map(pi -> buildProcessInstanceResponse(pi, ProcessInstanceStatus.RUNNING))
            .toList();
    }

    public ProcessInstanceResponse completeContributorAnnotation(String processInstanceId, String answer) {
        // Find the contributor annotation task for this process instance
        List<Task> tasks = taskService.createTaskQuery()
            .processInstanceId(processInstanceId)
            .taskDefinitionKey("contributorAnnotationTask")
            .list();
        
        if (tasks.isEmpty()) {
            throw new IllegalArgumentException(
                "No contributor annotation task found for process instance: " + processInstanceId
            );
        }

        // Set the answer variable before completing the task
        Map<String, Object> variables = new HashMap<>();
        variables.put("answer", answer);
        
        Task task = tasks.get(0);
        taskService.complete(task.getId(), variables);
        
        // Get the updated process instance dynamically
        return getProcessInstanceResponseById(processInstanceId);
    }

    public ProcessInstanceResponse completeQaReview(String processInstanceId, boolean approved) {
        // Find the QA review task for this process instance
        List<Task> tasks = taskService.createTaskQuery()
            .processInstanceId(processInstanceId)
            .taskDefinitionKey("qaContributorReviewTask")
            .list();
        
        if (tasks.isEmpty()) {
            throw new IllegalArgumentException(
                "No QA review task found for process instance: " + processInstanceId
            );
        }
        
        Task task = tasks.get(0);
        
        // Set the approved variable before completing the task
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        
        taskService.complete(task.getId(), variables);
        
        // Get the updated process instance dynamically
        return getProcessInstanceResponseById(processInstanceId);
    }

    private ProcessInstanceResponse getProcessInstanceResponseById(String processInstanceId) {
        // Check runtime first
        var processInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        
        if (processInstance != null) {
            return buildProcessInstanceResponse(processInstance, ProcessInstanceStatus.RUNNING);
        }
        
        // Check history if not in runtime
        var historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
            .processInstanceId(processInstanceId)
            .singleResult();
        
        if (historicProcessInstance == null) {
            throw new IllegalArgumentException("Process instance not found: " + processInstanceId);
        }
        
        return buildProcessInstanceResponseFromHistory(historicProcessInstance);
    }

    private ProcessInstanceResponse buildProcessInstanceResponse(ProcessInstance processInstance, ProcessInstanceStatus status) {
        // Get current activity ID from active executions waiting at activities
        String activityId = null;
        List<Execution> activeExecutions = runtimeService.createExecutionQuery()
            .processInstanceId(processInstance.getId())
            .list();
        // Find the execution that's actually waiting at an activity (not the root process instance)
        for (Execution execution : activeExecutions) {
            String execActivityId = execution.getActivityId();
            if (execActivityId != null) {
                activityId = execActivityId;
                break;
            }
        }
        
        // Get process instance variables
        Map<String, Object> variables = runtimeService.getVariables(processInstance.getId());
        
        return new ProcessInstanceResponse(
            processInstance.getId(),
            status,
            activityId,
            variables
        );
    }

    private ProcessInstanceResponse buildProcessInstanceResponseFromHistory(HistoricProcessInstance historicProcessInstance) {
        // For finished processes, activityId is null and we get variables from history
        Map<String, Object> variables = new HashMap<>();
        historyService.createHistoricVariableInstanceQuery()
            .processInstanceId(historicProcessInstance.getId())
            .list()
            .forEach(var -> variables.put(var.getVariableName(), var.getValue()));
        
        return new ProcessInstanceResponse(
            historicProcessInstance.getId(),
            ProcessInstanceStatus.FINISHED,
            null, // No activity ID for finished processes
            variables
        );
    }

}

