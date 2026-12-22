package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfileReplaceRequest(
    @NotBlank String name,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank String summary,
    @NotEmpty List<@NotBlank String> tags
) {}