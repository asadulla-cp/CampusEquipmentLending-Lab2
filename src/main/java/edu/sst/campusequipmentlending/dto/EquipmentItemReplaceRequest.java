package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemReplaceRequest(
    @NotBlank String name,
    @NotBlank String description,
    @NotEmpty List<@NotBlank String> tags,
    @NotNull @Positive Long ownerId
) {}