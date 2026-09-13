package com.levon.personaltaskmanager.repository;

import com.levon.personaltaskmanager.entity.Task;
import com.levon.personaltaskmanager.enums.TaskPriority;
import com.levon.personaltaskmanager.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
}
