package com.exam.userservice.entity;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class User extends UserDetail {

    @NotNull(message = "id is required")
    private Long id;

}