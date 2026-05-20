package com.re.session6_project.service;

import com.re.session6_project.model.dto.CourseRequestDTO;
import com.re.session6_project.model.dto.CourseResponseDTO;
import com.re.session6_project.model.entity.Course;
import com.re.session6_project.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    private CourseResponseDTO mapToResponse(Course course) {
        CourseResponseDTO dto = new CourseResponseDTO();
        dto.setId(course.getId());
        dto.setName(course.getName());
        dto.setDescription(course.getDescription());
        dto.setPrice(course.getPrice());
        dto.setImageUrl(course.getImageUrl());
        return dto;
    }

    public Page<CourseResponseDTO> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Optional<CourseResponseDTO> getCourseById(Long id) {
        return courseRepository.findById(id).map(this::mapToResponse);
    }

    public CourseResponseDTO createCourse(CourseRequestDTO requestDTO) {
        Course course = new Course();
        course.setName(requestDTO.getName());
        course.setDescription(requestDTO.getDescription());
        course.setPrice(requestDTO.getPrice());

        Course savedCourse = courseRepository.save(course);
        return mapToResponse(savedCourse);
    }

    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO requestDTO) {
        return courseRepository.findById(id).map(course -> {
            course.setName(requestDTO.getName());
            course.setDescription(requestDTO.getDescription());
            course.setPrice(requestDTO.getPrice());
            return mapToResponse(courseRepository.save(course));
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));
    }

    public Optional<Course> getRawCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public CourseResponseDTO patchCourse(Long id, CourseRequestDTO patchDTO) {
        return courseRepository.findById(id).map(course -> {
            if (patchDTO.getName() != null) {
                course.setName(patchDTO.getName());
            }
            if (patchDTO.getDescription() != null) {
                course.setDescription(patchDTO.getDescription());
            }
            if (patchDTO.getPrice() != null) {
                course.setPrice(patchDTO.getPrice());
            }

            Course savedCourse = courseRepository.save(course);
            return mapToResponse(savedCourse);
        }).orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học " + id));
    }
    public CourseResponseDTO saveRawCourse(Course course) {
        return mapToResponse(courseRepository.save(course));
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}