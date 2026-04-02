package com.zorvyn.project.service;

import com.zorvyn.project.dto.response.DashboardResponse;

import java.time.LocalDate;

public interface DashboardService {
    DashboardResponse getSummary(LocalDate dateFrom, LocalDate dateTo);
}
