package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemPatchRequest(
    @Pattern(regexp = "(?s).*\\S.*") String name,
    @Pattern(regexp = "(?s).*\\S.*") String description,
    @Size(min = 1) List<@NotBlank String> tags,
    @Positive Long ownerId
) {}