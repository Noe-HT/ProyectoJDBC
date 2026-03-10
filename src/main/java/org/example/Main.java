package org.example;

import connection.DbConnectionFactory;
import dao.LibroDao;
import model.Libro;

import java.util.List;


public class Main {
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/proyectoJDBC";
        String user = "postgres";
        String password = "postgres";

        LibroDao dao = new LibroDao(new DbConnectionFactory(url, user, password));

        System.out.println("=== SEARCH BY TITULO ===");

        // Se prueba la búsqueda de libros cuyo título contenga el texto indicado.
        List<Libro> encontrados = dao.searchByTitulo("harry");

        // Se muestran por consola todos los libros encontrados.
        encontrados.forEach(System.out::println);
    }
}