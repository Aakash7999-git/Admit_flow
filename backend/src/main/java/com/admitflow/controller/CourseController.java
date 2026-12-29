    package com.admitflow.controller;

    import com.admitflow.dto.request.CourseRequest;
    import com.admitflow.dto.response.ApiResponse;
    import com.admitflow.dto.response.CourseResponse;
    import com.admitflow.dto.response.PageResponse;
    import com.admitflow.service.CourseService;
    import jakarta.validation.Valid;
    import org.springframework.data.domain.Pageable;
    import org.springframework.data.web.PageableDefault;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.DeleteMapping;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PatchMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.PutMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import java.util.UUID;

    @RestController
    @RequestMapping("/api/courses")
    public class CourseController {

        private final CourseService courseService;

        public CourseController(CourseService courseService) {
            this.courseService = courseService;
        }

        @PostMapping
        public ResponseEntity<ApiResponse<CourseResponse>> create(@Valid @RequestBody CourseRequest request) {
            CourseResponse created = courseService.createCourse(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Course created successfully", created));
        }

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<CourseResponse>> getById(@PathVariable UUID id) {
            return ResponseEntity.ok(ApiResponse.success("Course retrieved", courseService.getCourseById(id)));
        }

        @GetMapping
        public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> list(
                @PageableDefault(size = 20) Pageable pageable) {
            return ResponseEntity.ok(ApiResponse.success("Courses retrieved", courseService.listCourses(pageable)));
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<CourseResponse>> update(
                @PathVariable UUID id,
                @Valid @RequestBody CourseRequest request) {
            return ResponseEntity.ok(ApiResponse.success("Course updated successfully",
                    courseService.updateCourse(id, request)));
        }

        @PatchMapping("/{id}/deactivate")
        public ResponseEntity<ApiResponse<CourseResponse>> deactivate(@PathVariable UUID id) {
            return ResponseEntity.ok(ApiResponse.success("Course deactivated successfully",
                    courseService.deactivateCourse(id)));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(ApiResponse.success("Course deleted successfully"));
        }
    }
