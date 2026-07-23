package com.algaworks.algafood.api.openapi.controller;

import com.algaworks.algafood.api.exceptionhandler.Problem;
import com.algaworks.algafood.api.model.UsuarioModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import java.util.List;

@Api(tags = "Restaurantes")
public interface RestauranteUsuarioControllerOpenApi {

    @ApiOperation("Lista os usuários associados a restaurante")
    @ApiResponses({
            @ApiResponse(code = 404, message = "Restaurante não encontrado", response = Problem.class)
    })
    List<UsuarioModel> listar(@ApiParam(value = "ID do restaurante", example = "1", required = true) Long restauranteId);

    @ApiOperation("Desassociação de restaurante com usuário")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Desassociado o usuário"),
            @ApiResponse(code = 404, message = "Restaurante ou usuário não encontrado", response = Problem.class)
    })
    void desassociarUsuarioResposavel(@ApiParam(value = "ID de um restaurante", example = "1", required = true) Long restauranteId,
                                      @ApiParam(value = "ID de um usuário", example = "1", required = true) Long usuarioId);

    @ApiOperation("Associação de restaurante com usuário")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Associa o usuário"),
            @ApiResponse(code = 404, message = "Restaurante ou usuário não encontrado", response = Problem.class)
    })
    void associarUsuarioResposavel(@ApiParam(value = "ID de um restaurante", example = "1", required = true) Long restauranteId,
                                   @ApiParam(value = "ID de um usuário", example = "1", required = true) Long usuarioId);

}
