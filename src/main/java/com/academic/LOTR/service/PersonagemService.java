package com.academic.LOTR.service;

import com.academic.LOTR.dto.PersonagemPatchRequest;
import com.academic.LOTR.dto.PersonagemRequest;
import com.academic.LOTR.dto.PersonagemResponse;
import com.academic.LOTR.model.Personagem;
import com.academic.LOTR.repository.PersonagemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class PersonagemService {

    @Autowired
    private PersonagemRepository personagemRepository;

    public List <Personagem> buscar(){
        return personagemRepository.findAll();
    }

    public Personagem buscarPorId(Long id){
            return personagemRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personagem não encontrado"));

    }

    public PersonagemResponse criar(PersonagemRequest request){

        Personagem personagem = new Personagem();
        aplicarDadosCompletos(personagem, request);
        return paraResposta(personagemRepository.save(personagem));
    }

    public PersonagemResponse atualizar(Long id, PersonagemRequest request) {
        Personagem personagem = buscarPorId(id);
        aplicarDadosCompletos(personagem, request);
        return paraResposta(personagemRepository.save(personagem));
    }

    public PersonagemResponse atualizarParcial(Long id, PersonagemPatchRequest request) {
        Personagem personagem = buscarPorId(id);

        if (request.getNome() != null) personagem.setNome(request.getNome());
        if (request.getIdade() != null) personagem.setIdade(request.getIdade());
        if (request.getVivo() != null) personagem.setVivo(request.getVivo());
        if (request.getFotoUrl() != null) personagem.setFotoUrl(request.getFotoUrl());
        if (request.getMelhorFeito() != null) personagem.setMelhorFeito(request.getMelhorFeito());

        return paraResposta(personagemRepository.save(personagem));
    }

    public void excluir(Long id) {
        personagemRepository.delete(buscarPorId(id));
    }

    private void aplicarDadosCompletos(Personagem personagem, PersonagemRequest request) {
        personagem.setNome(request.getNome());
        personagem.setIdade(request.getIdade());
        personagem.setFotoUrl(request.getFotoUrl());
        personagem.setMelhorFeito(request.getMelhorFeito());
        personagem.setVivo(request.isVivo());
    }

    private PersonagemResponse paraResposta(Personagem personagem) {
        PersonagemResponse response = new PersonagemResponse();
        response.setId(personagem.getId());
        response.setNome(personagem.getNome());
        response.setIdade(personagem.getIdade());
        response.setVivo(personagem.isVivo());
        response.setMelhorFeito(personagem.getMelhorFeito());
        response.setFotoUrl(personagem.getFotoUrl());
        return response;
    }

}
