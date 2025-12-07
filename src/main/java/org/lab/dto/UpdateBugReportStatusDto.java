package org.lab.dto;

import org.lab.enums.BugStatus;

public record UpdateBugReportStatusDto(BugStatus status) {
}
