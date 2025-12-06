package org.lab.service;

import org.lab.mapping.BugReportToBugReportReadDtoMapper;
import org.lab.model.BugReport;
import org.lab.repository.BugReportRepository;
import org.lab.base.service.BaseService;
import org.springframework.stereotype.Service;

@Service
public class BugReportService extends BaseService<BugReport> {

    private final BugReportToBugReportReadDtoMapper mapper;

    protected BugReportService(BugReportRepository repository, BugReportToBugReportReadDtoMapper mapper) {
        super(repository);
        this.mapper = mapper;
    }
}
