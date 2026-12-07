package br.com.cotiinformatica.api_tarefas.services;

import br.com.cotiinformatica.api_tarefas.dtos.TarefaRequest;
import br.com.cotiinformatica.api_tarefas.dtos.TarefaResponse;
import br.com.cotiinformatica.api_tarefas.entities.Tarefa;
import br.com.cotiinformatica.api_tarefas.enums.Categoria;
import br.com.cotiinformatica.api_tarefas.enums.Prioridade;
import br.com.cotiinformatica.api_tarefas.repositories.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TarefaService {

    @Autowired
    private TarefaRepository tarefaRepository;

    //Método para inserir uma nova tarefa
    public TarefaResponse inserir(TarefaRequest request) {

        //Criando um objeto da classe de entidade
        var tarefa = new Tarefa();

        tarefa.setNome(request.nome());
        tarefa.setData(request.data());
        tarefa.setHora(request.hora());
        tarefa.setPrioridade(Prioridade.valueOf(request.prioridade()));
        tarefa.setCategoria(Categoria.valueOf(request.categoria()));
        tarefa.setUsuario(request.usuario());
        tarefa.setFinalizado(false);

        //Salvando a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retornando os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para atualizar uma tarefa já existente
    public TarefaResponse alterar(UUID id, TarefaRequest request) {

        //Procurando a tarefa no banco de dados atraves do ID informado
        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para edição."));

        tarefa.setNome(request.nome());
        tarefa.setData(request.data());
        tarefa.setHora(request.hora());
        tarefa.setPrioridade(Prioridade.valueOf(request.prioridade()));
        tarefa.setCategoria(Categoria.valueOf(request.categoria()));
        tarefa.setUsuario(request.usuario());

        //Salvando a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retornando os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para alterar o status de finalizado uma tarefa já existente
    public TarefaResponse finalizar(UUID id, Boolean finalizado) {

        //Procurando a tarefa no banco de dados atraves do ID informado
        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para edição."));

        //Alterando o status de finalizado
        tarefa.setFinalizado(finalizado);

        //Salvando a tarefa no banco de dados
        tarefaRepository.save(tarefa);

        //Retornando os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método para excluir uma tarefa já existente
    public TarefaResponse excluir(UUID id) {

        //Procurando a tarefa no banco de dados atraves do ID informado
        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para exclusão."));

        //Excluindo a tarefa no banco de dados
        tarefaRepository.delete(tarefa);

        //Retornando os dados da tarefa (Response)
        return toResponse(tarefa);
    }

    //Método privado auxiliar para copiar os dados da entidade
    //Tarefa para um objeto do RECORD TarefaResponse
    private TarefaResponse toResponse(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getNome(),
                tarefa.getData(),
                tarefa.getHora(),
                tarefa.getPrioridade().toString(),
                tarefa.getCategoria().toString(),
                tarefa.getUsuario(),
                tarefa.isFinalizado()
        );
    }

}
