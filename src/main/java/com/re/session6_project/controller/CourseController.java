package com.re.session6_project.controller;

import com.re.session6_project.model.dto.ApiDataResponse;
import com.re.session6_project.model.dto.CourseRequestDTO;
import com.re.session6_project.model.dto.CourseResponseDTO;
import com.re.session6_project.service.CourseService;
import com.re.session6_project.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final FileStorageService fileStorageService;

    // Lấy danh sách khóa học
    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<CourseResponseDTO>>> getCourses(Pageable pageable) {
        Page<CourseResponseDTO> courses = courseService.getAllCourses(pageable);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true, "Lấy danh sách khóa học thành công!", courses, HttpStatus.OK
        ));
    }

    // Lấy chi tiết khóa học theo ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(course -> ResponseEntity.ok(new ApiDataResponse<>(
                        true,
                        "Tìm thấy khóa học " + id,
                        course, HttpStatus.OK
                )))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiDataResponse<>(
                        false,
                        "Không tìm thấy khóa học " + id,
                        null, HttpStatus.NOT_FOUND
                )));
    }

    //Thêm mới khóa học
    @PostMapping
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> insertCourse(@Valid @RequestBody CourseRequestDTO requestDTO) {
        CourseResponseDTO created = courseService.createCourse(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiDataResponse<>(
                true, "Thêm mới khóa học thành công!", created, HttpStatus.CREATED
        ));
    }

    //Cập nhật toàn bộ khóa học
    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> updateCourse(
            @PathVariable Long id, @Valid @RequestBody CourseRequestDTO requestDTO) {
        try {
            CourseResponseDTO updated = courseService.updateCourse(id, requestDTO);
            return ResponseEntity.ok(new ApiDataResponse<>(
                    true, "Cập nhật khóa học " + id + " thành công!", updated, HttpStatus.OK
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiDataResponse<>(
                    false, "Không tìm thấy khóa học " + id, null, HttpStatus.NOT_FOUND
            ));
        }
    }

    // Cập nhật một phần khóa học
    @PatchMapping("/{id}")
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> updatePartialCourse(
            @PathVariable Long id, @RequestBody CourseRequestDTO requestDTO) {
        try {
            CourseResponseDTO updated = courseService.patchCourse(id, requestDTO);
            return ResponseEntity.ok(new ApiDataResponse<>(
                    true, "Cập nhật một phần khóa học " + id + " thành công!", updated, HttpStatus.OK
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiDataResponse<>(
                    false, "Không tìm thấy khóa học " + id, null, HttpStatus.NOT_FOUND
            ));
        }
    }

    // Xóa khóa học
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Object>> deleteCourse(@PathVariable Long id) {
        return courseService.getRawCourseById(id).map(course -> {
            try {
                if (course.getImageUrl() != null) {
                    fileStorageService.deleteFile(course.getImageUrl());
                }
            } catch (IOException ignored) {}
            courseService.deleteCourse(id);
            return ResponseEntity.ok(new ApiDataResponse<>(
                    true, "Xóa khóa học " + id + " thành công!", null, HttpStatus.OK
            ));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiDataResponse<>(
                false, "Không tìm thấy khóa học " + id, null, HttpStatus.NOT_FOUND
        )));
    }

    @PostMapping("/{id}/upload")
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> uploadImage(
            @PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return courseService.getRawCourseById(id).map(course -> {
            try {
                if (course.getImageUrl() != null) {
                    fileStorageService.deleteFile(course.getImageUrl());
                }

                String fileName = fileStorageService.storeFile(file);
                course.setImageUrl(fileName);
                CourseResponseDTO updated = courseService.saveRawCourse(course);

                return ResponseEntity.ok(new ApiDataResponse<>(
                        true, "Upload ảnh cho khóa học " + id + " thành công!", updated, HttpStatus.OK
                ));
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiDataResponse<CourseResponseDTO>(
                        false, "Upload ảnh thất bại!", null, HttpStatus.BAD_REQUEST
                ));
            }
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiDataResponse<>(
                false, "Không tìm thấy khóa học " + id, null, HttpStatus.NOT_FOUND
        )));
    }

    @DeleteMapping("/{id}/image")
    public ResponseEntity<ApiDataResponse<CourseResponseDTO>> deleteImage(@PathVariable Long id) {
        return courseService.getRawCourseById(id).map(course -> {
            try {
                if (course.getImageUrl() != null) {
                    fileStorageService.deleteFile(course.getImageUrl());
                }

                course.setImageUrl(null);
                CourseResponseDTO updated = courseService.saveRawCourse(course);

                return ResponseEntity.ok(new ApiDataResponse<>(
                        true, "Xóa ảnh khóa học " + id + " thành công!", updated, HttpStatus.OK
                ));
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiDataResponse<CourseResponseDTO>(
                        false, "Xóa ảnh thất bại!", null, HttpStatus.BAD_REQUEST
                ));
            }
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiDataResponse<>(
                false, "Không tìm thấy khóa học " + id, null, HttpStatus.NOT_FOUND
        )));
    }
}