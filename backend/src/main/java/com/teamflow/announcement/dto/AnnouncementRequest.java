
package com.teamflow.announcement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AnnouncementRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 200)
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 3000)
        String description,

        LocalDate expiryDate,

        Long departmentId

) {
}
