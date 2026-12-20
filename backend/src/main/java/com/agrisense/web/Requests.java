package com.agrisense.web;
import jakarta.validation.constraints.*;
import java.time.*;
public final class Requests {
    public record FarmInput(@NotNull Long farmerId,@NotBlank @Size(max=120) String name,@NotBlank @Size(max=120) String location){}
    public record PlotInput(@NotNull Long farmId,@NotBlank @Size(max=120) String name,@NotBlank @Size(max=120) String location,
        @NotNull @DecimalMin(value="0",inclusive=false) @DecimalMax("10000") Double areaHectares,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,@NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @NotBlank @Size(max=80) String soilType,@NotBlank @Pattern(regexp="DRIP|SPRINKLER|FLOOD") String irrigationMethod,
        @NotNull Long cropId,@NotBlank @Pattern(regexp="INITIAL|DEVELOPMENT|MID|LATE") String stage,@NotNull @PastOrPresent LocalDate plantedOn){}
    public record CycleInput(@NotNull Long cropId,@NotBlank @Pattern(regexp="INITIAL|DEVELOPMENT|MID|LATE") String stage,@NotNull @PastOrPresent LocalDate plantedOn){}
    public record ProfileInput(@NotNull @DecimalMin("0") @DecimalMax("100") Double lowerMoisture,@NotNull @DecimalMin("0") @DecimalMax("100") Double upperMoisture){}
    public record ReadingInput(@NotNull @DecimalMin("0") @DecimalMax("100") Double moisture,@NotNull @DecimalMin("-30") @DecimalMax("80") Double temperature,@NotNull @DecimalMin("0") @DecimalMax("14") Double ph,
        @NotBlank @Pattern(regexp="SIMULATED|USER_ENTERED") String source,@PastOrPresent Instant observedAt){}
    public record EventInput(@NotNull @DecimalMin(value="0",inclusive=false) @DecimalMax("1000000000") Double volumeLitres,@NotNull @Size(max=500) String notes,@PastOrPresent Instant occurredAt){}
    public record FarmerInput(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=180) String email,@NotBlank @Size(max=120) String location){}
    public record OrganisationInput(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=120) String location,@NotBlank @Size(max=120) String coordinatorName,@NotBlank @Email @Size(max=180) String coordinatorEmail){}
    public record CropInput(@NotBlank @Size(max=80) String name){}
    public record KcInput(@NotNull Long cropId,@NotBlank @Pattern(regexp="INITIAL|DEVELOPMENT|MID|LATE") String stage,@NotNull @DecimalMin(value="0",inclusive=false) @DecimalMax("2") Double coefficient,@NotBlank @Size(max=300) String source){}
    public record UserInput(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=180) String email){}
    public record QuestionInput(@NotBlank @Size(max=1200) String question){}
}
