/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fei.parkingservice.config;

import java.io.Reader;
import java.util.Properties;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

/**
 *
 * @author trila
 */
public class MyBatisUtil {

    private static SqlSessionFactory sqlSessionFactory;

    private MyBatisUtil() {
    }

    public static SqlSessionFactory getSqlSessionFactory() {
        if (sqlSessionFactory == null) {
            try {
                Reader reader = Resources.getResourceAsReader("mybatis/mybatis-config.xml");

                Properties properties = new Properties();
                properties.setProperty("db.host", getEnv("DB_HOST", "localhost"));
                properties.setProperty("db.port", getEnv("DB_PORT", "3307"));
                properties.setProperty("db.name", getEnv("DB_NAME", "sicaeEstacionamiento"));
                properties.setProperty("db.user", getEnv("DB_USER", "root"));
                properties.setProperty("db.password", getEnv("DB_PASSWORD", "root"));

                sqlSessionFactory = new SqlSessionFactoryBuilder().build(reader, properties);

            } catch (Exception ex) {
                throw new RuntimeException("Error al inicializar MyBatis: " + ex.getMessage(), ex);
            }
        }

        return sqlSessionFactory;
    }

    private static String getEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null && !value.isBlank() ? value : defaultValue;
    }
}
