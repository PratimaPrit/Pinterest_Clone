package com.pinterest.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePinRequest {

    @NotNull(message = "Please provide a valid board ID")
    private Long boardId;

    @NotBlank(message = "Please provide a valid title")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private String imageUrl;
    private String videoUrl;
    private String sourceUrl;
    private String altText;
    private String attribution;
    private Boolean isDraft;
    private Boolean isPrivate;
    private List<String> keywords;
}
