package com.tbd.livros.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tbd.livros.jdbc.LivroJDBC;
import com.tbd.livros.model.Livro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class LivroCache {
    private static final String KEY_ALL = "livros:all";
    private static final long TTL_SECONDS = 60;
    private static final Logger log = LoggerFactory.getLogger(LivroCache.class);

    private final StringRedisTemplate redis;
    private final LivroJDBC livroJDBC;
    private final ObjectMapper mapper;

    public LivroCache(StringRedisTemplate redis, LivroJDBC livroJDBC, ObjectMapper mapper) {
        this.redis = redis;
        this.livroJDBC = livroJDBC;
        this.mapper = mapper;
    }

    public List<Livro> listarLivros() {
        try {
            String json = redis.opsForValue().get(KEY_ALL);
            if (json != null) {
                List<Livro> livros = mapper.readValue(json, new TypeReference<List<Livro>>() {});
                log.info("Cache HIT - {} livros", livros.size());
                return livros;
            }
        } catch (Exception e) {
            log.warn("Redis GET falhou, consultando PostgreSQL", e);
        }
        List<Livro> livros = livroJDBC.listarLivros();
        try {
            String json = mapper.writeValueAsString(livros);
            redis.opsForValue().set(KEY_ALL, json, TTL_SECONDS, TimeUnit.SECONDS);
            log.info("Cache MISS - armazenando {} livros", livros.size());
        } catch (Exception e) {
            log.warn("Redis SET falhou", e);
        }
        return livros;
    }

    public List<Livro> listarLivrosFiltrado(String filtro) {
        String chave = "livros:filtro:" + filtro.toLowerCase();
        try {
            String json = redis.opsForValue().get(chave);
            if (json != null) {
                List<Livro> livros = mapper.readValue(json, new TypeReference<List<Livro>>() {});
                log.info("Cache HIT - filtro '{}': {} livros", filtro, livros.size());
                return livros;
            }
        } catch (Exception e) {
            log.warn("Redis GET falhou para filtro '{}', consultando PostgreSQL", filtro, e);
        }
        List<Livro> livros = livroJDBC.listarLivrosFiltrado(filtro);
        try {
            String json = mapper.writeValueAsString(livros);
            redis.opsForValue().set(chave, json, TTL_SECONDS, TimeUnit.SECONDS);
            log.info("Cache MISS - filtro '{}': armazenando {} livros", filtro, livros.size());
        } catch (Exception e) {
            log.warn("Redis SET falhou para filtro '{}'", filtro, e);
        }
        return livros;
    }
}
