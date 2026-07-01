/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.parkingservice.repositories;

import fei.parkingservice.config.MyBatisUtil;
import fei.parkingservice.dtos.MovementEntryRequest;
import fei.parkingservice.models.ParkingSpace;
import java.util.List;
import org.apache.ibatis.session.SqlSession;

/**
 *
 * @author trila
 */
public class ParkingRepository {

    public List<ParkingSpace> findAllSpaces() {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectList("ParkingMapper.findAllSpaces");
        }
    }

    public int countAvailableSpace(Integer idEspacio) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("ParkingMapper.countAvailableSpace", idEspacio);
        }
    }

    public int registerEntry(MovementEntryRequest request) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            int rowsMovement = session.insert("ParkingMapper.insertEntryMovement", request);
            int rowsSpace = session.update("ParkingMapper.occupySpace", request.getIdEspacio());

            session.commit();

            if (rowsMovement > 0 && rowsSpace > 0) {
                return 1;
            }

            return 0;
        }
    }
    
    public int registerExit(Integer idMovimiento) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {

            Integer idEspacio = session.selectOne("ParkingMapper.findSpaceIdByOpenMovement", idMovimiento);

            if (idEspacio == null) {
                return 0;
            }

            int rowsMovement = session.update("ParkingMapper.registerExit", idMovimiento);
            int rowsSpace = session.update("ParkingMapper.releaseSpace", idEspacio);

            session.commit();

            if (rowsMovement > 0 && rowsSpace > 0) {
                return 1;
            }

            return 0;
        }
    }
}
