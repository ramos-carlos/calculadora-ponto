package com.calculadora.ponto.config;

import com.calculadora.ponto.entities.Funcionario;
import com.calculadora.ponto.repository.FuncionarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataLoader implements CommandLineRunner {

    private final FuncionarioRepository repository;

    public DataLoader(FuncionarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Populando dados no banco H2...");
        if (repository.count() == 0) {
            repository.save(new Funcionario(null, "Carlos Ramos", Instant.now()));
            repository.save(new Funcionario(null, "Ana Silva", Instant.now()));
            repository.save(new Funcionario(null, "João Pereira", Instant.now()));
            repository.save(new Funcionario(null, "Mariana Costa", Instant.now()));
            repository.save(new Funcionario(null, "Lucas Oliveira", Instant.now()));
            System.out.println("Funcionários criados.");
        } else {
            System.out.println("Funcionários já existem no banco.");
        }
    }
}
