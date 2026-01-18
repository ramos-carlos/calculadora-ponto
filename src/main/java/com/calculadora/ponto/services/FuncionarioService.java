package com.calculadora.ponto.services;

import com.calculadora.ponto.entities.Funcionario;
import com.calculadora.ponto.repository.FuncionarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FuncionarioService {

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    //criar
    public Funcionario criar(Funcionario funcionario) {
        return funcionarioRepository.save(funcionario);
    }

    //buscar por Id
    public Optional<Funcionario> findById(Long id) {
        return funcionarioRepository.findById(id);
    }

    //listar todos
    public List<Funcionario> findAll() {
        return funcionarioRepository.findAll();
    }

    //atualizar
    public Funcionario atualizar(Long id, Funcionario atualizado) {
        return funcionarioRepository.findById(id).map(found -> {
            found.setNome(atualizado.getNome());
            return funcionarioRepository.save(found);
        }).orElseThrow(() -> new RuntimeException("Funcionario não encontrado"));
    }
}
