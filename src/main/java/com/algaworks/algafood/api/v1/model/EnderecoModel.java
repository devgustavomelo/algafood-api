package com.algaworks.algafood.api.v1.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnderecoModel {

    @ApiModelProperty(example = "15105-000")
    private String cep;

    @ApiModelProperty(example = "Rua Davi Faquim")
    private String logradouro;

    @ApiModelProperty(example = "1528")
    private String numero;

    @ApiModelProperty(example = "Sala 44")
    private String complemento;

    @ApiModelProperty(example = "Centro")
    private String bairro;

    private CidadeResumoModel cidade;

}
