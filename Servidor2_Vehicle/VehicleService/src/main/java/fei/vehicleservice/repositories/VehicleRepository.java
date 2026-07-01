/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.vehicleservice.repositories;

import fei.vehicleservice.config.MyBatisUtil;
import fei.vehicleservice.dtos.VehicleRequest;
import fei.vehicleservice.models.VehicleFullInfo;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.session.SqlSession;

/**
 *
 * @author trila
 */
public class VehicleRepository {

    public List<VehicleFullInfo> findByUser(Integer idUsuario) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectList("VehicleMapper.findByUser", idUsuario);
        }
    }

    public int countByPlate(String placa) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("VehicleMapper.countByPlate", placa);
        }
    }

    public int countByUser(Integer idUsuario) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("VehicleMapper.countByUser", idUsuario);
        }
    }

    public int countById(Integer idVehiculo) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("VehicleMapper.countById", idVehiculo);
        }
    }

    public int countByPlateDifferentVehicle(VehicleRequest request) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("VehicleMapper.countByPlateDifferentVehicle", request);
        }
    }

    public int countVehicleByUser(Integer idUsuario, Integer idVehiculo) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("idUsuario", idUsuario);
            params.put("idVehiculo", idVehiculo);

            return session.selectOne("VehicleMapper.countVehicleByUser", params);
        }
    }

    public int insertVehicle(VehicleRequest request) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            int rows = session.insert("VehicleMapper.insertVehicle", request);
            session.commit();
            return rows;
        }
    }

    public int updateVehicle(VehicleRequest request) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            int rows = session.update("VehicleMapper.updateVehicle", request);
            session.commit();
            return rows;
        }
    }

    public int updateVehicleStatus(Integer idUsuario, Integer idVehiculo, Boolean estatus) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("idUsuario", idUsuario);
            params.put("idVehiculo", idVehiculo);
            params.put("estatus", estatus);

            int rows = session.update("VehicleMapper.updateVehicleStatus", params);
            session.commit();

            return rows;
        }
    }
}
