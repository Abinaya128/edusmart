package com.edusmart.service;

import com.edusmart.dtos.responsedto.ReportResponseDto;
import java.util.List;

public interface ReportingService {
    ReportResponseDto generateReport(Long studentId, Long courseId);
    List<ReportResponseDto> adminAnalytics();
    List<ReportResponseDto> instructorPerformance(Long courseId, Long userId);
    List<ReportResponseDto> studentProgress(Long userId);
}
