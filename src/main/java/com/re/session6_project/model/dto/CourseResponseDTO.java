package com.re.session6_project.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String imageUrl;
}
