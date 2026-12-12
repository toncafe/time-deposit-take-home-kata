package org.ikigaidigital.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.ParameterIn;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.ikigaidigital.api.dto.TimeDepositResponse;
import org.ikigaidigital.application.port.in.ApplyBalanceUpdates;
import org.ikigaidigital.application.port.in.GetTimeDeposits;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Path("/api/v1/time-deposits")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "time-deposits", description = "Time deposit balances and interest updates")
public class TimeDepositResource {
    private final GetTimeDeposits getTimeDeposits;
    private final ApplyBalanceUpdates applyBalanceUpdates;

    @Inject
    public TimeDepositResource(GetTimeDeposits getTimeDeposits, ApplyBalanceUpdates applyBalanceUpdates) {
        this.getTimeDeposits = getTimeDeposits;
        this.applyBalanceUpdates = applyBalanceUpdates;
    }

    @GET
    @Operation(summary = "Retrieve all time deposits")
    @APIResponse(responseCode = "200", description = "All time deposits",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = TimeDepositResponse.class)))
    public List<TimeDepositResponse> list() {
        return getTimeDeposits.all().stream().map(TimeDepositResponse::from).toList();
    }

    @POST
    @Path("/balance-updates")
    @Operation(summary = "Apply interest for an as-of date, defaulting to today in UTC")
    @APIResponse(responseCode = "200", description = "Updated time deposits",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = TimeDepositResponse.class)))
    public List<TimeDepositResponse> updateBalances(
            @Parameter(name = "date", in = ParameterIn.QUERY, required = false,
                    description = "As-of date in ISO-8601 (yyyy-MM-dd); defaults to today in UTC",
                    schema = @Schema(type = SchemaType.STRING, format = "date"))
            @QueryParam("date") String date) {
        return applyBalanceUpdates.apply(parseDate(date)).stream()
                .map(TimeDepositResponse::from)
                .toList();
    }

    private static Optional<LocalDate> parseDate(String date) {
        if (date == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(date));
        } catch (DateTimeParseException e) {
            throw new BadRequestException("Invalid date: " + date);
        }
    }
}
