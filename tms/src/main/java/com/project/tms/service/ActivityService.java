package com.project.tms.service;

import com.project.tms.request.TaskRequest;

import java.util.HashMap;

public interface ActivityService {
    HashMap<String, Object> getAllTasks();
    HashMap<String, Object> getAllTasks(int page, int size);
    HashMap<String, Object> getTaskById(Long id) throws Exception;
    HashMap<String, Object> saveTask(TaskRequest taskRequest);
    HashMap<String, Object> updateTask(TaskRequest taskRequest);
    HashMap<String, Object> deleteTask(TaskRequest taskRequest);
}
