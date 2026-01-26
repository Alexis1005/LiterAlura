package com.example.literalura;

import com.example.literalura.repository.IAutorRepository;
import com.example.literalura.repository.ILibroRepository;
import com.example.literalura.view.Menu;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LiterAluraApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(LiterAluraApplication.class, args);
	}


	@Autowired
	ILibroRepository libroRepository;

	@Autowired
	IAutorRepository autorRepository;

	@Override
	public void run(String... args) throws Exception {
		Menu menu = new Menu(libroRepository, autorRepository);
		menu.run();
	}
}
