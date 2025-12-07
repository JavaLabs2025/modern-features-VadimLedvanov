package org.lab.repository;

import org.lab.model.BugReport;
import org.lab.base.repository.BaseRepository;
import org.lab.model.LabUser;

import java.util.List;
import java.util.UUID;

public interface BugReportRepository extends BaseRepository<BugReport> {
    List<BugReport> findByAssignee(LabUser user);
    List<BugReport> findByProjectId(UUID projectId);
}
