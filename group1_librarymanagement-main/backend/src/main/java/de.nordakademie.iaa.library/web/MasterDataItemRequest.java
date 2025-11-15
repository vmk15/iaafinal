package de.nordakademie.iaa.library.web;

import jakarta.validation.constraints.NotBlank;

public record MasterDataItemRequest(@NotBlank String name) {
}
