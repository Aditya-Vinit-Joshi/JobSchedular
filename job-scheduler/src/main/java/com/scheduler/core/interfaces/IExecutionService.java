package com.scheduler.core.interfaces;

import com.scheduler.core.domain.ExecutionLog;
import com.scheduler.core.domain.Job;

public interface IExecutionService {
    ExecutionLog execute(Job job, String decryptCommand);
}
