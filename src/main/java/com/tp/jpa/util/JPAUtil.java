package com.tp.jpa.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    // nombre exacto que esta en persistence.xml
    private static final String PERSISTENCE_UNIT_NAME = "FoodStorePU";

    // instancia unica creada al cargar la clase — thread-safe por diseño de Java
    private static final EntityManagerFactory factory =
            Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);

    // constructor privado - nadie puede instanciar esta clase
    private JPAUtil() {}

    // metodo que todos los repositorios van a llamar
    public static EntityManagerFactory getEntityManagerFactory() {
        return factory;
    }

    // metodo para cerrar los recursos de forma ordenada al finalizar el programa
    public static void shutdown() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }

}
