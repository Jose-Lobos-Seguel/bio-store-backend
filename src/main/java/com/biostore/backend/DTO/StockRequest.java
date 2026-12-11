package com.biostore.backend.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockRequest {

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 0, message = "La candidad no puede ser menor a cero")
    private Integer cantidad;
}
