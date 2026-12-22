package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfilePatchRequest(
    @Pattern(regexp = "(?s).*\\S.*") String name,
    @Email @Size(min = 1, max = 254) String email,
    @Pattern(regexp = "(?s).*\\S.*") String summary,
    @Size(min = 1) List<@NotBlank String> tags
) {}