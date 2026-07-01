/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.parkingservice.services;

import fei.parkingservice.dtos.MovementEntryRequest;
import fei.parkingservice.models.ParkingSpace;
import fei.parkingservice.repositories.ParkingRepository;
import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author trila
 */
public class ParkingService {

    private final ParkingRepository parkingRepository;

    public ParkingService() {
        this.parkingRepository = new ParkingRepository();
    }

    public List<ParkingSpace> findAllSpaces() {
        return parkingRepository.findAllSpaces();
    }

    public String registerEntry(MovementEntryRequest request) {
        validateEntryRequest(request);

        int availableSpace = parkingRepository.countAvailableSpace(request.getIdEspacio());

        if (availableSpace <= 0) {
            throw new IllegalArgumentException("El espacio no existe, está ocupado o no está activo.");
        }

        int rows = parkingRepository.registerEntry(request);

        if (rows <= 0) {
            throw new RuntimeException("No se pudo registrar la entrada del vehículo.");
        }

        return "Entrada registrada correctamente.";
    }

    private void validateEntryRequest(MovementEntryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos de entrada son obligatorios.");
        }

        if (request.getIdVehiculo() == null || request.getIdVehiculo() <= 0) {
            throw new IllegalArgumentException("El idVehiculo es obligatorio.");
        }

        if (request.getIdEspacio() == null || request.getIdEspacio() <= 0) {
            throw new IllegalArgumentException("El idEspacio es obligatorio.");
        }

        if (request.getTarifaHora() == null || request.getTarifaHora().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tarifa por hora debe ser mayor a cero.");
        }
    }
    
    public String registerExit(Integer idMovimiento) {
        if (idMovimiento == null || idMovimiento <= 0) {
            throw new IllegalArgumentException("El idMovimiento es obligatorio.");
        }

        int rows = parkingRepository.registerExit(idMovimiento);

        if (rows <= 0) {
            throw new IllegalArgumentException("No existe el movimiento, ya fue cerrado o no se pudo registrar la salida.");
        }

        return "Salida registrada correctamente.";
    }
}
