package com.tbd.livros.config;

import com.tbd.livros.model.Livro;
import com.tbd.livros.repository.LivroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final int TOTAL_LIVROS = 10000;
    private static final int BATCH_SIZE = 1000;

    private final LivroRepository livroRepository;
    private final Random random = new Random(42);

    private static final String[] AUTORES = {
        "J.R.R. Tolkien", "George Orwell", "Machado de Assis", "Isaac Asimov",
        "Gabriel García Márquez", "J.K. Rowling", "Douglas Adams", "Frank Herbert",
        "William Gibson", "Patrick Rothfuss", "Dan Brown", "Júlio Verne",
        "Jane Austen", "Fiódor Dostoiévski", "Ernest Hemingway", "Clarice Lispector",
        "Carlos Drummond de Andrade", "Jorge Amado", "Érico Veríssimo", "Cecília Meireles"
    };

    private static final String[] ADJETIVOS = {
        "O Enigma", "A Jornada", "O Segredo", "O Mistério", "O Legado",
        "A Profecia", "O Universo", "O Horizonte", "O Abismo", "O Portal",
        "O Silêncio", "A Memória", "O Tempo", "O Destino", "O Caos",
        "A Luz", "A Sombra", "O Vento", "O Rio", "A Montanha"
    };

    private static final String[] SUBSTANTIVOS = {
        "dos Livros", "do Tempo", "da Alma", "do Fogo", "do Mar",
        "das Estrelas", "do Vento", "da Terra", "do Sonho", "da Noite",
        "do Sol", "das Nuvens", "do Gelo", "da Chuva", "do Destino",
        "dos Deuses", "do Amor", "da Morte", "da Vida", "das Palavras"
    };

    private static final String[] CATEGORIAS = {
        "Fantasia", "Ficção Científica", "Literatura Brasileira", "Aventura",
        "Suspense", "Drama", "Romance", "Terror", "Humor", "Ficção Política",
        "Realismo Mágico", "Clássico", "Infantojuvenil", "Ensaio", "Biografia"
    };

    public DataInitializer(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    @PostConstruct
    public void init() {
        if (livroRepository.count() > 0) {
            log.info("Banco já populado com {} livros, pulando inicialização", livroRepository.count());
            return;
        }

        log.info("Populando banco com {} livros em lotes de {}...", TOTAL_LIVROS, BATCH_SIZE);
        long inicio = System.currentTimeMillis();

        for (int batch = 0; batch < TOTAL_LIVROS / BATCH_SIZE; batch++) {
            List<Livro> livros = new ArrayList<>(BATCH_SIZE);
            for (int i = 0; i < BATCH_SIZE; i++) {
                String titulo = ADJETIVOS[random.nextInt(ADJETIVOS.length)] + " "
                    + SUBSTANTIVOS[random.nextInt(SUBSTANTIVOS.length)];
                String autor = AUTORES[random.nextInt(AUTORES.length)];
                int ano = 1800 + random.nextInt(225);
                String categoria = CATEGORIAS[random.nextInt(CATEGORIAS.length)];
                livros.add(new Livro(titulo, autor, ano, categoria));
            }
            livroRepository.saveAll(livros);
        }

        long fim = System.currentTimeMillis();
        log.info("Banco populado com {} livros em {} ms", TOTAL_LIVROS, fim - inicio);
    }
}
