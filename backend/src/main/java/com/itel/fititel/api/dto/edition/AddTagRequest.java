package com.itel.fititel.api.dto.edition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddTagRequest(
        @NotBlank @Size(max = 50) String tag
) {
}
