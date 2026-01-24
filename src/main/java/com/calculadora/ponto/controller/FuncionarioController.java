package com.calculadora.ponto.controller;

import com.calculadora.ponto.entities.Funcionario;
import com.calculadora.ponto.services.FuncionarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    @Autowired
    private FuncionarioService funcionarioService;

    //criar
    @PostMapping
    public ResponseEntity<Funcionario> criar(@RequestBody Funcionario funcionario) {
        Funcionario f = Funcionario.builder().nome(funcionario.getNome()).build();
        Funcionario salvar = funcionarioService.criar(f);
        return ResponseEntity.ok().body(salvar);
    }

    //buscar por Id
    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscar(@PathVariable Long id) {
        return funcionarioService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    //buscar todos
    @GetMapping
    public List<Funcionario> findAll() {
        return funcionarioService.findAll();
    }

    //atualizar
    @PutMapping("/{id}")
    public ResponseEntity<Funcionario> atualizar(@PathVariable Long id, @RequestBody Funcionario funcionario) {
        Funcionario atualizado = Funcionario.builder().nome(funcionario.getNome()).build();
        return ResponseEntity.ok().body(funcionarioService.atualizar(id, atualizado));
    }
}