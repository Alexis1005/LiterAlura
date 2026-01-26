package com.example.literalura.view;

import com.example.literalura.model.*;
import com.example.literalura.repository.IAutorRepository;
import com.example.literalura.repository.ILibroRepository;
import com.example.literalura.service.APIConsumer;
import com.example.literalura.service.DataConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Menu {

    private static final String URL_BASE = "https://gutendex.com";
    private static final String URL_BASE_TITULO = URL_BASE + "/books/?search=";
    private Scanner scanner = new Scanner(System.in);
    private APIConsumer consumer = new APIConsumer();
    private DataConverter converter = new DataConverter();
    private ILibroRepository libroRepository;
    private IAutorRepository autorRepository;
    private String json;

    public Menu(ILibroRepository libroRepository, IAutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    private String menu = """
            ----------- MENÚ -----------\n
            1) Buscar libro por título
            2) Ver libros registrados
            3) Ver autores registrados
            4) Ver autores vivos en un intervalo de años
            5) Ver libros por idioma
            
            
            0) Finalizar el programa
            """;


    private void menu() {
        var opcion = -1;
        while (opcion != 0) {
            System.out.println(menu);
            opcion = scanner.nextInt();
            scanner.nextLine();
            switch (opcion) {
                case 1:
                    buscaLibroPorTitulo();
                    break;
                case 2:
                    listarLibrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivosDentroDeAnios();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Gracias por usar LiterAlura");
                    break;
                default:
                    System.out.println("Ingrese un número de la lista");
                    break;
            }
        }
    }

    public void run() {
        menu();
    }

    //OPCIÓN 1
    private void buscaLibroPorTitulo() {
        System.out.println("Escriba el nombre del título del libro: ");
        var titulo = scanner.nextLine().toLowerCase();
        var urlTitulo = URL_BASE_TITULO + titulo.replace(" ", "%20");

        json = consumer.consumoAPI(urlTitulo);

        if (json == null || json.isEmpty() || json.isBlank()) {
            System.out.println("La API no devolvió datos.");
            return;
        }

        LibroDTO libroDTO = obtenerDatoLibro(titulo);
        if (libroDTO == null) {
            System.out.println("No se encontro el libro con ese titulo!");
            return;
        }

        System.out.println("\n---- Libro encontrado de la API ----");
        System.out.println(libroDTO);

        //ver si el libro no existe en la bdd
        Optional<Libro> libroExistente = libroRepository.findByTituloContainsIgnoreCase(libroDTO.titulo());
        if (libroExistente.isPresent()) {
            System.out.println("El libro está registrado en la base de datos!!");
        }

        //convertir DTO a entidad
        Libro libro = convertirDTOaEntidad(libroDTO);
        Libro libroGuardado = libroRepository.save(libro);
        System.out.println("Libro guardado exitosamente!");
        System.out.println("ID asignado: " + libro.getId());
    }

    private LibroDTO obtenerDatoLibro(String titulo) {
        ResponseAPI data = converter.obtenerDatos(json, ResponseAPI.class);
        return data.libros().stream()
                .filter(b -> b.titulo().toLowerCase().contains(titulo.toLowerCase()))
                .findFirst().orElse(null);
    }

    private Libro convertirDTOaEntidad(LibroDTO libroDTO) {
        Libro libro = new Libro();
        libro.setTitulo(libroDTO.titulo());
        libro.setLenguajes(libroDTO.lenguajes());

        //Convierto autores
        List<Autor> autores = libroDTO.autores().stream()
                .map(this::buscarOAgregarAutor)
                .collect(Collectors.toList());

        libro.setAutores(autores);
        return libro;
    }

    private Autor buscarOAgregarAutor(AutorDTO autorDTO) {
        Optional<Autor> autorExistente = autorRepository.findByNombre(autorDTO.nombre());
        if (autorExistente.isPresent()) {
            return autorExistente.get();
        }

        //si no existe creo uno nuevo
        Autor autor = new Autor();
        autor.setNombre(autorDTO.nombre());
        autor.setAnioNacimiento(autorDTO.anioNacimiento());
        autor.setAnioFallecimiento(autorDTO.anioFallecimiento());

        return autor;
    }

    //OPCIÓN 2
    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la bdd!");
            return;
        }
        System.out.println("\n-------- LIBROS REGISTRADOS --------");
        libros.forEach(l -> {
            System.out.println("Título: " + l.getTitulo());
            System.out.println("Lenguajes: " + String.join(", ", l.getLenguajes()));
            System.out.println("Autores: ");
            l.getAutores().forEach(a ->{
                System.out.println("- " + a.getNombre());
                System.out.println("---------------------\n");
            });

        });
        System.out.println("------------------------");
    }

    //OPCIÓN 3
    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la bdd!");
            return;
        }

        System.out.println("\n -------- AUTORES REGISTRADOS --------");
        autores.forEach(a -> {
            System.out.println("Nombre: " + a.getNombre());
            System.out.println("Año de nacimiento: " + a.getAnioNacimiento());
            System.out.println("Año de fallecimiento: " + a.getAnioFallecimiento());
            a.getLibros().forEach(libro -> System.out.println("Libro: " + libro.getAutores()));
            System.out.println("------------------------\n");
        });

    }

    //OPCIÓN 4
    private void listarAutoresVivosDentroDeAnios() {
        System.out.println("Ingrese el año incial del período: ");
        var inicio = scanner.nextInt();
        scanner.nextLine();
        System.out.println("Ingrese el año final del período:");
        var fin = scanner.nextInt();
        scanner.nextLine();

        List<Autor> autoresVivos = autorRepository.findAutoresVivos(inicio, fin);
        if (autoresVivos.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese período!");
            return;
        }
        autoresVivos.forEach(a ->{
            System.out.println("Nombre: " + a.getNombre());
            System.out.println("Año de nacimiento: " + a.getAnioNacimiento());
            System.out.println("Año de fallecimiento: " + a.getAnioFallecimiento());
        });
    }

    //OPCIÓN 5
    private void listarLibrosPorIdioma() {
        var menuIdiomas = """
                Seleccione el idioma:
                1) Español (es)
                2) Inglés (en)
                3) Francés (fr)
                4) Portugués (pt)
                
                Ingrese el número: """;

        System.out.println(menuIdiomas);
        var opcion = scanner.nextInt();
        scanner.nextLine();

        String idioma = switch (opcion){
            case 1 -> "es";
            case 2 -> "en";
            case 3 -> "fr";
            case 4 -> "pt";
            default -> {
                System.out.println("Opción inválida!");
                yield null;
            }
        };

        if (idioma == null){
            return;
        }

        List<Libro> librosPorIdioma = libroRepository.findByLenguajesContains(idioma);

        if (librosPorIdioma.isEmpty()) {
            System.out.println("No se encontraron libros en ese idioma!");
            return;
        }

        String idiomaElegido = switch (idioma){
            case "es" -> "Español";
            case "en" -> "Inglés";
            case "fr" -> "Francés";
            case "pt" -> "Portugués";
            default -> idioma;
        };


        System.out.println("======= Libros en " + idiomaElegido.toUpperCase() + " =======");
        librosPorIdioma.stream()            //convertir lista a stream
                .forEach(l -> {        //para cada libro
                    System.out.println("Nombre del libro: " + l.getTitulo());
                    System.out.println("Autores: ");
                    l.getAutores().stream()         //stream de autores de cada libro
                            .map(Autor::getNombre)      //transformar Autor -> String(nombre)
                            .forEach(n -> System.out.println("- " + n));        //imprime cada nombre
                });

        System.out.println("===============================\n");


    }
}
