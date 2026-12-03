package com.academic.LOTR.controller;
import com.academic.LOTR.dto.PersonagemRequest;
import com.academic.LOTR.dto.PersonagemPatchRequest;
import com.academic.LOTR.dto.PersonagemResponse;
import com.academic.LOTR.model.Personagem;
import com.academic.LOTR.service.PersonagemService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api")

public class PersonagemController {

    private PersonagemService personagemService;

    public PersonagemController(PersonagemService personagemService){
        this.personagemService = personagemService;
    }

    @GetMapping("/personagem")
    public List<Personagem> listarPersonagem(){
        return personagemService.buscar();

    }

    @GetMapping("/personagem/{id}")
    public Personagem listarPersonagemId(@PathVariable Long id){
        return personagemService.buscarPorId(id);

    }

    @PostMapping("/personagem")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonagemResponse cadastrarPersonagem(@RequestBody PersonagemRequest request){
        return personagemService.criar(request);
    }

    @PutMapping("/personagem/{id}")
    public PersonagemResponse atualizarPersonagem(@PathVariable Long id,
                                                  @RequestBody PersonagemRequest request) {
        return personagemService.atualizar(id, request);
    }

    @PatchMapping("/personagem/{id}")
    public PersonagemResponse atualizarParcialmentePersonagem(
            @PathVariable Long id, @RequestBody PersonagemPatchRequest request) {
        return personagemService.atualizarParcial(id, request);
    }

    @DeleteMapping("/personagem/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirPersonagem(@PathVariable Long id) {
        personagemService.excluir(id);
    }
}
