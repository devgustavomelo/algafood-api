package com.algaworks.algafood.api.v1.openapi.controller;

import com.algaworks.algafood.api.exceptionhandler.Problem;
import com.algaworks.algafood.api.v1.model.PermissaoModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;

@Api(tags = "Grupos")
public interface GrupoPermissaoControllerOpenApi {

    @ApiOperation("Lista as permissões de um grupo")
    @ApiResponses({
            @ApiResponse(code = 400, message = "ID do grupo inválido", response = Problem.class),
            @ApiResponse(code = 404, message = "Grupo não encontrado", response = Problem.class)
    })
    CollectionModel<PermissaoModel> listar(@ApiParam(value = "ID de um grupo", example = "1", required = true) Long grupoId);

    @ApiOperation("Desassociação da permissão de um grupo")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Desassociação com sucesso"),
            @ApiResponse(code = 404, message = "Grupo ou permissão não encontrado", response = Problem.class)
    })
    ResponseEntity<Void> desassociar(@ApiParam(value = "ID de um grupo", example = "1", required = true) Long grupoId,
                                     @ApiParam(value = "ID de uma permissão", example = "1", required = true) Long permissaoId);

    @ApiOperation("Associação da permissão de um grupo")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Associação com sucesso"),
            @ApiResponse(code = 404, message = "Grupo ou permissão não encontrado", response = Problem.class)
    })
    ResponseEntity<Void> associar(@ApiParam(value = "ID de um grupo", example = "1", required = true) Long grupoId,
                  @ApiParam(value = "ID de uma permissão", example = "1", required = true) Long permissaoId);

}
