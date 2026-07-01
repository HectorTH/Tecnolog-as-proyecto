/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.parkingservice.controllers;

import fei.parkingservice.dtos.MovementEntryRequest;
import fei.parkingservice.models.ParkingSpace;
import fei.parkingservice.services.ParkingService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;

/**
 *
 * @author trila
 */
@Path("/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController() {
        this.parkingService = new ParkingService();
    }

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    public Response test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "ParkingService funcionando");
        return Response.ok(response).build();
    }

    @GET
    @Path("/spaces")
    @Produces(MediaType.APPLICATION_JSON)
    public Response findAllSpaces() {
        try {
            List<ParkingSpace> spaces = parkingService.findAllSpaces();
            return Response.ok(spaces).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al consultar espacios de estacionamiento.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }

    @POST
    @Path("/movements/entry")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerEntry(MovementEntryRequest request) {
        try {
            String message = parkingService.registerEntry(request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", message);
            response.put("idMovimiento", request.getIdMovimiento());
            response.put("idVehiculo", request.getIdVehiculo());
            response.put("idEspacio", request.getIdEspacio());

            return Response.status(Response.Status.CREATED).entity(response).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al registrar entrada.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }
    
    @PUT
    @Path("/movements/{idMovimiento}/exit")
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerExit(@PathParam("idMovimiento") Integer idMovimiento) {
        try {
            String message = parkingService.registerExit(idMovimiento);

            Map<String, Object> response = new HashMap<>();
            response.put("message", message);
            response.put("idMovimiento", idMovimiento);

            return Response.ok(response).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al registrar salida.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }
}
