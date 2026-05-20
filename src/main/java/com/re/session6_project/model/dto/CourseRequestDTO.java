package com.re.session6_project.model.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseRequestDTO {
    @NotBlank(message = "Tên không được để trống")
    private String name;
    private String description;
    @Positive(message = "Số tiền phải lớn hơn 0")
    private Double price;
}
