package com.admitflow.dto.response;

import com.admitflow.entity.Course;
import com.admitflow.entity.EntityStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for institution-scoped course records.
 */
public record CourseResponse(
        UUID id,
        UUID institutionId,
        String courseName,
        String courseCode,
        String description,
        EntityStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getInstitution().getId(),
                course.getCourseName(),
                course.getCourseCode(),
                course.getDescription(),
                course.getStatus(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}
