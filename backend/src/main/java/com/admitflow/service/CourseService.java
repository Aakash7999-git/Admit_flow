package com.admitflow.service;

import com.admitflow.dto.request.CourseRequest;
import com.admitflow.dto.response.CourseResponse;
import com.admitflow.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CourseService {

    CourseResponse createCourse(CourseRequest request);

    CourseResponse getCourseById(UUID id);

    PageResponse<CourseResponse> listCourses(Pageable pageable);

    CourseResponse updateCourse(UUID id, CourseRequest request);

    CourseResponse deactivateCourse(UUID id);

    void deleteCourse(UUID id);
}
