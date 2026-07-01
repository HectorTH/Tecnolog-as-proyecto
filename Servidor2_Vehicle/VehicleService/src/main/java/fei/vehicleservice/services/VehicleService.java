/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.vehicleservice.services;

import fei.vehicleservice.models.VehicleFullInfo;
import fei.vehicleservice.repositories.VehicleRepository;
import java.util.List;
import fei.vehicleservice.dtos.VehicleRequest;

/**
 *
 * @author trila
 */
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService() {
        this.vehicleRepository = new VehicleRepository();
    }

    public List<VehicleFullInfo> findByUser(Integer idUsuario) {
        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException("El idUsuario es obligatorio y debe ser mayor a cero.");
        }

        return vehicleRepository.findByUser(idUsuario);
    }

    public String registerVehicle(VehicleRequest request) {
        validateVehicleRequest(request);

        request.setPlaca(request.getPlaca().trim().toUpperCase());
        request.setColor(request.getColor().trim());

        if (request.getDescripcion() != null) {
            request.setDescripcion(request.getDescripcion().trim());
        }

        int repeatedPlates = vehicleRepository.countByPlate(request.getPlaca());

        if (repeatedPlates > 0) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con esa placa.");
        }

        int totalVehicles = vehicleRepository.countByUser(request.getIdUsuario());

        if (totalVehicles >= 4) {
            throw new IllegalArgumentException("El usuario ya tiene 4 vehículos activos registrados.");
        }

        request.setClaveVehiculo(generateVehicleKey());

        int rows = vehicleRepository.insertVehicle(request);

        if (rows <= 0) {
            throw new RuntimeException("No se pudo registrar el vehículo.");
        }

        return "Vehículo registrado correctamente.";
    }

    public String updateVehicle(Integer idVehiculo, VehicleRequest request) {
        if (idVehiculo == null || idVehiculo <= 0) {
            throw new IllegalArgumentException("El idVehiculo es obligatorio.");
        }

        validateVehicleRequest(request);

        request.setIdVehiculo(idVehiculo);
        request.setPlaca(request.getPlaca().trim().toUpperCase());
        request.setColor(request.getColor().trim());

        if (request.getDescripcion() != null) {
            request.setDescripcion(request.getDescripcion().trim());
        }

        int exists = vehicleRepository.countById(idVehiculo);

        if (exists <= 0) {
            throw new IllegalArgumentException("No existe el vehículo que se desea actualizar.");
        }

        int repeatedPlates = vehicleRepository.countByPlateDifferentVehicle(request);

        if (repeatedPlates > 0) {
            throw new IllegalArgumentException("Ya existe otro vehículo registrado con esa placa.");
        }

        int rows = vehicleRepository.updateVehicle(request);

        if (rows <= 0) {
            throw new RuntimeException("No se pudo actualizar el vehículo.");
        }

        return "Vehículo actualizado correctamente.";
    }

    public String updateVehicleStatus(Integer idVehiculo, Integer idUsuario, Boolean estatus) {
        if (idVehiculo == null || idVehiculo <= 0) {
            throw new IllegalArgumentException("El idVehiculo es obligatorio.");
        }

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException("El idUsuario es obligatorio.");
        }

        if (estatus == null) {
            throw new IllegalArgumentException("El estatus es obligatorio.");
        }

        int exists = vehicleRepository.countVehicleByUser(idUsuario, idVehiculo);

        if (exists <= 0) {
            throw new IllegalArgumentException("El vehículo no existe o no pertenece al usuario indicado.");
        }

        int rows = vehicleRepository.updateVehicleStatus(idUsuario, idVehiculo, estatus);

        if (rows <= 0) {
            throw new RuntimeException("No se pudo actualizar el estatus del vehículo.");
        }

        return "Estatus del vehículo actualizado correctamente.";
    }

    private void validateVehicleRequest(VehicleRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos del vehículo son obligatorios.");
        }

        if (request.getIdUsuario() == null || request.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("El idUsuario es obligatorio.");
        }

        if (request.getIdModelo() == null || request.getIdModelo() <= 0) {
            throw new IllegalArgumentException("El idModelo es obligatorio.");
        }

        if (request.getPlaca() == null || request.getPlaca().trim().isEmpty()) {
            throw new IllegalArgumentException("La placa es obligatoria.");
        }

        if (request.getPlaca().trim().length() > 7) {
            throw new IllegalArgumentException("La placa no debe exceder 7 caracteres.");
        }

        if (request.getColor() == null || request.getColor().trim().isEmpty()) {
            throw new IllegalArgumentException("El color es obligatorio.");
        }

        if (request.getColor().trim().length() > 20) {
            throw new IllegalArgumentException("El color no debe exceder 20 caracteres.");
        }

        if (request.getAnio() == null || request.getAnio() < 1900) {
            throw new IllegalArgumentException("El año del vehículo no es válido.");
        }

        if (request.getDescripcion() != null && request.getDescripcion().length() > 255) {
            throw new IllegalArgumentException("La descripción no debe exceder 255 caracteres.");
        }
    }

    private String generateVehicleKey() {
        long number = System.currentTimeMillis() % 1000000;
        return String.format("VEH%06d", number);
    }
}
