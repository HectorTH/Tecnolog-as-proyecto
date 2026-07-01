package fei.vehicleservice.controllers;

import fei.vehicleservice.dtos.VehicleRequest;
import fei.vehicleservice.dtos.VehicleStatusRequest;
import fei.vehicleservice.models.VehicleFullInfo;
import fei.vehicleservice.services.VehicleService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.ws.rs.PUT;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author trila
 */


@Path("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController() {
        this.vehicleService = new VehicleService();
    }

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    public Response test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "VehicleService funcionando");
        return Response.ok(response).build();
    }

    @GET
    @Path("/user/{idUsuario}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response findByUser(@PathParam("idUsuario") Integer idUsuario) {
        try {
            List<VehicleFullInfo> vehicles = vehicleService.findByUser(idUsuario);
            return Response.ok(vehicles).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al consultar vehículos.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerVehicle(VehicleRequest request) {
        try {
            String message = vehicleService.registerVehicle(request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", message);
            response.put("idVehiculo", request.getIdVehiculo());
            response.put("claveVehiculo", request.getClaveVehiculo());

            return Response.status(Response.Status.CREATED).entity(response).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al registrar vehículo.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }

    @PUT
    @Path("/{idVehiculo}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateVehicle(@PathParam("idVehiculo") Integer idVehiculo, VehicleRequest request) {
        try {
            String message = vehicleService.updateVehicle(idVehiculo, request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", message);
            response.put("idVehiculo", idVehiculo);

            return Response.ok(response).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al actualizar vehículo.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }

    @PUT
    @Path("/{idVehiculo}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateVehicleStatus(@PathParam("idVehiculo") Integer idVehiculo, VehicleStatusRequest request) {
        try {
            if (request == null) {
                throw new IllegalArgumentException("Los datos del estatus son obligatorios.");
            }

            String message = vehicleService.updateVehicleStatus(
                    idVehiculo,
                    request.getIdUsuario(),
                    request.getEstatus()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", message);
            response.put("idVehiculo", idVehiculo);
            response.put("estatus", request.getEstatus());

            return Response.ok(response).build();

        } catch (IllegalArgumentException ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        } catch (Exception ex) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al actualizar estatus del vehículo.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(response).build();
        }
    }
}